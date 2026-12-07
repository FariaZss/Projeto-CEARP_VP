# Plataforma CEARP-VP

Sistema do **Centro de Educação Ambiental e Reciclagem Popular – Vila dos Papeleiros**: controle de acesso de catadores e visitantes, empréstimo gratuito de carrinhos de coleta e contagem de almoços da Cozinha Solidária.

São três microsserviços **Quarkus 4** (Java 25), cada um com seu próprio schema **MySQL 8**, que conversam por **MicroProfile REST Client** com **SmallRye Fault Tolerance**. 

| Serviço | Porta | Schema / usuário MySQL | Responsabilidade | Chama |
|---|---|---|---|---|
| `usuarios-service` | 8081 | `cearp_usuarios` / `usuarios_app` | Login (JWT), usuários do sistema, visitantes e catadores, portaria, pedido de almoço | Almoço |
| `carrinhos-service` | 8082 | `cearp_carrinhos` / `carrinhos_app` | Carrinhos e empréstimos | Usuários |
| `almoco-service` | 8083 | `cearp_almoco` / `almoco_app` | Cardápio do dia e contagem de refeições | ninguém |

O operador fala com os três serviços direto, sempre com JWT. Entre os serviços há só duas chamadas:

- **Carrinhos → Usuários** (`GET /visitantes/info/{id}`), antes de cada empréstimo. Falha fechada: sem validar o catador, não empresta.
- **Usuários → Almoço** (`PUT /almoco/atualiza_visitantes`), a cada pedido de almoço. Falha aberta: o pedido fica pendente e é reenviado.

Pensando também em relação ao Centro no cotidiano, foram implementados serviços assincronos que ficam em fila para subir ao banco, devido o local a conexão e comunicação de internet não ser plena. 

## Tecnologias

- Quarkus REST + Jackson, Hibernate ORM com **Panache**, Hibernate Validator
- **Flyway** cria as tabelas (`src/main/resources/db/migration`); o Hibernate só valida o esquema, então os dados persistem entre reinícios
- **MicroProfile REST Client** (`@RegisterRestClient`) com repasse do JWT (`ClientHeadersFactory`)
- **SmallRye Fault Tolerance**: `@Timeout`, `@Retry`, `@CircuitBreaker`, `@Fallback`
- **SmallRye JWT**: o Usuários assina com RSA, os três validam com a chave pública; rotas protegidas por `@RolesAllowed`
- SmallRye Health, Micrometer/Prometheus, OpenAPI/Swagger UI, Quarkus Scheduler

## Pré-requisitos

- JDK 25 e Maven 3.9+ (ou o `./mvnw` de cada serviço)
- Docker com Docker Compose

## Como rodar

### 1. Subir o MySQL

```bash
cp .env.example .env          # opcional em dev; obrigatório trocar as senhas em produção
docker compose up -d mysql
```

Na primeira subida, o script `docker/mysql/init/01-schemas-e-usuarios.sh` cria os três schemas e os três usuários, cada um com `GRANT` só no próprio schema. Os dados ficam no volume `mysql-data`.

> Se já existir um MySQL instalado na máquina usando a porta 3306, pare o serviço (`sudo systemctl stop mysql`) ou troque a porta no compose e rode os serviços com `DB_PORT=<porta>`.
> A pasta `docker/mysql/init` e o script precisam ser legíveis pelo container (`chmod 755`), senão o MySQL fica *unhealthy*.

> O script só roda com o volume vazio. Se mudar senhas ou o script depois, recrie o volume: `docker compose down -v` (isso apaga os dados).

### 2. Gerar as chaves do JWT (obrigatório na primeira vez)

A chave privada que assina os tokens (`privateKey.pem`) **não está no repositório**: ela está no `.gitignore`. Quem tem essa chave consegue gerar tokens válidos para qualquer usuário e qualquer papel (inclusive `ADMIN`), então ela nunca deve ir para o GitHub. Por isso, depois de clonar, cada pessoa gera o próprio par de chaves. Sem ele, o `usuarios-service` não consegue emitir tokens no login.

Na raiz do projeto, rode:

```bash
cd usuarios-service/src/main/resources

# chave privada RSA 2048 em formato PKCS#8 (cabeçalho "BEGIN PRIVATE KEY"), o formato que o SmallRye JWT lê
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out privateKey.pem

# chave pública correspondente, usada pelos três serviços para validar os tokens
openssl rsa -in privateKey.pem -pubout -out publicKey.pem

# os outros serviços precisam da MESMA chave pública
cp publicKey.pem ../../../../carrinhos-service/src/main/resources/publicKey.pem
cp publicKey.pem ../../../../almoco-service/src/main/resources/publicKey.pem

cd ../../../..
```

Ao final, os arquivos devem estar assim:

| Arquivo | Onde | Versionado? |
|---|---|---|
| `privateKey.pem` | só em `usuarios-service/src/main/resources/` | **não** (ignorado pelo git) |
| `publicKey.pem` | em `src/main/resources/` dos três serviços, com conteúdo idêntico | sim |

Os nomes dos arquivos precisam ser exatamente esses, porque o `application.properties` aponta para eles (`smallrye.jwt.sign.key.location=privateKey.pem` e `mp.jwt.verify.publickey.location=publicKey.pem`).

Observações:

- Para conferir que as três chaves públicas batem: `sha256sum */src/main/resources/publicKey.pem` deve mostrar o mesmo hash nas três linhas. Se forem diferentes, o login funciona, mas o Carrinhos e o Almoço respondem **401** a todas as requisições.
- Gerar um par novo faz os tokens emitidos antes deixarem de valer, então é preciso fazer login de novo.
- O `publicKey.pem` que vem no repositório pertence ao par antigo. Depois de gerar o seu, a versão nova aparece como modificada no `git status`. Num fork próprio, você pode versioná-la normalmente, porque a chave pública não é segredo.
- No Windows, use o `openssl` que vem com o Git Bash.
- No modo container (3b), as chaves vão dentro do `.jar`. Gere-as **antes** do `mvn package`.

### 3a. Rodar os serviços em modo dev (um terminal para cada)

```bash
cd usuarios-service  && ./mvnw quarkus:dev
cd carrinhos-service && ./mvnw quarkus:dev
cd almoco-service    && ./mvnw quarkus:dev
```

### 3b. Ou rodar tudo em containers

```bash
mvn package -DskipTests                       # na raiz: compila os três serviços
docker compose --profile apps up -d --build
```

Em cada serviço: Swagger UI em `http://localhost:808X/q/swagger-ui`, saúde em `/q/health`, métricas em `/q/metrics`.

## Primeiro acesso

A migração `V2__admin_inicial.sql` cria o administrador **admin@cearp.org.br / admin123**. Troque a senha logo no primeiro acesso.

```bash
TOKEN=$(curl -s -X POST localhost:8081/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"admin@cearp.org.br","senha":"admin123"}' | jq -r .token)
AUTH="Authorization: Bearer $TOKEN"
J='Content-Type: application/json'
```

No Swagger UI, clique em **Authorize** e cole o token.

### Roteiro rápido

```bash
# catador
curl -s -X POST localhost:8081/visitantes/cadastro -H "$AUTH" -H "$J" \
  -d '{"nome":"Maria da Silva","cpfRg":"12345678900","tipo":"CATADOR"}'
# entrada na portaria
curl -s -X POST localhost:8081/visitantes/acesso -H "$AUTH" -H "$J" -d '{"visitanteId":1,"tipoAcesso":"ENTRADA"}'
# carrinho e empréstimo (o Carrinhos valida o catador no Usuários)
curl -s -X POST localhost:8082/carrinhos/cadastro -H "$AUTH" -H "$J" -d '{"codigoIdentificacao":"CAR-001","saude":"BOA"}'
curl -s -X POST localhost:8082/carrinhos/empresta_carrinho -H "$AUTH" -H "$J" -d '{"carrinhoId":1,"visitanteId":1}'
# devolução
curl -s -X PATCH localhost:8082/carrinhos/atualiza_status/1 -H "$AUTH" -H "$J" -d '{"status":"DISPONIVEL"}'
# cardápio e almoço (o Usuários avisa o Almoço)
curl -s -X POST localhost:8083/almoco/cardapio -H "$AUTH" -H "$J" -d '{"descricao":"Arroz, feijão e legumes","refeicoesPlanejadas":150}'
curl -s -X POST localhost:8081/visitantes/almoco -H "$AUTH" -H "$J" -d '{"visitanteId":1}'
curl -s localhost:8083/almoco/qtdPorDia -H "$AUTH"
```

## Endpoints

Todas as rotas exigem JWT, exceto o login. Erros seguem sempre o formato `{"codigo": 409, "mensagem": "..."}`: 400 validação, 401/403 autenticação, 404 não encontrado, 409 regra de negócio, 503 dependência fora do ar.

| Serviço | Método e rota | Perfil | O que faz |
|---|---|---|---|
| Usuários | `POST /auth/login` | público | Valida email e senha e devolve JWT (8 h) |
| Usuários | `POST /visitantes/cadastro` | OPERADOR, ADMIN | Cadastra visitante (`COMUNIDADE`) ou catador (`CATADOR`) |
| Usuários | `POST /visitantes/acesso` | OPERADOR, ADMIN | Registra `ENTRADA` ou `SAIDA` (entrada só para visitante ATIVO) |
| Usuários | `GET /visitantes/info/{id}` | OPERADOR, ADMIN | Dados do visitante (usado pelo Carrinhos) |
| Usuários | `POST /visitantes/almoco` | OPERADOR, ADMIN | Pedido de almoço (1 por dia). 201 se o Almoço confirmou, 202 se ficou pendente |
| Usuários | `GET /visitantes/listarTodos` | OPERADOR, ADMIN | Lista visitantes |
| Usuários | `GET /visitantes/listarPorDia?data=AAAA-MM-DD` | OPERADOR, ADMIN | Acessos da data (hoje por padrão) |
| Usuários | `PATCH /visitantes/status/{id}` | ADMIN | Ativa, inativa ou bloqueia visitante (extra, fora do PDF) |
| Usuários | `POST /usuarios/cadastro` | ADMIN | Cadastra operador ou administrador |
| Usuários | `PUT /usuarios/atualiza/{id}` | ADMIN | Atualiza usuário (senha em branco mantém a atual) |
| Usuários | `DELETE /usuarios/remove/{id}` | ADMIN | Remove usuário (nunca o último ADMIN) |
| Usuários | `GET /usuarios/listarTodos` | ADMIN | Lista usuários |
| Usuários | `GET /usuarios/listarPorNome?nome=` | ADMIN | Busca por parte do nome |
| Carrinhos | `POST /carrinhos/cadastro` | ADMIN | Cadastra carrinho (entra DISPONIVEL) |
| Carrinhos | `PUT /carrinhos/atualiza/{id}` | ADMIN | Atualiza código, saúde e observação |
| Carrinhos | `GET /carrinhos/status/{id}` | OPERADOR, ADMIN | Status atual |
| Carrinhos | `GET /carrinhos/listarPorID/{id}` | OPERADOR, ADMIN | Detalhes, com empréstimo ativo se houver |
| Carrinhos | `GET /carrinhos/listarTodos?status=` | OPERADOR, ADMIN | Lista, com filtro opcional |
| Carrinhos | `POST /carrinhos/empresta_carrinho` | OPERADOR, ADMIN | Empresta após validar o catador no Usuários |
| Carrinhos | `PATCH /carrinhos/atualiza_status/{id}` | OPERADOR, ADMIN | Devolução (`DISPONIVEL`) ou `MANUTENCAO`; fecha o empréstimo ativo |
| Almoço | `GET /almoco/cardapio?data=` | OPERADOR, ADMIN | Cardápio do dia |
| Almoço | `POST /almoco/cardapio` | ADMIN | Cria ou atualiza o cardápio do dia |
| Almoço | `GET /almoco/qtdPorDia?data=` | OPERADOR, ADMIN | Total servido, planejado e restante |
| Almoço | `PUT /almoco/atualiza_visitantes` | OPERADOR, ADMIN, SERVICO | Soma refeições (idempotente por visitante e dia) |

Regras de negócio: só catador ATIVO pega carrinho; só carrinho DISPONIVEL é emprestado; cada catador tem no máximo um empréstimo ativo; cada visitante pede no máximo um almoço por dia.

## Tolerância a falhas

| Parâmetro | Carrinhos → Usuários (`ValidacaoCatadorService`) | Usuários → Almoço (`AlmocoGateway`) |
|---|---|---|
| `@Timeout` | 2000 ms | 2000 ms |
| `@Retry` | 2 novas tentativas, 300 ms entre elas; não repete erro 4xx | 2 novas tentativas, 300 ms |
| `@CircuitBreaker` | abre com 50% de falha em 4 chamadas, fica 10 s aberto, fecha após 2 sucessos | igual |
| `@Fallback` | **falha fechada**: 503 "Validação do catador indisponível" e o empréstimo não é gravado | **falha aberta**: o pedido fica salvo com `sincronizado=false` e a resposta é 202 |
| Recuperação | automática quando o circuito fecha | `@Scheduled` a cada 1 min reenvia as pendências |

Um 404 do Usuários (visitante inexistente) não conta como falha: vira erro 404 direto, sem retry e sem abrir o circuito. O `PUT /almoco/atualiza_visitantes` é idempotente, e o banco do Almoço tem chave única por visitante e dia, então nem um retry nem o reenvio agendado contam o mesmo almoço duas vezes. No Usuários, o pedido normal e o reenvio também não enviam o mesmo pedido ao mesmo tempo (`EnviosAlmocoEmAndamento`).

Os valores podem ser mudados sem recompilar, por propriedade ou variável de ambiente. Por exemplo, o timeout de 1 s sugerido na estimativa abaixo:

```properties
br.org.cearp.service.ValidacaoCatadorService/buscarVisitante/Timeout/value=1000
br.org.cearp.service.AlmocoGateway/notificar/Timeout/value=1000
```

O estado de cada dependência aparece em `/q/health/group/dependencias` (no Usuários, inclui quantos almoços estão pendentes). Esse grupo fica fora do readiness de propósito, para um serviço não sair do ar só porque o outro caiu.

### Como demonstrar

1. Pare o Almoço (`Ctrl+C` no terminal dele ou `docker compose stop almoco-service`).
2. Peça almoço: `POST /visitantes/almoco` responde **202** e a pendência aparece em `/q/health/group/dependencias`.
3. Suba o Almoço de novo. Em até 1 minuto o log do Usuários mostra "Reenvio de almoços: 1 de 1 pendências sincronizadas" e `qtdPorDia` soma o almoço.
4. Pare o Usuários e tente emprestar um carrinho: **503**. Depois de 4 chamadas o circuito abre e o 503 passa a ser imediato. As métricas do circuito estão em `/q/metrics` (`ft_circuitbreaker_*`).

## Segurança

- A chave privada do JWT (`privateKey.pem`) **não é versionada**: ela está no `.gitignore` e foi tirada do repositório antes do primeiro envio ao GitHub. Com ela, qualquer pessoa poderia emitir tokens válidos, inclusive de `ADMIN`. Cada ambiente (cada desenvolvedor, homologação, produção) gera o próprio par, como explica o passo [2. Gerar as chaves do JWT](#2-gerar-as-chaves-do-jwt-obrigatório-na-primeira-vez). Em produção, guarde a chave privada fora do código, num cofre de segredos ou num volume montado no container, e aponte para ela com a variável `SMALLRYE_JWT_SIGN_KEY_LOCATION`.
- Senhas de usuários são gravadas com PBKDF2-HMAC-SHA256 (210 mil iterações, salt aleatório).
- Cada serviço conecta ao MySQL com um usuário que só enxerga o próprio schema.
- O reenvio agendado de almoços usa um token de serviço de 5 minutos com o papel `SERVICO`, aceito só em `PUT /almoco/atualiza_visitantes`.

## Estrutura

```
Projeto_CEARP_VP/
├── pom.xml                      agregador (compila os três serviços)
├── docker-compose.yml           MySQL + os três serviços (profile "apps")
├── .env.example                 senhas do MySQL
├── docker/mysql/init/           cria schemas e usuários na primeira subida
├── usuarios-service/            br.org.cearp.{controller,service,client,entity,dto,enums,exception,health}
├── carrinhos-service/
└── almoco-service/
```

---

A partir deste bloco, são informações que trata da aplicação pensando a nível de infraestrutura. Como estudante e interessado na área de hospedagem web, VMs, datacenters e afins, pensei em subir este projeto para que tenha alta disponibilidade e seja utilizado realmente no dia a dia, como forma de auxílio para Centro. 

Buscando entender mais como esta aplicação poderia ser hospedado e mantido, estudei sobre os requisitos necessários, manutenção e estimativa de consumo para manter ativo.

Algumas das informações como média de requisições foi possível com auxílio de IA, simulando um horário de pico conforme a vivência real do Centro.

## Estimativa de consumo e performance em produção

A aplicação inteira (3 serviços + MySQL + proxy) roda com folga numa VPS ou VM de **2 vCPU, 4 GB de RAM e 40 GB de SSD**. O limite é memória, não CPU: a carga da cooperativa usa menos de 1% da capacidade de processamento. Os números são estimativas baseadas em valores típicos de Quarkus e MySQL 8, não medições deste código; ao final há como validá-los.

**Premissas de carga** (ajuste se a realidade for outra): cerca de 200 pessoas por dia, 150 almoços, 50 empréstimos, até 5 operadores ao mesmo tempo. Pico na hora do almoço de 5 a 10 requisições por segundo.

### Memória por componente

| Componente | Modo JVM (RAM) | Modo nativo GraalVM (RAM) | Limite no container (`docker-compose.yml`) |
|---|---|---|---|
| usuarios-service | 150–250 MB | 40–80 MB | 320 MB |
| carrinhos-service | 130–220 MB | 35–70 MB | 288 MB |
| almoco-service | 120–200 MB | 30–60 MB | 256 MB |
| MySQL 8 (buffer pool de 256 MB) | 400–600 MB | 400–600 MB | 768 MB |
| Proxy reverso com TLS (Nginx ou Caddy) | 10–30 MB | 10–30 MB | 64 MB |
| Linux + Docker | 300–500 MB | 300–500 MB | — |
| **Total** | **1,1–1,8 GB** | **0,8–1,3 GB** | **cerca de 1,7 GB + SO** |

O `docker-compose.yml` já aplica esses limites, roda cada serviço com `-XX:MaxRAMPercentage=70` (para o Java não tentar usar a RAM da máquina inteira) e fixa `innodb_buffer_pool_size=256M` no MySQL; o banco inteiro cabe nesse cache por anos. Cada serviço abre no máximo 16 conexões com o banco (48 no total, abaixo do `max-connections=100`).

### Tempo de resposta e capacidade

| Operação | Estimativa |
|---|---|
| Subida de um serviço | 1–3 s em JVM, menos de 0,1 s em nativo |
| Consulta ou cadastro simples (p95) | 5–30 ms |
| Empréstimo (chama o Usuários) | 15–60 ms |
| Empréstimo com Usuários fora, circuito ainda fechado | até 6,6 s (3 tentativas de 2 s + 2 esperas de 300 ms) |
| Empréstimo com circuito aberto | menos de 5 ms (503 imediato) |
| Login | 100–250 ms (o hash PBKDF2 é lento de propósito) |
| Capacidade de um serviço com 1 vCPU | centenas de requisições por segundo, mais de 50 vezes o pico previsto |

O único número que o usuário vai sentir é o pior caso de 6,6 s, e só nas 4 primeiras tentativas antes do circuito abrir. Baixar o `@Timeout` para 1 s (propriedades na seção de tolerância a falhas) reduz esse pior caso para 3,6 s, já que a resposta normal leva menos de 60 ms.

### Disco, rede e backup

- **Dados:** cerca de 400 linhas novas por dia em todas as tabelas, menos de 100 MB por ano com índices.
- **Logs:** o compose limita cada container a 5 arquivos de 50 MB (`max-size`), no máximo cerca de 1 GB no total.
- **Imagens Docker:** cerca de 1,5 GB para os três serviços e o MySQL.
- **Rede:** respostas JSON de 1–2 KB, menos de 50 MB por dia. Qualquer plano de VPS atende.
- **Backup:** `mysqldump` diário comprimido, menos de 10 MB, enviado para fora da máquina (outro servidor ou armazenamento de objetos), guardando 30 dias:
  ```bash
  docker exec cearp-mysql sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" --single-transaction --databases cearp_usuarios cearp_carrinhos cearp_almoco' | gzip > cearp-$(date +%F).sql.gz
  ```

### Dimensionamento por cenário

| Cenário | Onde roda | Recursos | O que muda |
|---|---|---|---|
| Piloto | 1 VPS | 2 vCPU, 2 GB RAM, 20 GB SSD | Só cabe com build nativo ou limites de memória apertados. Sem monitoramento. |
| Recomendado | 1 VPS ou 1 VM em virtualizador (Proxmox, VMware, Hyper-V) | 2 vCPU, 4 GB RAM, 40 GB SSD | Modo JVM com Docker Compose. Sobra cerca de 1,5 GB para Prometheus e Grafana (cerca de 400 MB) e para picos. |
| Alta disponibilidade | 2 VMs de aplicação + banco gerenciado na nuvem ou VM de banco com réplica | App: 2 × (2 vCPU, 2–4 GB). Banco: 2 vCPU, 4 GB, 50 GB SSD | Balanceador na frente usando `/q/health/ready`. Cair uma VM não para o atendimento. |

Cuidados por tipo de hospedagem:

- **Virtualizador próprio:** reservar a memória da VM (sem *overcommit* nem *ballooning*) e usar disco em SSD. MySQL sofre muito quando o hipervisor tira memória dele.
- **Nuvem:** instâncias de CPU com créditos (burstable) servem bem, porque o uso médio de CPU fica perto de zero. Banco gerenciado elimina o trabalho de backup e atualização, mas costuma custar mais que a VM da aplicação.
- **VPS:** conferir se o disco é SSD/NVMe e se a RAM é dedicada. Fechar no firewall todas as portas, menos 443; a porta 3306 do MySQL nunca fica exposta (no compose ela só escuta em `127.0.0.1`). Em produção, deixe só o proxy reverso publicado e tire os `ports` dos serviços.

### Como validar as estimativas

1. Subir tudo com `docker compose --profile apps up -d --build` (já com os limites de memória da tabela).
2. Rodar um teste de carga com k6: 20 usuários virtuais por 5 minutos chamando `listarTodos`, `visitantes/almoco` e `empresta_carrinho`.
3. Acompanhar `docker stats` (RAM e CPU) e `/q/metrics` (latência p95, estado do circuito).
4. Repetir com o `usuarios-service` derrubado para medir o pior caso do fallback.


### README.md feito com auxílio do ClaudeCode em alguns pontos específicos sobre infraestrutura e preparação do arquivo, para adequar à boas práticas.
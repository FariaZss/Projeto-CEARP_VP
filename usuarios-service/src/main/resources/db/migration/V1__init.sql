-- Schema cearp_usuarios (dono: usuarios-service)
CREATE TABLE usuario (
  id     BIGINT AUTO_INCREMENT PRIMARY KEY,
  nome   VARCHAR(120) NOT NULL,
  email  VARCHAR(160) NOT NULL,
  senha  VARCHAR(200) NOT NULL,
  perfil VARCHAR(20)  NOT NULL,
  ativo  BOOLEAN      NOT NULL DEFAULT TRUE,
  CONSTRAINT uk_usuario_email UNIQUE (email)
) ENGINE=InnoDB;

CREATE TABLE visitante (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  nome          VARCHAR(120) NOT NULL,
  cpf_rg        VARCHAR(20)  NOT NULL,
  tipo          VARCHAR(20)  NOT NULL,
  data_cadastro DATE         NOT NULL,
  status        VARCHAR(20)  NOT NULL,
  CONSTRAINT uk_visitante_cpf_rg UNIQUE (cpf_rg)
) ENGINE=InnoDB;

CREATE TABLE registro_acesso (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  visitante_id BIGINT      NOT NULL,
  data_hora    DATETIME(6) NOT NULL,
  tipo_acesso  VARCHAR(10) NOT NULL,
  CONSTRAINT fk_acesso_visitante FOREIGN KEY (visitante_id) REFERENCES visitante (id),
  INDEX idx_acesso_data (data_hora)
) ENGINE=InnoDB;

CREATE TABLE solicitacao_almoco (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  visitante_id BIGINT  NOT NULL,
  data         DATE    NOT NULL,
  sincronizado BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT fk_solicitacao_visitante FOREIGN KEY (visitante_id) REFERENCES visitante (id),
  CONSTRAINT uk_solicitacao_visitante_data UNIQUE (visitante_id, data),
  INDEX idx_solicitacao_pendente (sincronizado)
) ENGINE=InnoDB;

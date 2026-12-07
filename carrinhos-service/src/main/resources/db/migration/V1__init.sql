-- Schema cearp_carrinhos (dono: carrinhos-service)
CREATE TABLE carrinho (
  id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
  codigo_identificacao VARCHAR(30)  NOT NULL,
  status               VARCHAR(20)  NOT NULL,
  saude                VARCHAR(20)  NOT NULL,
  observacao           VARCHAR(255) NULL,
  CONSTRAINT uk_carrinho_codigo UNIQUE (codigo_identificacao),
  INDEX idx_carrinho_status (status)
) ENGINE=InnoDB;

CREATE TABLE emprestimo (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  carrinho_id    BIGINT      NOT NULL,
  visitante_id   BIGINT      NOT NULL,   -- ID do usuarios-service, sem FK (outro banco)
  data_retirada  DATETIME(6) NOT NULL,
  data_devolucao DATETIME(6) NULL,
  status         VARCHAR(20) NOT NULL,
  CONSTRAINT fk_emprestimo_carrinho FOREIGN KEY (carrinho_id) REFERENCES carrinho (id),
  INDEX idx_emp_visitante (visitante_id, status),
  INDEX idx_emp_carrinho (carrinho_id, status)
) ENGINE=InnoDB;

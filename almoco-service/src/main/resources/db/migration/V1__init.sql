-- Schema cearp_almoco (dono: almoco-service)
CREATE TABLE cardapio (
  id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
  data                 DATE         NOT NULL,
  descricao            VARCHAR(500) NOT NULL,
  refeicoes_planejadas INT          NOT NULL,
  CONSTRAINT uk_cardapio_data UNIQUE (data)
) ENGINE=InnoDB;

CREATE TABLE registro_almoco (
  id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
  data_hora          DATETIME(6) NOT NULL,
  cardapio_id        BIGINT      NULL,
  visitante_id       BIGINT      NULL,   -- ID do usuarios-service, sem FK (outro banco); vazio = avulso
  quantidade_servida INT         NOT NULL DEFAULT 1,
  CONSTRAINT fk_registro_cardapio FOREIGN KEY (cardapio_id) REFERENCES cardapio (id),
  INDEX idx_registro_data (data_hora),
  INDEX idx_registro_visitante (visitante_id, data_hora)
) ENGINE=InnoDB;

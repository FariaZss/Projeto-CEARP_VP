#!/bin/bash
# Executado pelo MySQL só na PRIMEIRA subida (volume vazio).
# Cria um schema e um usuário por microsserviço; cada usuário só tem acesso ao próprio schema
# (padrão "database per service" garantido pelo banco).
# As senhas vêm das variáveis de ambiente definidas no docker-compose.yml / .env.

mysql --protocol=socket -uroot -p"${MYSQL_ROOT_PASSWORD}" <<SQL
CREATE DATABASE IF NOT EXISTS cearp_usuarios  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS cearp_carrinhos CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS cearp_almoco    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'usuarios_app'@'%'  IDENTIFIED BY '${USUARIOS_DB_PASSWORD}';
CREATE USER IF NOT EXISTS 'carrinhos_app'@'%' IDENTIFIED BY '${CARRINHOS_DB_PASSWORD}';
CREATE USER IF NOT EXISTS 'almoco_app'@'%'    IDENTIFIED BY '${ALMOCO_DB_PASSWORD}';

GRANT ALL PRIVILEGES ON cearp_usuarios.*  TO 'usuarios_app'@'%';
GRANT ALL PRIVILEGES ON cearp_carrinhos.* TO 'carrinhos_app'@'%';
GRANT ALL PRIVILEGES ON cearp_almoco.*    TO 'almoco_app'@'%';
FLUSH PRIVILEGES;
SQL

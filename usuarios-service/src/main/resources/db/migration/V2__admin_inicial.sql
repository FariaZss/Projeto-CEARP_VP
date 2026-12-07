-- Administrador inicial: admin@cearp.org.br / admin123
-- TROQUE A SENHA no primeiro acesso (PUT /usuarios/atualiza/1).
INSERT INTO usuario (nome, email, senha, perfil, ativo) VALUES (
  'Administrador',
  'admin@cearp.org.br',
  'pbkdf2_sha256$210000$xakwWnR8e2Ya6NEiH4cHqg==$67gD0KxNZHbRo7FlQaU8iXvZ+7tPV1tEzYwRgI14a60=',
  'ADMIN',
  TRUE
);

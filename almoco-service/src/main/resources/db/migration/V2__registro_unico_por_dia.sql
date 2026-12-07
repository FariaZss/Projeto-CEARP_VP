-- Garante no banco "um almoço por visitante por dia", mesmo com duas chamadas simultâneas
-- (retry do Fault Tolerance + reenvio agendado). visitante_id NULL (avulso) não entra na regra.
-- Se o banco de teste já tiver duplicados, remova-os antes (ou recrie o volume do MySQL).
ALTER TABLE registro_almoco
  ADD COLUMN dia DATE GENERATED ALWAYS AS (DATE(data_hora)) STORED,
  ADD CONSTRAINT uk_registro_visitante_dia UNIQUE (visitante_id, dia);

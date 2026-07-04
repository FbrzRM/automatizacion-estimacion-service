-- Ejecutiva con datos completos
INSERT INTO ejecutiva_comercial (id, nombre, departamento, oficina)
VALUES (1, 'María García López', 'Ventas Norte', 'Oficina Central Monterrey');

-- Cliente CON ejecutiva asignada
INSERT INTO cliente (id, nombre, ejecutiva_id)
VALUES (10, 'Empresa ABC S.A.', 1);

-- Cliente SIN ejecutiva asignada
INSERT INTO cliente (id, nombre, ejecutiva_id)
VALUES (20, 'Empresa XYZ S.A.', NULL);

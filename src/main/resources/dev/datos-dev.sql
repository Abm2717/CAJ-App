-- Datos de prueba SOLO para el perfil "dev" (H2 en memoria). No se cargan en las pruebas.
INSERT INTO cuentas.cliente (id, nombre_completo, creado_en)
VALUES ('11111111-1111-1111-1111-111111111111', 'Ana López', CURRENT_TIMESTAMP);

INSERT INTO cuentas.cuenta (id, cliente_id, numero, saldo, moneda, estado, version, actualizado_en)
VALUES ('22222222-2222-2222-2222-222222222222', '11111111-1111-1111-1111-111111111111', '0000001234', 1000.00, 'MXN', 'ACTIVA', 0, CURRENT_TIMESTAMP);

INSERT INTO cuentas.cuenta (id, cliente_id, numero, saldo, moneda, estado, version, actualizado_en)
VALUES ('33333333-3333-3333-3333-333333333333', '11111111-1111-1111-1111-111111111111', '0000005678', 5000.00, 'MXN', 'ACTIVA', 0, CURRENT_TIMESTAMP);

INSERT INTO cajero.cajero (id, codigo, ubicacion, estado)
VALUES ('44444444-4444-4444-4444-444444444444', 'CAJ-001', 'Sucursal Hermosillo', 'ACTIVO');

INSERT INTO cajero.inventario_billete (cajero_id, denominacion, disponibles, reservados, version)
VALUES ('44444444-4444-4444-4444-444444444444', 200, 100, 0, 0);

INSERT INTO cajero.inventario_billete (cajero_id, denominacion, disponibles, reservados, version)
VALUES ('44444444-4444-4444-4444-444444444444', 500, 100, 0, 0);

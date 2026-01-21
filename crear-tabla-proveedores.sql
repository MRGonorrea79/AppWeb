-- Script SQL para crear la tabla de proveedores con relación Many-to-Many
-- Base de datos: Tienda (PostgreSQL)

-- Crear la tabla proveedores (sin campo tipo_prendas)
CREATE TABLE IF NOT EXISTS proveedores (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    contacto VARCHAR(255)
);

-- Crear la tabla intermedia para la relación Many-to-Many
CREATE TABLE IF NOT EXISTS proveedor_tipo_prenda (
    proveedor_id BIGINT NOT NULL,
    tipo_prenda_id BIGINT NOT NULL,
    PRIMARY KEY (proveedor_id, tipo_prenda_id),
    FOREIGN KEY (proveedor_id) REFERENCES proveedores(id) ON DELETE CASCADE,
    FOREIGN KEY (tipo_prenda_id) REFERENCES tipo_prenda(id) ON DELETE CASCADE
);

-- Insertar proveedores de ejemplo
INSERT INTO proveedores (nombre, contacto) VALUES
('Textiles SA', 'textiles@example.com | +593 99 123 4567'),
('Deportes Pro', 'deportes@example.com | +593 98 765 4321'),
('Fashion Group', 'fashion@example.com | +593 97 555 1234'),
('Estilo Urbano', 'urbano@example.com | +593 96 888 9999'),
('Accesorios Plus', 'accesorios@example.com | +593 95 444 5555');

-- Asignar tipos de prenda a los proveedores (relación Many-to-Many)
-- Nota: Asegúrate de que los IDs de tipo_prenda existan en tu BD
-- Textiles SA provee: Camisetas (id=1) y Pantalones (id=3)
INSERT INTO proveedor_tipo_prenda (proveedor_id, tipo_prenda_id) VALUES
(1, 1), -- Textiles SA -> Camisetas
(1, 3); -- Textiles SA -> Pantalones

-- Deportes Pro provee: Camisetas (id=1) y Hoddies (id=4)
INSERT INTO proveedor_tipo_prenda (proveedor_id, tipo_prenda_id) VALUES
(2, 1), -- Deportes Pro -> Camisetas
(2, 4); -- Deportes Pro -> Hoddies

-- Fashion Group provee: Camisetas, Gorras y Hoddies
INSERT INTO proveedor_tipo_prenda (proveedor_id, tipo_prenda_id) VALUES
(3, 1), -- Fashion Group -> Camisetas
(3, 2), -- Fashion Group -> Gorras
(3, 4); -- Fashion Group -> Hoddies

-- Estilo Urbano provee: Pantalones y Hoddies
INSERT INTO proveedor_tipo_prenda (proveedor_id, tipo_prenda_id) VALUES
(4, 3), -- Estilo Urbano -> Pantalones
(4, 4); -- Estilo Urbano -> Hoddies

-- Accesorios Plus provee: Gorras
INSERT INTO proveedor_tipo_prenda (proveedor_id, tipo_prenda_id) VALUES
(5, 2); -- Accesorios Plus -> Gorras

-- Consultar todos los proveedores con sus tipos de prenda (usando JOIN)
SELECT p.id, p.nombre, p.contacto, STRING_AGG(tp.descripcion, ', ') as tipos_prenda
FROM proveedores p
LEFT JOIN proveedor_tipo_prenda ptp ON p.id = ptp.proveedor_id
LEFT JOIN tipo_prenda tp ON ptp.tipo_prenda_id = tp.id
GROUP BY p.id, p.nombre, p.contacto
ORDER BY p.id;

-- Consultar proveedores que proveen un tipo específico (ej: Camisetas)
SELECT DISTINCT p.id, p.nombre, p.contacto
FROM proveedores p
JOIN proveedor_tipo_prenda ptp ON p.id = ptp.proveedor_id
JOIN tipo_prenda tp ON ptp.tipo_prenda_id = tp.id
WHERE LOWER(tp.descripcion) LIKE LOWER('%camisetas%');

-- Consultar proveedores por nombre
SELECT * FROM proveedores WHERE LOWER(nombre) LIKE LOWER('%textiles%');

-- Actualizar un proveedor (solo datos básicos)
UPDATE proveedores
SET contacto = 'nuevo@example.com | +593 99 999 9999'
WHERE id = 1;

-- Agregar un nuevo tipo de prenda a un proveedor existente
INSERT INTO proveedor_tipo_prenda (proveedor_id, tipo_prenda_id) VALUES (1, 2); -- Textiles SA ahora también provee Gorras

-- Eliminar un tipo de prenda de un proveedor
DELETE FROM proveedor_tipo_prenda WHERE proveedor_id = 1 AND tipo_prenda_id = 2;

-- Eliminar un proveedor (la tabla intermedia se limpia automáticamente con ON DELETE CASCADE)
DELETE FROM proveedores WHERE id = 5;

-- Verificar la estructura de las tablas
SELECT
    column_name,
    data_type,
    character_maximum_length,
    is_nullable
FROM information_schema.columns
WHERE table_name IN ('proveedores', 'proveedor_tipo_prenda')
ORDER BY table_name, ordinal_position;

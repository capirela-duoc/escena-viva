-- =====================================================================
--  EFT DSY1102 - Programación Orientada a Objetos
--  Caso: Taller de escenografía "Escena Viva"
--  Motor: MySQL 8.0.16 o superior (se requieren CHECK activos)
--  Todos los datos son ficticios (C8).
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS escena_viva;
CREATE DATABASE escena_viva
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_spanish_ci;

USE escena_viva;

-- ---------------------------------------------------------------------
--  C4. Entidad relacionada: Compañía teatral (lado "uno")
-- ---------------------------------------------------------------------
CREATE TABLE compania (
    codigo  VARCHAR(10)  NOT NULL,
    nombre  VARCHAR(80)  NOT NULL,
    CONSTRAINT pk_compania        PRIMARY KEY (codigo),
    CONSTRAINT ck_compania_codigo CHECK (TRIM(codigo) <> ''),
    CONSTRAINT ck_compania_nombre CHECK (TRIM(nombre) <> '')
);

-- RF3: la búsqueda en tiempo real se hace por nombre de la compañía
CREATE INDEX idx_compania_nombre ON compania (nombre);

-- ---------------------------------------------------------------------
--  C1. Elemento principal: EncargoEscenografia (lado "muchos")
--  Una sola tabla para la jerarquía (Panel / Utileria) con columna "tipo".
--  Las columnas propias de cada tipo quedan en NULL para el otro tipo.
--  El valor calculado (C2) NO se guarda: lo calcula cada clase en Java
--  con calcularValor() (polimorfismo + interfaz IValorizable).
-- ---------------------------------------------------------------------
CREATE TABLE encargo (
    -- Datos comunes
    codigo          CHAR(8)       NOT NULL,
    descripcion     VARCHAR(150)  NOT NULL,
    fecha_registro  DATE          NOT NULL DEFAULT (CURRENT_DATE),
    tipo            ENUM('PANEL','UTILERIA') NOT NULL,
    estado          ENUM('REGISTRADO','EN_PROCESO','LISTO','CERRADO')
                    NOT NULL DEFAULT 'REGISTRADO',
    compania_codigo VARCHAR(10)   NOT NULL,

    -- Datos propios de Panel
    ancho           DECIMAL(3,2)  NULL,
    alto            DECIMAL(3,2)  NULL,
    material        ENUM('CARTON','MADERA','ESPUMA') NULL,

    -- Datos propios de Utilería
    objetos         TINYINT       NULL,
    detalle         ENUM('SIMPLE','MEDIO','COMPLEJO') NULL,

    CONSTRAINT pk_encargo PRIMARY KEY (codigo),

    -- C4. Relación uno a muchos: una compañía tiene varios encargos
    CONSTRAINT fk_encargo_compania FOREIGN KEY (compania_codigo)
        REFERENCES compania (codigo)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT,

    -- C5. Formato del identificador: ESC-0000
    CONSTRAINT ck_encargo_codigo CHECK (codigo REGEXP '^ESC-[0-9]{4}$'),

    -- C7. Obligatorios no vacíos
    CONSTRAINT ck_encargo_descripcion CHECK (TRIM(descripcion) <> ''),

    -- C7. Rangos numéricos
    CONSTRAINT ck_encargo_ancho   CHECK (ancho   IS NULL OR ancho   BETWEEN 0.5 AND 5),
    CONSTRAINT ck_encargo_alto    CHECK (alto    IS NULL OR alto    BETWEEN 0.5 AND 5),
    CONSTRAINT ck_encargo_objetos CHECK (objetos IS NULL OR objetos BETWEEN 1 AND 20),

    -- RF6 / C1. Cada tipo usa solo sus propios datos
    CONSTRAINT ck_encargo_datos_tipo CHECK (
        (tipo = 'PANEL'
            AND ancho IS NOT NULL AND alto IS NOT NULL AND material IS NOT NULL
            AND objetos IS NULL AND detalle IS NULL)
        OR
        (tipo = 'UTILERIA'
            AND objetos IS NOT NULL AND detalle IS NOT NULL
            AND ancho IS NULL AND alto IS NULL AND material IS NULL)
    )
);

-- Apoyo para R2 (conteo por compañía) y R3 (conteo por tipo/estado)
CREATE INDEX idx_encargo_compania    ON encargo (compania_codigo);
CREATE INDEX idx_encargo_tipo_estado ON encargo (tipo, estado);

-- ---------------------------------------------------------------------
--  C5. El código no puede modificarse una vez registrado
-- ---------------------------------------------------------------------
DELIMITER $$
CREATE TRIGGER trg_encargo_codigo_inmutable
BEFORE UPDATE ON encargo
FOR EACH ROW
BEGIN
    IF NEW.codigo <> OLD.codigo THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El código del encargo no puede modificarse.';
    END IF;
END$$
DELIMITER ;

-- ---------------------------------------------------------------------
--  Datos de prueba (ficticios)
-- ---------------------------------------------------------------------
INSERT INTO compania (codigo, nombre) VALUES
    ('CIA-001', 'Compañía Telón Azul'),
    ('CIA-002', 'Teatro Los Faroles'),
    ('CIA-003', 'Colectivo Bambalinas');

INSERT INTO encargo
    (codigo, descripcion, fecha_registro, tipo, estado, compania_codigo,
     ancho, alto, material, objetos, detalle)
VALUES
    ('ESC-0001', 'Fondo de bosque para acto 1',   '2026-11-20', 'PANEL',    'REGISTRADO', 'CIA-001', 3.00, 2.50, 'MADERA', NULL, NULL),
    ('ESC-0002', 'Ventana de castillo',           '2026-11-22', 'PANEL',    'EN_PROCESO', 'CIA-002', 1.50, 2.00, 'ESPUMA', NULL, NULL),
    ('ESC-0003', 'Puerta de cocina',              '2026-11-25', 'PANEL',    'LISTO',      'CIA-003', 1.00, 2.20, 'CARTON', NULL, NULL),
    ('ESC-0004', 'Vajilla y copas de banquete',   '2026-11-26', 'UTILERIA', 'REGISTRADO', 'CIA-001', NULL, NULL, NULL,     12,   'MEDIO'),
    ('ESC-0005', 'Coronas y cetros reales',       '2026-11-28', 'UTILERIA', 'EN_PROCESO', 'CIA-002', NULL, NULL, NULL,     5,    'COMPLEJO'),
    ('ESC-0006', 'Libros antiguos para estante',  '2026-12-01', 'UTILERIA', 'CERRADO',    'CIA-003', NULL, NULL, NULL,     20,   'SIMPLE');

-- ---------------------------------------------------------------------
--  Consultas de referencia para el DAO (JDBC con PreparedStatement)
-- ---------------------------------------------------------------------

-- RF2: listar encargos con su compañía (el valor se calcula en Java)
-- SELECT e.*, c.nombre AS compania_nombre
-- FROM encargo e
-- JOIN compania c ON c.codigo = e.compania_codigo
-- ORDER BY e.codigo;

-- RF3: búsqueda por código o por nombre de compañía
-- SELECT e.*, c.nombre AS compania_nombre
-- FROM encargo e
-- JOIN compania c ON c.codigo = e.compania_codigo
-- WHERE e.codigo LIKE CONCAT('%', ?, '%')
--    OR c.nombre LIKE CONCAT('%', ?, '%')
-- ORDER BY e.codigo;

-- R2: cantidad de encargos de una compañía (máximo 5)
-- SELECT COUNT(*) FROM encargo WHERE compania_codigo = ?;

-- R3: encargos activos de un tipo, sin contar los Cerrados (máximo 8)
-- SELECT COUNT(*) FROM encargo WHERE tipo = ? AND estado <> 'CERRADO';

-- Siguiente código disponible (opcional, para sugerirlo en el formulario)
-- SELECT CONCAT('ESC-', LPAD(COALESCE(MAX(CAST(SUBSTRING(codigo, 5) AS UNSIGNED)), 0) + 1, 4, '0'))
-- FROM encargo;

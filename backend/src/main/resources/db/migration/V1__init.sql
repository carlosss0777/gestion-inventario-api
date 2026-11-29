-------------------------------------------------------
-- SCRIPT DE CREACION DE TABLAS --
-------------------------------------------------------

-- Categorias
CREATE TABLE categorias(
	id_categoria SERIAL PRIMARY KEY,
	nombre_categoria VARCHAR(150) NOT NULL,
	descripcion VARCHAR(200),
	activo BOOLEAN NOT NULL DEFAULT TRUE
);

-- Proveedores
CREATE TABLE proveedores(
	id_proveedor SERIAL PRIMARY KEY,
	nombre_proveedor VARCHAR(150) NOT NULL,
	correo VARCHAR(100) NOT NULL UNIQUE,
	telefono VARCHAR(9) NOT NULL,
	direccion VARCHAR(150) NOT NULL,
	activo BOOLEAN NOT NULL DEFAULT TRUE
);

-- Usuarios
CREATE TABLE usuarios(
	id_usuario SERIAL PRIMARY KEY,
	nombre_usuario VARCHAR(150) NOT NULL,
	apellido_usuario VARCHAR(150) NOT NULL,
	username VARCHAR(50) NOT NULL,
	password_hash VARCHAR(300) NOT NULL,
	rol VARCHAR(20) NOT NULL CHECK(rol IN ('ADMIN', 'OPERADOR')),
	activo BOOLEAN NOT NULL DEFAULT TRUE,
	fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

	UNIQUE (username)
);

-- Productos
CREATE TABLE productos(
	id_producto SERIAL PRIMARY KEY,
	id_categoria INTEGER NOT NULL REFERENCES categorias(id_categoria),
	nombre_producto VARCHAR(100) NOT NULL,
	precio DECIMAL(10,2) NOT NULL CHECK(precio >= 0),
	stock_actual INTEGER NOT NULL CHECK(stock_actual >= 0) DEFAULT 0,
	stock_minimo INTEGER NOT NULL CHECK(stock_minimo >= 0) DEFAULT 4,
	activo BOOLEAN NOT NULL DEFAULT TRUE,
	descripcion VARCHAR(200)
);

-- Producto_Proveedor
CREATE TABLE producto_proveedor(
	id_producto_proveedor SERIAL PRIMARY KEY,
	id_producto INTEGER NOT NULL REFERENCES productos(id_producto),
	id_proveedor INTEGER NOT NULL REFERENCES proveedores(id_proveedor),
	precio_compra DECIMAL(10,2) NOT NULL CHECK(precio_compra >= 0),

	UNIQUE (id_producto, id_proveedor)
);

-- Ventas
CREATE TABLE ventas(
	id_venta SERIAL PRIMARY KEY,
	id_usuario INTEGER NOT NULL REFERENCES usuarios(id_usuario),
	nombre_cliente VARCHAR(100) NOT NULL,
	estado VARCHAR NOT NULL CHECK(estado IN ('COMPLETADA', 'ANULADA')),
	total DECIMAL(10,2) NOT NULL CHECK(total >= 0),
	fecha_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Detalle_Venta
CREATE TABLE detalle_venta(
	id_detalle_venta SERIAL PRIMARY KEY,
	id_venta INTEGER NOT NULL REFERENCES ventas(id_venta),
	id_producto INTEGER NOT NULL REFERENCES productos(id_producto),
	cantidad INTEGER NOT NULL CHECK(cantidad > 0),
	precio_unitario DECIMAL(10,2) NOT NULL CHECK(precio_unitario >= 0)
);

-- Compras
CREATE TABLE compras(
	id_compra SERIAL PRIMARY KEY,
	id_proveedor INTEGER NOT NULL REFERENCES proveedores(id_proveedor),
	id_usuario INTEGER NOT NULL REFERENCES usuarios(id_usuario),
	estado VARCHAR NOT NULL CHECK(estado IN ('PENDIENTE', 'RECIBIDA', 'CANCELADA')),
	total DECIMAL(10,2) NOT NULL CHECK(total >= 0),
	observaciones VARCHAR(200),
	fecha_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Detalle_Compra
CREATE TABLE detalle_compra(
	id_detalle_compra SERIAL PRIMARY KEY,
	id_compra INTEGER NOT NULL REFERENCES compras(id_compra),
	id_producto INTEGER NOT NULL REFERENCES productos(id_producto),
	cantidad INTEGER NOT NULL CHECK(cantidad > 0),
	costo_unitario DECIMAL(10,2) NOT NULL CHECK(costo_unitario >= 0)
);

-- Movimiento_Inventario
CREATE TABLE movimiento_inventario(
	id_movimiento SERIAL PRIMARY KEY,
	id_producto INTEGER NOT NULL REFERENCES productos(id_producto),
	id_usuario INTEGER NOT NULL REFERENCES usuarios(id_usuario),
	id_venta INTEGER REFERENCES ventas(id_venta),
	id_compra INTEGER REFERENCES compras(id_compra),
	tipo_movimiento VARCHAR(20) NOT NULL CHECK(tipo_movimiento IN ('ENTRADA', 'SALIDA')),
	fecha_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
	cantidad INTEGER NOT NULL CHECK(cantidad > 0),
	tipo_origen VARCHAR(100) NOT NULL CHECK (
  								(tipo_origen = 'COMPRA' AND id_compra IS NOT NULL AND id_venta IS NULL) OR
  								(tipo_origen = 'VENTA'  AND id_venta  IS NOT NULL AND id_compra IS NULL)),
	motivo VARCHAR(150)
);
package org.example.databaseConfig;



import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * Crea las tablas si no existen.
 * Actualización en cascada (ON UPDATE CASCADE) en todas las claves foráneas.
 * Borrado: se arrastran los datos dependientes (líneas, ingredientes, subtipos) pero se RESTRINGE
 * borrar clientes con pedidos, productos usados en pedidos e ingredientes usados en productos.
 */
public final class SchemaInitializer {

    private static final List<String> TABLAS = List.of(
            """
            CREATE TABLE IF NOT EXISTS cliente (
                id INT AUTO_INCREMENT PRIMARY KEY,
                nombre VARCHAR(100) NOT NULL,
                dni VARCHAR(100) NOT NULL,
                email VARCHAR(150) NOT NULL UNIQUE,
                password VARCHAR(64) NOT NULL,
                direccion VARCHAR(200) NULL,
                telefono VARCHAR(20) NULL
            )""",
            """
            CREATE TABLE IF NOT EXISTS ingrediente (
                id INT AUTO_INCREMENT PRIMARY KEY,
                nombre VARCHAR(100) NOT NULL UNIQUE,
                stock INT NOT NULL
            )""",
            """
            CREATE TABLE IF NOT EXISTS producto (
                id INT AUTO_INCREMENT PRIMARY KEY,
                nombre VARCHAR(100) NOT NULL,
                precio DECIMAL(8,2) NOT NULL
            )""",
            """
            CREATE TABLE IF NOT EXISTS pizza (
                id INT PRIMARY KEY,
                es_vegano BOOLEAN NULL,
                FOREIGN KEY (id) REFERENCES producto(id) ON UPDATE CASCADE ON DELETE CASCADE
            )""",
            """
            CREATE TABLE IF NOT EXISTS bebida (
                id INT PRIMARY KEY,
                FOREIGN KEY (id) REFERENCES producto(id) ON UPDATE CASCADE ON DELETE CASCADE
            )""",
            """
            CREATE TABLE IF NOT EXISTS pasta (
                id INT PRIMARY KEY,
                es_vegano BOOLEAN NULL,
                FOREIGN KEY (id) REFERENCES producto(id) ON UPDATE CASCADE ON DELETE CASCADE
            )""",
            """
            CREATE TABLE IF NOT EXISTS producto_ingrediente (
                id INT AUTO_INCREMENT PRIMARY KEY,
                producto_id INT NOT NULL,
                ingrediente_id INT NOT NULL,
                UNIQUE (producto_id, ingrediente_id),
                FOREIGN KEY (producto_id) REFERENCES producto(id) ON UPDATE CASCADE ON DELETE CASCADE,
                FOREIGN KEY (ingrediente_id) REFERENCES ingrediente(id) ON UPDATE CASCADE ON DELETE RESTRICT
            )""",
            """
            CREATE TABLE IF NOT EXISTS producto_config (
                id INT AUTO_INCREMENT PRIMARY KEY,
                producto_id INT NOT NULL,
                size ENUM('PEQUENA','MEDIANA','GRANDE') NOT NULL,
                precio DECIMAL(8,2) NOT NULL,
                UNIQUE (producto_id, size),
                FOREIGN KEY (producto_id) REFERENCES producto(id) ON UPDATE CASCADE ON DELETE CASCADE
            )""",
            """
            CREATE TABLE IF NOT EXISTS pedido (
                id INT AUTO_INCREMENT PRIMARY KEY,
                cliente_id INT NOT NULL,
                fecha DATETIME NOT NULL,
                precioTotal float NOT NULL,
                estado ENUM('PENDIENTE','FINALIZADO','CANCELADO','ENTREGADO') NOT NULL DEFAULT 'PENDIENTE',
                metodo_pago ENUM('EFECTIVO','TARJETA','BIZUM') NULL,
                FOREIGN KEY (cliente_id) REFERENCES cliente(id) ON UPDATE CASCADE ON DELETE RESTRICT
            )""",
            """
            CREATE TABLE IF NOT EXISTS linea_pedido (
                id INT AUTO_INCREMENT PRIMARY KEY,
                pedido_id INT NOT NULL,
                producto_id INT NOT NULL,
                cantidad INT NOT NULL CHECK (cantidad > 0),
                FOREIGN KEY (pedido_id) REFERENCES pedido(id) ON UPDATE CASCADE ON DELETE CASCADE,
                FOREIGN KEY (producto_id) REFERENCES producto(id) ON UPDATE CASCADE ON DELETE RESTRICT
            )"""
    );

    private SchemaInitializer() {
    }

    public static void crearTablas() {
        Transaccion.ejecutar(SchemaInitializer::ejecutarScript);
    }

    private static Void ejecutarScript(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            for (String ddl : TABLAS) {
                st.execute(ddl);
            }
        }
        return null;
    }

}

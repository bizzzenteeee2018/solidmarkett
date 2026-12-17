package solidmarkett.datos;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Conexion {

    private static final Path CONFIGURACION = Path.of("config", "db.properties");

    private Conexion() {
    }

    public static Connection abrir() throws SQLException {
        Properties propiedades = new Properties();
        try (Reader lector = Files.newBufferedReader(CONFIGURACION, StandardCharsets.UTF_8)) {
            propiedades.load(lector);
        } catch (IOException e) {
            throw new IllegalStateException("Falta el archivo config/db.properties. "
                    + "Copia config/db.properties.example y completa tus datos.", e);
        }
        return DriverManager.getConnection(propiedades.getProperty("db.url"),
                propiedades.getProperty("db.usuario"), propiedades.getProperty("db.clave"));
    }
}

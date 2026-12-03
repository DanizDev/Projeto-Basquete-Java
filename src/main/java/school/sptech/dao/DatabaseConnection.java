package school.sptech.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gerencia conexões JDBC com o banco de dados H2 e executa o script de criação de tabelas.
 */
public class DatabaseConnection {

    private static final String DEFAULT_URL =
            "jdbc:h2:file:./data/Projeto-Basquete;MODE=MySQL;DATABASE_TO_LOWER=TRUE;AUTO_SERVER=TRUE";
    private static final String DEFAULT_USER = "sa";
    private static final String DEFAULT_PASSWORD = "";

    private final String jdbcUrl;
    private final String user;
    private final String password;

    public DatabaseConnection() {
        this(DEFAULT_URL, DEFAULT_USER, DEFAULT_PASSWORD);
    }

    public DatabaseConnection(String jdbcUrl, String user, String password) {
        this.jdbcUrl = jdbcUrl;
        this.user = user;
        this.password = password;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, user, password);
    }

    public void inicializarBanco() {
        String sql = carregarSchemaSql();
        String sqlSemComentarios = removerComentariosLinha(sql);
        String[] comandos = sqlSemComentarios.split(";");

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            for (String comando : comandos) {
                String trimmed = comando.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao inicializar esquema do banco de dados: " + e.getMessage(), e);
        }
    }

    private String carregarSchemaSql() {
        try (InputStream is = DatabaseConnection.class.getResourceAsStream("/schema.sql")) {
            if (is != null) {
                return new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }
            Path localPath = Path.of("database", "schema.sql");
            if (Files.exists(localPath)) {
                return Files.readString(localPath, StandardCharsets.UTF_8);
            }
            throw new IllegalStateException("Arquivo schema.sql não encontrado no classpath nem em database/schema.sql.");
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao ler schema.sql: " + e.getMessage(), e);
        }
    }

    private String removerComentariosLinha(String sql) {
        StringBuilder sb = new StringBuilder();
        for (String linha : sql.split("\\R")) {
            String trimmed = linha.trim();
            if (!trimmed.startsWith("--")) {
                sb.append(linha).append('\n');
            }
        }
        return sb.toString();
    }
}

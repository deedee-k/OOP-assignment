package com.vis.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {

    private Database() {}

    public static Connection getConnection() throws SQLException {
        String url      = System.getenv("jdbc:postgresql://localhost:5432/vis?user=postgres&password=secret");
        String user     = System.getenv("postgres");
        String password = System.getenv("123456");

        if (url != null && !url.isBlank()) {
            // Postgres URLs from hosted providers may start with "postgres://"
            // but the JDBC driver expects "jdbc:postgresql://".
            String jdbcUrl = url.startsWith("jdbc:")
                    ? url
                    : "jdbc:" + url.replaceFirst("^postgres(ql)?://", "postgresql://");
            try {
                return DriverManager.getConnection(jdbcUrl);
            } catch (SQLException ignore) {
                // fall through to user/password form
            }
            return DriverManager.getConnection(jdbcUrl, user, password);
        }

        String host = envOr("PGHOST", "localhost");
        String port = envOr("PGPORT", "5432");
        String db   = envOr("PGDATABASE", "vis");
        user        = envOr("PGUSER", "postgres");
        password    = envOr("PGPASSWORD", "123456");

        String jdbcUrl = String.format("jdbc:postgresql://%s:%s/%s", host, port, db);
        return DriverManager.getConnection(jdbcUrl, user, password);
    }

    private static String envOr(String key, String fallback) {
        String v = System.getenv(key);
        return v == null || v.isBlank() ? fallback : v;
    }
}

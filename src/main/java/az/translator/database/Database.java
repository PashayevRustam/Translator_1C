package az.translator.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static final String URL =
            "jdbc:sqlite:translations.db";

    private static Connection connection;

    public static void initialize() throws SQLException {

        if (connection != null)
            return;

        connection = DriverManager.getConnection(URL);

        try (Statement statement = connection.createStatement()) {

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS translations
                    (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,

                        source TEXT NOT NULL UNIQUE,

                        target TEXT,

                        source_language TEXT NOT NULL,

                        target_language TEXT NOT NULL,

                        translated INTEGER NOT NULL DEFAULT 0,

                        last_error TEXT,

                        translated_at DATETIME,

                        created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

                        updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS translation_occurrences
                    (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,

                        translation_id INTEGER NOT NULL,

                        file TEXT NOT NULL,

                        node TEXT NOT NULL,

                        language TEXT NOT NULL,

                        FOREIGN KEY (translation_id)
                        REFERENCES translations(id)
                    )
                    """);

        }

    }

    public static Connection getConnection() {
        return connection;
    }

}
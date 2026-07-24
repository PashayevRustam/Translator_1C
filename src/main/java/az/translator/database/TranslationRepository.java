package az.translator.database;

import az.translator.model.TranslationRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class TranslationRepository {

    public void saveAll(Collection<TranslationRecord> records) throws SQLException {

        Connection connection = Database.getConnection();

        String sql = """
                INSERT OR IGNORE INTO translations
                (
                    source,
                    source_language,
                    target_language
                )
                VALUES
                (
                    ?, ?, ?
                )
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (TranslationRecord record : records) {

                statement.setString(1, record.getSource());
                statement.setString(2, "ru");
                statement.setString(3, "az");

                statement.addBatch();

            }

            statement.executeBatch();

        }

    }

    public List<TranslationRecord> getNotTranslated() throws SQLException {

        List<TranslationRecord> result =
                new ArrayList<>();

        Connection connection =
                Database.getConnection();

        String sql =
                """
                SELECT source
                FROM translations
                WHERE translated = 0
                ORDER BY id
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {

                result.add(

                        new TranslationRecord(

                                rs.getString("source")

                        )

                );

            }

        }

        return result;

    }

    public void updateTranslation(String source,
                                  String target) throws SQLException {

        String sql = """
            UPDATE translations
            SET
                target = ?,
                translated = 1,
                translated_at = CURRENT_TIMESTAMP,
                last_error = NULL,
                updated_at = CURRENT_TIMESTAMP
            WHERE source = ?
            """;

        try (PreparedStatement statement =
                     Database.getConnection().prepareStatement(sql)) {

            statement.setString(1, target);
            statement.setString(2, source);

            statement.executeUpdate();

        }

    }

    public void markError(String source,
                          String error) throws SQLException {

        String sql = """
            UPDATE translations
            SET
                last_error = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE source = ?
            """;

        try (PreparedStatement statement =
                     Database.getConnection().prepareStatement(sql)) {

            statement.setString(1, error);
            statement.setString(2, source);

            statement.executeUpdate();

        }

    }

    public int countNotTranslated() throws SQLException {

        String sql =
                """
                SELECT COUNT(*)
                FROM translations
                WHERE translated = 0
                """;

        try (PreparedStatement statement =
                     Database.getConnection().prepareStatement(sql);

             ResultSet rs = statement.executeQuery()) {

            rs.next();

            return rs.getInt(1);

        }

    }

    public List<TranslationRecord> getTranslatedRecords() throws SQLException {

        List<TranslationRecord> result = new ArrayList<>();

        String sql = """
            SELECT
                source,
                target
            FROM translations
            WHERE translated = 1
            AND target IS NOT NULL
            """;

        try (PreparedStatement statement =
                     Database.getConnection().prepareStatement(sql);

             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {

                TranslationRecord record =
                        new TranslationRecord(rs.getString("source"));

                record.setTarget(rs.getString("target"));

                result.add(record);

            }

        }

        return result;

    }

}
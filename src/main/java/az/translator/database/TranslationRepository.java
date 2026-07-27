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

    public List<TranslationRecord> getNotTranslated(int limit) throws SQLException {

        List<TranslationRecord> result = new ArrayList<>();

        String sql = """
    SELECT
        id,
        source
    FROM translations
    WHERE translated = 0
    ORDER BY id
    LIMIT ?
    """;

        try (PreparedStatement statement =
                     Database.getConnection().prepareStatement(sql)) {

            statement.setInt(1, limit);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    TranslationRecord record = new TranslationRecord(
                            rs.getLong("id"),
                            rs.getString("source")
                    );

                    result.add(record);

                }

            }

        }

        return result;

    }

    public void updateTranslation(long id,
                                  String target)
            throws SQLException {

        String sql = """
        UPDATE translations
        SET
            target = ?,
            translated = 1,
            translated_at = CURRENT_TIMESTAMP,
            last_error = NULL,
            updated_at = CURRENT_TIMESTAMP
        WHERE id = ?
        """;

        try (PreparedStatement statement =
                     Database.getConnection().prepareStatement(sql)) {

            statement.setString(1, target);
            statement.setLong(2, id);

            statement.executeUpdate();

        }

    }

    public void updateTranslations(Map<String, String> translations)
            throws SQLException {

        if (translations.isEmpty()) {
            return;
        }

        Connection connection = Database.getConnection();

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

        boolean autoCommit = connection.getAutoCommit();

        connection.setAutoCommit(false);

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (Map.Entry<String, String> entry : translations.entrySet()) {

                if (entry.getValue() == null) {
                    continue;
                }

                String target = entry.getValue().trim();

                if (target.isEmpty()) {
                    continue;
                }

                statement.setString(1, target);
                statement.setString(2, entry.getKey());

                statement.addBatch();

            }

            statement.executeBatch();

            connection.commit();

        } catch (Exception ex) {

            connection.rollback();

            throw ex;

        } finally {

            connection.setAutoCommit(autoCommit);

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
        id,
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
                        new TranslationRecord(
                                rs.getLong("id"),
                                rs.getString("source")
                        );

                record.setTarget(
                        rs.getString("target")
                );

                result.add(record);

            }

        }

        return result;

    }

}
package az.translator.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {

    private static final Properties properties =
            new Properties();

    static {

        try (InputStream input =
                     Config.class.getClassLoader()
                             .getResourceAsStream("config.properties")) {

            if (input == null) {
                throw new RuntimeException(
                        "config.properties не найден");
            }

            properties.load(input);

        } catch (IOException e) {

            throw new RuntimeException(e);

        }

    }

    public static String getApiKey() {

        return properties.getProperty("google.api.key");

    }

    public static String getEndpoint() {

        return properties.getProperty("google.endpoint");

    }

    public static String getSourceLanguage() {

        return properties.getProperty("source.language");

    }

    public static String getTargetLanguage() {

        return properties.getProperty("target.language");

    }

    public static int getBatchSize() {

        return Integer.parseInt(
                properties.getProperty("google.batch.size")
        );

    }

}
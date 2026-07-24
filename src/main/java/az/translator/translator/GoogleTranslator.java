package az.translator.translator;

import az.translator.config.Config;
import az.translator.database.TranslationRepository;
import az.translator.model.TranslationRecord;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class GoogleTranslator {

    private final HttpClient client =
            HttpClient.newHttpClient();

    private final ObjectMapper mapper =
            new ObjectMapper();

    private final TranslationRepository repository =
            new TranslationRepository();

    public void translateAll() throws Exception {

        List<TranslationRecord> records =
                repository.getNotTranslated();

        int total = records.size();

        int current = 0;

        for (TranslationRecord record : records) {

            current++;

            try {

                String target =
                        translate(record.getSource());

                repository.updateTranslation(
                        record.getSource(),
                        target
                );

                System.out.printf(
                        "[%d/%d] %s -> %s%n",
                        current,
                        total,
                        record.getSource(),
                        target
                );

            } catch (Exception e) {

                repository.markError(
                        record.getSource(),
                        e.getMessage()
                );

                System.out.println(
                        "Ошибка: "
                                + record.getSource()
                );

            }

            Thread.sleep(100);

        }

    }

    public String translate(String text)
            throws Exception {

        String url =
                Config.getEndpoint()
                        + "?key=" + Config.getApiKey()
                        + "&q="
                        + URLEncoder.encode(
                        text,
                        StandardCharsets.UTF_8
                )
                        + "&source="
                        + Config.getSourceLanguage()
                        + "&target="
                        + Config.getTargetLanguage()
                        + "&format=text";

        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .GET()
                        .build();

        HttpResponse<String> response =
                client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

        if (response.statusCode() != 200) {

            throw new RuntimeException(
                    response.body()
            );

        }

        JsonNode root =
                mapper.readTree(
                        response.body()
                );

        return root
                .path("data")
                .path("translations")
                .get(0)
                .path("translatedText")
                .asText();

    }

}
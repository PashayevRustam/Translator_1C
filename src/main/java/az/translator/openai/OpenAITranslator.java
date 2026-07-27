package az.translator.openai;

import az.translator.config.Config;
import az.translator.model.TranslationRecord;
import az.translator.database.TranslationRepository;
import az.translator.openai.request.ChatRequest;
import az.translator.openai.request.Message;
import az.translator.openai.request.ResponseFormat;
import az.translator.openai.response.ChatResponse;
import az.translator.util.RetryExecutor;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OpenAITranslator {

    private final TranslationRepository repository;

    private final HttpClient client;

    private final ObjectMapper mapper;

    private final String apiKey;

    public OpenAITranslator(String apiKey) {

        this.apiKey = apiKey;

        repository = new TranslationRepository();

        mapper = new ObjectMapper();

        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(60))
                .build();
    }

    public void translateAll() throws Exception {

        while (true) {

            List<TranslationRecord> batch =
                    repository.getNotTranslated(Config.BATCH_SIZE);

            if (batch.isEmpty()) {

                System.out.println();
                System.out.println("Все строки переведены.");
                return;
            }

            System.out.println();
            System.out.println("-------------------------------------");
            System.out.println("Осталось: " + repository.countNotTranslated());
            System.out.println("Размер пакета: " + batch.size());

            translateBatch(batch);

            Thread.sleep(1500);
        }
    }

    private void translateBatch(List<TranslationRecord> batch) throws Exception {

        Map<Integer, String> sourceMap = new LinkedHashMap<>();

        int id = 1;

        for (TranslationRecord record : batch) {
            sourceMap.put(id++, record.getSource());
        }

        printBatch(sourceMap);

        ChatRequest chatRequest = buildRequest(sourceMap);

        HttpRequest request = buildHttpRequest(chatRequest);

        Map<Integer, String> translated =
                RetryExecutor.execute(() -> {

                    String response = execute(request);

                    return parseResponse(response);

                }, 10);

        System.out.println();
        System.out.println("Получено переводов: " + translated.size());

        validateTranslations(sourceMap, translated);

        int translatedCount = 0;

        for (Map.Entry<Integer, String> entry : translated.entrySet()) {

            Integer key = entry.getKey();

            String source = sourceMap.get(key);

            if (source == null) {
                System.out.printf("⚠ Не найден исходный текст для ID %d%n", key);
                continue;
            }

            String target = entry.getValue();

            if (target == null || target.isBlank()) {
                System.out.printf("⚠ Пустой перевод для ID %d%n", key);
                continue;
            }

            target = target.trim();

            TranslationRecord record =
                    batch.get(key - 1);

            repository.updateTranslation(
                    record.getId(),
                    target
            );

            translatedCount++;

            System.out.printf(
                    "✓ [%03d] %s -> %s%n",
                    key,
                    source,
                    target
            );
        }

        System.out.println();
        System.out.printf(
                "Успешно сохранено переводов: %d из %d%n",
                translatedCount,
                sourceMap.size()
        );
    }

    private HttpRequest buildHttpRequest(ChatRequest request)
            throws Exception {

        String json = mapper.writeValueAsString(request);

        return HttpRequest.newBuilder()
                .uri(URI.create(Config.API_URL))
                .timeout(Duration.ofMinutes(2))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(
                        json,
                        StandardCharsets.UTF_8))
                .build();

    }

    private String buildPrompt(Map<Integer, String> sourceMap) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("""
                Ты профессиональный переводчик метаданных платформы 1С.

                Переведи значения JSON с русского языка на азербайджанский.

                Правила:

                1. Не изменяй ключи.
                2. Переводи ТОЛЬКО значения.
                3. Верни ТОЛЬКО JSON.
                4. Не используй markdown.
                5. Не добавляй пояснений.
                6. Не пропускай ни одного ключа.
                7. Если перевод совпадает с оригиналом — всё равно верни его.
                8. Сохрани специальные символы, кавычки и форматирование.

                Пример ответа:

                {
                  "1":"Banklar",
                  "2":"Kontragentlər"
                }

                Переведи:

                {
                """);

        int current = 0;

        for (Map.Entry<Integer, String> entry : sourceMap.entrySet()) {

            current++;

            prompt.append("  \"")
                    .append(entry.getKey())
                    .append("\":\"")
                    .append(escape(entry.getValue()))
                    .append("\"");

            if (current < sourceMap.size()) {
                prompt.append(",");
            }

            prompt.append("\n");
        }

        prompt.append("}");

        return prompt.toString();
    }

    private String escape(String text) {

        if (text == null) {
            return "";
        }

        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }

    private String sanitizeJson(String json) {

        StringBuilder result = new StringBuilder();

        boolean inString = false;

        for (int i = 0; i < json.length(); i++) {

            char c = json.charAt(i);

            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) {
                inString = !inString;
            }

            if (inString) {

                switch (c) {
                    case '\t' -> result.append("\\t");
                    case '\r' -> result.append("\\r");
                    case '\n' -> result.append("\\n");
                    default -> result.append(c);
                }

            } else {
                result.append(c);
            }
        }

        return result.toString();
    }

    private Map<Integer, String> parseResponse(String response)
            throws Exception {

//        System.out.println("========== RAW response ==========");
//        System.out.println(response);
//        System.out.println("=================================");

        ChatResponse chatResponse =
                mapper.readValue(response, ChatResponse.class);

        if (chatResponse.getChoices() == null
                || chatResponse.getChoices().isEmpty()) {

            throw new RuntimeException("Пустой ответ от Gemini.");
        }

        String content = chatResponse.getChoices()
                .get(0)
                .getMessage()
                .getContent();

        if (content == null || content.isBlank()) {
            throw new RuntimeException("Gemini вернул пустой текст.");
        }

        return parseTranslations(content);
    }

    private Map<Integer, String> parseTranslations(String json)
            throws Exception {

//        System.out.println("========== RAW json ==========");
//        System.out.println(json);
//        System.out.println("=================================");

        json = json.trim();

        json = sanitizeJson(json);

        if (json.startsWith("```json")) {
            json = json.substring(7);
        }

        if (json.startsWith("```")) {
            json = json.substring(3);
        }

        if (json.endsWith("```")) {
            json = json.substring(0, json.length() - 3);
        }

        json = json.trim();

        Map<String, String> raw =
                mapper.readValue(
                        json,
                        new TypeReference<Map<String, String>>() {
                        });

        Map<Integer, String> result = new LinkedHashMap<>();

        for (Map.Entry<String, String> entry : raw.entrySet()) {

            Integer id = Integer.parseInt(entry.getKey());

            result.put(id, entry.getValue());

        }

        return result;
    }

    private void validateTranslations(
            Map<Integer, String> sourceMap,
            Map<Integer, String> translated) {

        List<Integer> missing = new ArrayList<>();

        for (Integer id : sourceMap.keySet()) {

            if (!translated.containsKey(id)) {
                missing.add(id);
            }

        }

        if (!missing.isEmpty()) {

            StringBuilder sb = new StringBuilder();

            sb.append("Gemini не перевел следующие строки:\n\n");

            for (Integer id : missing) {

                sb.append(id)
                        .append(" -> ")
                        .append(sourceMap.get(id))
                        .append("\n");

            }

            throw new RuntimeException(sb.toString());

        }

    }

    private void printBatch(Map<Integer, String> sourceMap) {

        System.out.println();
        System.out.println("========== ПАКЕТ ==========");

        for (Map.Entry<Integer, String> entry : sourceMap.entrySet()) {

            System.out.printf(
                    "[%d] %s%n",
                    entry.getKey(),
                    entry.getValue()
            );

        }

        System.out.println("===========================");
        System.out.println();

    }

    private String execute(HttpRequest request)
            throws Exception {

        HttpResponse<String> response =
                client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
                );

        System.out.println("HTTP " + response.statusCode());

        if (response.statusCode() == 429) {

            throw new RuntimeException(
                    "Превышен лимит запросов.\n\n"
                            + response.body());

        }

        if (response.statusCode() >= 500) {

            throw new RuntimeException(
                    "Ошибка Gemini.\n\n"
                            + response.body());

        }

        if (response.statusCode() != 200) {

            throw new RuntimeException(
                    "HTTP " + response.statusCode()
                            + "\n\n"
                            + response.body());

        }

        return response.body();

    }

    private ChatRequest buildRequest(Map<Integer, String> batch) {

        PromptBuilder builder = new PromptBuilder();

        ChatRequest request = new ChatRequest();

        request.setModel(Config.MODEL);

        request.setMessages(List.of(

                new Message(
                        "system",
                        builder.buildSystemPrompt()
                ),

                new Message(
                        "user",
                        builder.buildUserPrompt(batch)
                )

        ));

        request.setResponseFormat(new ResponseFormat("json_object"));

        request.setTemperature(0);

        return request;
    }
}



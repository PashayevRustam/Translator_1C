package az.translator.openai;

import java.util.Map;

public class PromptBuilder {

    public String buildSystemPrompt() {

        return """
                Ты профессиональный переводчик метаданных платформы 1С.

                Переводи русский текст на азербайджанский язык.

                Правила:

                - не изменяй идентификаторы;
                - переводи только значения;
                - сохраняй специальные символы;
                - сохраняй переносы строк;
                - не добавляй комментариев;
                - не сокращай текст;
                - не добавляй символов лишних;
                - переведи строку в том порядке в каком получила;
                - верни только JSON.
                Не вставляй реальные символы табуляции и перевода строки внутрь строк JSON.
                Используй только escape-последовательности \\\\n, \\\\t и \\\\r.
                Ответ должен быть корректным JSON, который может быть разобран стандартным JSON-парсером.
                """;
    }

    public String buildUserPrompt(Map<Integer, String> batch) {

        StringBuilder sb = new StringBuilder();

        sb.append("{\n");

        int current = 0;

        for (Map.Entry<Integer, String> e : batch.entrySet()) {

            current++;

            sb.append("  \"")
                    .append(e.getKey())
                    .append("\":")
                    .append("\"")
                    .append(escape(e.getValue()))
                    .append("\"");

            if (current < batch.size()) {
                sb.append(",");
            }

            sb.append("\n");
        }

        sb.append("}");

        return sb.toString();
    }

    private String escape(String text) {

        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }

}
package az.translator.module.parser;

import az.translator.module.model.NStrExpression;
import az.translator.module.model.NStrLanguage;

public class NStrSerializer {

    public String serialize(NStrExpression expression) {

        StringBuilder builder = new StringBuilder();

        boolean first = true;

        for (NStrLanguage language : expression.getLanguages()) {

            if (!first) {
                builder.append("; ");
            }

            builder.append(language.getCode())
                    .append(" = '")
                    .append(escape(language.getValue()))
                    .append("'");

            first = false;
        }

        return builder.toString();
    }

    private String escape(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("\"", "\"\"") // экранирование двойных кавычек для строк 1С
                .replace("'", "''");   // экранирование одинарных кавычек внутри НСтр

    }

}
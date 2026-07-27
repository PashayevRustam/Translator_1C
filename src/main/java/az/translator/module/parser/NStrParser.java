package az.translator.module.parser;

import az.translator.module.model.NStrExpression;

public class NStrParser {

    public NStrExpression parse(String source) {

        NStrExpression expression = new NStrExpression();
        expression.setOriginal(source);

        int index = 0;
        int length = source.length();

        while (index < length) {

            index = skipSpaces(source, index);

            if (index >= length) {
                break;
            }

            // -------------------------
            // Код языка
            // -------------------------

            StringBuilder language = new StringBuilder();

            while (index < length) {

                char c = source.charAt(index);

                if (c == '=') {
                    break;
                }

                language.append(c);
                index++;
            }

            if (index >= length) {
                break;
            }

            index++; // '='

            String lang = language.toString().trim();

            index = skipSpaces(source, index);

            if (index >= length || source.charAt(index) != '\'') {
                break;
            }

            index++; // открывающая '

            // -------------------------
            // Значение
            // -------------------------

            StringBuilder value = new StringBuilder();

            while (index < length) {

                char c = source.charAt(index);

                if (c == '\'') {

                    // Экранированная кавычка ''
                    if (index + 1 < length &&
                            source.charAt(index + 1) == '\'') {

                        value.append('\'');

                        index += 2;

                        continue;
                    }

                    index++;

                    break;
                }

                value.append(c);

                index++;
            }

            expression.addLanguage(
                    lang,
                    value.toString()
            );

            index = skipSpaces(source, index);

            if (index < length &&
                    source.charAt(index) == ';') {

                index++;
            }

        }

        return expression;
    }

    private int skipSpaces(String source, int index) {

        while (index < source.length() &&
                Character.isWhitespace(source.charAt(index))) {

            index++;
        }

        return index;
    }

}
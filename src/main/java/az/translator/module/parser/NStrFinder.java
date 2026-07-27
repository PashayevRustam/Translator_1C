package az.translator.module.parser;

import az.translator.module.model.ModuleString;
import az.translator.module.model.NStrExpression;

import java.util.ArrayList;
import java.util.List;

public class NStrFinder {

    private static final String FUNCTION_NAME = "НСтр";

    private final NStrParser parser = new NStrParser();

    public List<ModuleString> find(String source) {

        List<ModuleString> result = new ArrayList<>();

        int index = 0;

        while (index < source.length()) {

            int start = findFunction(source, index);

            if (start < 0) {
                break;
            }

            int openBracket = skipSpaces(
                    source,
                    start + FUNCTION_NAME.length()
            );

            if (openBracket >= source.length()
                    || source.charAt(openBracket) != '(') {

                index = start + FUNCTION_NAME.length();

                continue;
            }

            int closeBracket = findClosingBracket(
                    source,
                    openBracket
            );

            if (closeBracket < 0) {
                break;
            }

            String call =
                    source.substring(
                            openBracket + 1,
                            closeBracket
                    );

            String firstArgument =
                    extractFirstArgument(call);

            if (firstArgument != null) {

                NStrExpression expression =
                        parser.parse(firstArgument);

                result.add(
                        new ModuleString(
                                start,
                                closeBracket + 1,
                                source.substring(
                                        start,
                                        closeBracket + 1
                                ),
                                expression
                        )
                );
            }

            index = closeBracket + 1;
        }

        return result;
    }

    /**
     * Поиск очередного вызова НСтр.
     */
    private int findFunction(String source, int fromIndex) {

        while (true) {

            int pos =
                    source.indexOf(
                            FUNCTION_NAME,
                            fromIndex
                    );

            if (pos < 0) {
                return -1;
            }

            if (pos > 0) {

                char previous =
                        source.charAt(pos - 1);

                if (Character.isLetterOrDigit(previous)
                        || previous == '_') {

                    fromIndex =
                            pos + FUNCTION_NAME.length();

                    continue;
                }
            }

            return pos;
        }
    }

    /**
     * Находит закрывающую скобку вызова,
     * учитывая вложенные скобки и строки.
     */
    private int findClosingBracket(
            String source,
            int openBracket) {

        int level = 1;

        boolean inString = false;

        for (int i = openBracket + 1;
             i < source.length();
             i++) {

            char c = source.charAt(i);

            if (inString) {

                if (c == '"') {

                    if (i + 1 < source.length()
                            && source.charAt(i + 1) == '"') {

                        i++;

                        continue;
                    }

                    inString = false;
                }

                continue;
            }

            if (c == '"') {

                inString = true;

                continue;
            }

            if (c == '(') {

                level++;

            } else if (c == ')') {

                level--;

                if (level == 0) {
                    return i;
                }
            }
        }

        return -1;
    }

    /**
     * Возвращает первый параметр НСтр(...),
     * уже склеенный в одну строку.
     */
    private String extractFirstArgument(String source) {

        int index = skipSpaces(source, 0);

        StringBuilder result = new StringBuilder();

        while (index < source.length()) {

            index = skipSpaces(source, index);

            if (index >= source.length()) {
                break;
            }

            if (source.charAt(index) != '"') {
                break;
            }

            StringPart part = readString(source, index);

            result.append(part.value);

            index = skipSpaces(source, part.nextIndex);

            if (index >= source.length()) {
                break;
            }

            char c = source.charAt(index);

            if (c == '+') {

                index++;

                continue;
            }

            if (c == ',') {
                break;
            }

            break;
        }

        return result.toString();
    }

    /**
     * Читает строковый литерал 1С.
     *
     * Поддерживает двойные кавычки "".
     */
    private StringPart readString(
            String source,
            int start) {

        StringBuilder value =
                new StringBuilder();

        int index = start + 1;

        while (index < source.length()) {

            char c = source.charAt(index);

            if (c == '"') {

                if (index + 1 < source.length()
                        && source.charAt(index + 1) == '"') {

                    value.append('"');

                    index += 2;

                    continue;
                }

                index++;

                break;
            }

            value.append(c);

            index++;
        }

        return new StringPart(
                value.toString(),
                index
        );
    }

    /**
     * Результат чтения строки.
     */
    private static class StringPart {

        private final String value;

        private final int nextIndex;

        private StringPart(
                String value,
                int nextIndex) {

            this.value = value;
            this.nextIndex = nextIndex;
        }
    }

    /**
     * Пропустить пробелы, табуляцию,
     * переносы строк.
     */
    private int skipSpaces(
            String source,
            int index) {

        while (index < source.length()) {

            if (!Character.isWhitespace(source.charAt(index))) {
                break;
            }

            index++;
        }

        return index;
    }
}
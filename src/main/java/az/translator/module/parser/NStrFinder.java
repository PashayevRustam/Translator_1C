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

            int start = source.indexOf(FUNCTION_NAME, index);

            if (start < 0) {
                break;
            }

            // Проверяем, что это именно вызов функции,
            // а не часть идентификатора.
            if (start > 0) {

                char previous = source.charAt(start - 1);

                if (Character.isLetterOrDigit(previous)
                        || previous == '_') {

                    index = start + FUNCTION_NAME.length();

                    continue;
                }
            }

            int position = start + FUNCTION_NAME.length();

            position = skipSpaces(source, position);

            if (position >= source.length()
                    || source.charAt(position) != '(') {

                index = start + FUNCTION_NAME.length();

                continue;
            }

            int expressionStart = position + 1;

            int level = 1;

            boolean inString = false;

            position++;

            while (position < source.length()) {

                char c = source.charAt(position);

                if (inString) {

                    if (c == '"') {

                        if (position + 1 < source.length()
                                && source.charAt(position + 1) == '"') {

                            position += 2;

                            continue;
                        }

                        inString = false;

                        position++;

                        continue;
                    }

                    position++;

                    continue;
                }

                if (c == '"') {

                    inString = true;

                    position++;

                    continue;
                }

                if (c == '(') {

                    level++;

                } else if (c == ')') {

                    level--;

                    if (level == 0) {

                        String expression =
                                source.substring(expressionStart, position);

                        NStrExpression parsed =
                                parser.parse(expression);

                        result.add(
                                new ModuleString(
                                        start,
                                        position + 1,
                                        source.substring(start, position + 1),
                                        parsed
                                )
                        );

                        break;
                    }
                }

                position++;
            }

            index = position + 1;
        }

        return result;
    }

    private int skipSpaces(String source, int index) {

        while (index < source.length()
                && Character.isWhitespace(source.charAt(index))) {

            index++;
        }

        return index;
    }

}
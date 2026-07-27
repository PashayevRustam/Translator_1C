package az.translator.module;

import az.translator.module.model.NStrExpression;

public class NStrOccurrence {

    /**
     * Начало выражения НСтр(...)
     */
    private final int start;

    /**
     * Конец выражения (после закрывающей скобки)
     */
    private final int end;

    /**
     * Исходный текст внутри НСтр(...)
     *
     * Например:
     * "ru = 'Ошибка'; en = 'Error'"
     */
    private final String sourceText;

    /**
     * Распарсированное представление.
     */
    private final NStrExpression expression;

    public NStrOccurrence(int start,
                          int end,
                          String sourceText,
                          NStrExpression expression) {

        this.start = start;
        this.end = end;
        this.sourceText = sourceText;
        this.expression = expression;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public String getSourceText() {
        return sourceText;
    }

    public NStrExpression getExpression() {
        return expression;
    }

    /**
     * Русский текст.
     */
    public String getRussianText() {
        return expression.get("ru");
    }

    /**
     * Азербайджанский перевод.
     */
    public String getAzerbaijaniText() {
        return expression.get("az");
    }

    public void setAzerbaijaniText(String text) {
        expression.put("az", text);
    }

}
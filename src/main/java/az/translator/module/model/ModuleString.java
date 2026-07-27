package az.translator.module.model;

public class ModuleString {

    /**
     * Начало конструкции НСтр(...)
     * в исходном тексте файла.
     */
    private final int start;

    /**
     * Конец конструкции НСтр(...)
     * (после закрывающей скобки).
     */
    private final int end;

    /**
     * Полный текст НСтр(...)
     */
    private final String source;

    /**
     * Разобранное представление.
     */
    private final NStrExpression expression;

    public ModuleString(int start,
                        int end,
                        String source,
                        NStrExpression expression) {

        this.start = start;
        this.end = end;
        this.source = source;
        this.expression = expression;

    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public String getSource() {
        return source;
    }

    public NStrExpression getExpression() {
        return expression;
    }

    public String getRussianText() {
        return expression.get("ru");
    }

    public String getTranslation() {
        return expression.get("az");
    }

    public void setTranslation(String translation) {
        expression.put("az", translation);
    }

}
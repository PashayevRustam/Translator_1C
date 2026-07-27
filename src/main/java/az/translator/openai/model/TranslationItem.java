package az.translator.openai.model;

public class TranslationItem {

    private final int id;

    private final String source;

    public TranslationItem(int id, String source) {
        this.id = id;
        this.source = source;
    }

    public int getId() {
        return id;
    }

    public String getSource() {
        return source;
    }

}
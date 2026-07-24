package az.translator.model;

public class TranslationOccurrence {

    private final String file;

    private final String node;

    private final String language;

    public TranslationOccurrence(String file,
                                 String node,
                                 String language) {

        this.file = file;
        this.node = node;
        this.language = language;

    }

    public String getFile() {
        return file;
    }

    public String getNode() {
        return node;
    }

    public String getLanguage() {
        return language;
    }

    @Override
    public String toString() {

        return file + " -> " + node;

    }

}
package az.translator.openai.response;

import java.util.List;

public class TranslationResponse {

    private List<TranslationResult> translations;

    public TranslationResponse() {
    }

    public List<TranslationResult> getTranslations() {
        return translations;
    }

    public void setTranslations(List<TranslationResult> translations) {
        this.translations = translations;
    }
}
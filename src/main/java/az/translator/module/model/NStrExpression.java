package az.translator.module.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NStrExpression {

    /**
     * Исходный текст внутри НСтр(...)
     */
    private String original;

    /**
     * Все языки в порядке следования.
     */
    private final List<NStrLanguage> languages = new ArrayList<>();

    public String getOriginal() {
        return original;
    }

    public void setOriginal(String original) {
        this.original = original;
    }

    public List<NStrLanguage> getLanguages() {
        return Collections.unmodifiableList(languages);
    }

    public void addLanguage(String code, String value) {
        languages.add(new NStrLanguage(code, value));
    }

    public boolean contains(String code) {
        return findLanguage(code) != null;
    }

    public String get(String code) {

        NStrLanguage language = findLanguage(code);

        return language == null
                ? null
                : language.getValue();

    }

    /**
     * Добавить новый язык
     * либо заменить существующий.
     */
    public void put(String code, String value) {

        NStrLanguage language = findLanguage(code);

        if (language == null) {

            languages.add(
                    new NStrLanguage(code, value)
            );

        } else {

            language.setValue(value);

        }

    }

    private NStrLanguage findLanguage(String code) {

        for (NStrLanguage language : languages) {

            if (language.getCode().equalsIgnoreCase(code)) {
                return language;
            }

        }

        return null;
    }

}
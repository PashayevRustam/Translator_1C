package az.translator.extractor;

import az.translator.model.TranslationOccurrence;
import az.translator.model.TranslationRecord;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class MetadataExtractor {

    private static final Map<String, TranslationRecord> records =
            new LinkedHashMap<>();

    public static void add(String file,
                           String node,
                           String language,
                           String value) {

        if (!"ru".equals(language))
            return;

        if (value == null)
            return;

        value = value.trim();

        if (value.isEmpty())
            return;

        TranslationRecord record =
                records.computeIfAbsent(
                        value,
                        TranslationRecord::new
                );

        record.addOccurrence(

                new TranslationOccurrence(

                        file,

                        node,

                        language

                )

        );

    }

    public static Collection<TranslationRecord> getRecords() {

        return records.values();

    }

    public static int size() {

        return records.size();

    }

    public static void clear() {

        records.clear();

    }
}
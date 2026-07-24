package az.translator.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class TranslationExtractor {

    private static final Map<String, TranslationItem> dictionary = new LinkedHashMap<>();

    public static void add(String file,
                           String node,
                           String language,
                           String value) {

        if (!"ru".equals(language))
            return;

        TranslationItem item = dictionary.get(value);

        if (item == null) {

            item = new TranslationItem(value);
            dictionary.put(value, item);

        }

        item.count++;
        item.files.add(file);

    }

    public static void print() {

        System.out.println();
        System.out.println("============== УНИКАЛЬНЫЕ СТРОКИ ==============");

        dictionary.values()
                .stream()
                .sorted((a, b) -> Integer.compare(b.count, a.count))
                .forEach(System.out::println);

    }

    static class TranslationItem {

        String source;

        String target = "";

        int count = 0;

        java.util.Set<String> files = new java.util.TreeSet<>();

        TranslationItem(String source) {
            this.source = source;
        }

        @Override
        public String toString() {

            return String.format("%5d | %-40s | %s",
                    count,
                    source,
                    target);

        }

    }

}
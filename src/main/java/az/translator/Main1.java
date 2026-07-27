package az.translator;

import az.translator.config.Config;
import az.translator.database.Database;
import az.translator.database.TranslationRepository;
import az.translator.extractor.MetadataExtractor;
import az.translator.module.ModuleImporter;
import az.translator.module.ModuleProcessor;
import az.translator.openai.OpenAITranslator;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.stream.Collectors;

public class Main1 {

    public static void main(String[] args) throws Exception {

        Path project = Paths.get(
                "\\\\fc1-fs01.fchain.local\\1C-Department\\Рустам\\1C_EDT\\RMK\\1С\\src"
        );

        System.out.println("=== Извлечение строк из модулей ===");

        MetadataExtractor.clear();

        ModuleProcessor processor = new ModuleProcessor();
        processor.process(project);

        System.out.println("Уникальных строк: " + MetadataExtractor.size());

        System.out.println("=== База данных ===");

        Database.initialize();

        TranslationRepository repository = new TranslationRepository();

        repository.saveAll(
                MetadataExtractor.getRecords()
        );

        System.out.println("=== Перевод ===");

        OpenAITranslator translator =
                new OpenAITranslator(Config.API_KEY);

        translator.translateAll();

        System.out.println("=== Импорт переводов ===");

        Map<String, String> translations =
                repository.getTranslatedRecords()
                        .stream()
                        .collect(
                                Collectors.toMap(
                                        r -> r.getSource(),
                                        r -> r.getTarget()
                                )
                        );

        ModuleImporter importer = new ModuleImporter();

        importer.importTranslations(
                project,
                translations
        );

        System.out.println("=== Готово ===");

    }

}
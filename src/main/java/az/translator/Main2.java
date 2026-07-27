package az.translator;

import az.translator.config.Config;
import az.translator.database.Database;
import az.translator.database.TranslationRepository;
import az.translator.extractor.MetadataExtractor;
import az.translator.module.ModuleImporter;
import az.translator.module.ModuleProcessor;
import az.translator.mxl.parser.MxlParser;
import az.translator.openai.OpenAITranslator;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.stream.Collectors;

public class Main2 {

    public static void main(String[] args) throws Exception {

        Path mxl = Paths.get(
                "\\\\fc1-fs01.fchain.local\\1C-Department\\Рустам\\1C_MXL\\Интерфейсные тексты.mxl"
        );

        System.out.println("=== Разбор MXL ===");

        MxlParser parser = new MxlParser();
        parser.parse(mxl);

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

        // Здесь позже добавим:
        // MxlImporter.importTranslations(mxl, translations);

        System.out.println("=== Готово ===");

    }

}
package az.translator;

import az.translator.config.Config;
import az.translator.database.Database;
import az.translator.database.TranslationRepository;
import az.translator.extractor.MetadataExtractor;
import az.translator.importer.MetadataImporter;
import az.translator.model.MetadataFile;
import az.translator.model.TranslationRecord;
import az.translator.parser.XmlProcessor;
import az.translator.scanner.ProjectScanner;
import az.translator.translator.GoogleTranslator;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {

        Path project = Paths.get(
                "\\\\fc1-fs01.fchain.local\\1C-Department\\Рустам\\1C_EDT\\RMK\\1С\\src"
        );

        System.out.println("=== Поиск файлов ===");

        ProjectScanner scanner = new ProjectScanner();

        List<MetadataFile> files = scanner.scan(project);

        System.out.println("Найдено файлов: " + files.size());

        System.out.println("=== Извлечение строк ===");

        for (MetadataFile file : files) {
            XmlProcessor.process(file.path());
        }

        System.out.println("Уникальных строк: " + MetadataExtractor.size());

        System.out.println("=== База данных ===");

        Database.initialize();

        TranslationRepository repository = new TranslationRepository();

        repository.saveAll(MetadataExtractor.getRecords());

        System.out.println("=== Перевод ===");

//        GoogleTranslator translator = new GoogleTranslator();
//
//        translator.translateAll();
//
//        MetadataExtractor.clear();

        System.out.println("=== Импорт переводов ===");

        MetadataImporter importer = new MetadataImporter();

        importer.importProject(project);

        System.out.println("=== Готово ===");

    }

}
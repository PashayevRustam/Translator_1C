package az.translator.service;

import az.translator.database.Database;
import az.translator.database.TranslationRepository;
import az.translator.extractor.MetadataExtractor;
import az.translator.model.MetadataFile;
import az.translator.parser.XmlProcessor;
import az.translator.scanner.ProjectScanner;

import java.nio.file.Path;
import java.util.List;

public class TranslationService {

    public void execute(Path project) throws Exception {

        ProjectScanner scanner = new ProjectScanner();

        List<MetadataFile> files = scanner.scan(project);

        System.out.println("Найдено файлов: " + files.size());

        for (MetadataFile file : files) {
            XmlProcessor.process(file.path());
        }

        System.out.println();
        System.out.println("Уникальных строк: " + MetadataExtractor.size());

        Database.initialize();

        TranslationRepository repository = new TranslationRepository();

        repository.saveAll(
                MetadataExtractor.getRecords()
        );

        System.out.println();
        System.out.println("SQLite обновлена.");
    }

}
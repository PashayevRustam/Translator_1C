package az.translator.importer;

import az.translator.database.TranslationRepository;
import az.translator.model.MetadataFile;
import az.translator.model.TranslationRecord;
import az.translator.parser.XmlProcessor;
import az.translator.scanner.ProjectScanner;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MetadataImporter {

    public void importProject(Path project) throws Exception {

        TranslationRepository repository = new TranslationRepository();

        List<TranslationRecord> records =
                repository.getTranslatedRecords();

        System.out.println("Переводов в БД: " + records.size());

        Map<String, String> translations = new HashMap<>();

        for (TranslationRecord record : records) {

            translations.put(
                    record.getSource(),
                    record.getTarget()
            );

        }

        ProjectScanner scanner = new ProjectScanner();

        List<MetadataFile> files = scanner.scan(project);

        System.out.println("Файлов для обработки: " + files.size());
        System.out.println();

        int success = 0;
        int errors = 0;

        for (MetadataFile file : files) {

            try {

                XmlProcessor.importTranslations(
                        file.path(),
                        translations
                );

                success++;

            } catch (Exception ex) {

                errors++;

                System.out.println(file.path());

                ex.printStackTrace();

            }

        }

        System.out.println();
        System.out.println("Готово.");
        System.out.println("Успешно: " + success);
        System.out.println("Ошибок : " + errors);

    }

}
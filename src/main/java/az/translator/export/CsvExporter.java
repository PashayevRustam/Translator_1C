package az.translator.export;

import az.translator.model.TranslationRecord;
import com.opencsv.CSVWriter;

import java.io.FileWriter;
import java.util.Collection;

public class CsvExporter {

    public static void export(Collection<TranslationRecord> records) throws Exception {

        try (CSVWriter writer = new CSVWriter(new FileWriter("translations.csv"))) {

            writer.writeNext(new String[]{
                    "Source",
                    "Target"
            });

            for (TranslationRecord record : records) {

                writer.writeNext(new String[]{
                        record.getSource(),
                        ""
                });

            }

        }

    }

}
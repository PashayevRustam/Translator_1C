package az.translator.mxl;

import az.translator.extractor.MetadataExtractor;
import az.translator.mxl.model.MxlString;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class MxlProcessor {

    public void process(Path path) throws IOException {

        System.out.println("MXL: " + path);

        try (BufferedReader reader =
                     Files.newBufferedReader(
                             path,
                             StandardCharsets.UTF_8)) {

            parse(reader);

        }
    }

    private void parse(BufferedReader reader)
            throws IOException {

        // сюда позже добавим чтение MOXCEL
    }

}
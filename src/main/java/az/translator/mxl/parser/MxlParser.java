package az.translator.mxl.parser;

import az.translator.extractor.MetadataExtractor;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class MxlParser {

    public void parse(Path file) throws Exception {

        try (BufferedReader reader =
                     Files.newBufferedReader(file, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (!line.startsWith("{16,")) {
                    continue;
                }

                readCell(reader, line);
            }
        }
    }

    private void readCell(BufferedReader reader,
                          String firstLine) throws Exception {

        boolean empty = firstLine.startsWith("{16,1");

        StringBuilder value = new StringBuilder();

        String line;

        while ((line = reader.readLine()) != null) {

            line = line.trim();

            if (line.startsWith("{\"#\",\"")) {

                value.append(extract(line));

            }

            if (line.startsWith("},")) {

                if (!empty) {

                    String text = value.toString().trim();

                    if (!text.isEmpty()) {

                        System.out.println(text);

                        try {

                            MetadataExtractor.add(
                                    "MXL",
                                    "InterfaceText",
                                    "ru",
                                    text
                            );

                        } catch (Exception ignored) {
                        }

                    }

                }

                return;
            }

        }

    }

    private String extract(String line) {

        int start = line.indexOf("{\"#\",\"");

        if (start < 0)
            return "";

        start += 6;

        int end = line.lastIndexOf("\"}");

        if (end < start)
            return "";

        return line.substring(start, end);

    }

}
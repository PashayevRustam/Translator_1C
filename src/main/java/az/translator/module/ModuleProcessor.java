package az.translator.module;

import az.translator.extractor.MetadataExtractor;
import az.translator.module.model.ModuleString;
import az.translator.module.parser.NStrFinder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public class ModuleProcessor {

    private final NStrFinder finder = new NStrFinder();

    public void process(Path root) throws IOException {

        try (Stream<Path> stream = Files.walk(root)) {

            stream
                    .filter(Files::isRegularFile)
                    .filter(this::isModuleFile)
                    .forEach(this::processFile);

        }

    }

    private void processFile(Path path) {

        try {

            String text = Files.readString(
                    path,
                    StandardCharsets.UTF_8
            );

            List<ModuleString> strings =
                    finder.find(text);

            for (ModuleString moduleString : strings) {

                String source =
                        moduleString.getRussianText();

                if (source == null || source.isBlank()) {
                    continue;
                }

                MetadataExtractor.add(
                        path.toString(),
                        "НСтр",
                        "ru",
                        source
                );

            }

        } catch (Exception ex) {

            throw new RuntimeException(
                    "Error processing module: " + path,
                    ex
            );

        }

    }

    private boolean isModuleFile(Path path) {

        String name =
                path.getFileName()
                        .toString()
                        .toLowerCase();

        return name.endsWith(".bsl");

    }

}
package az.translator.module;

import az.translator.module.model.ModuleString;
import az.translator.module.parser.NStrFinder;
import az.translator.module.parser.NStrSerializer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class ModuleImporter {

    private final NStrFinder finder = new NStrFinder();

    private final NStrSerializer serializer =
            new NStrSerializer();

    public void importTranslations(
            Path root,
            Map<String, String> translations)
            throws IOException {

        try (Stream<Path> stream = Files.walk(root)) {

            stream
                    .filter(Files::isRegularFile)
                    .filter(this::isModuleFile)
                    .forEach(path -> importFile(
                            path,
                            translations
                    ));

        }

    }

    private void importFile(
            Path path,
            Map<String, String> translations) {

        try {

            String text =
                    Files.readString(
                            path,
                            StandardCharsets.UTF_8
                    );

            List<ModuleString> strings =
                    finder.find(text);

            if (strings.isEmpty()) {
                return;
            }

            StringBuilder builder =
                    new StringBuilder(text);

            for (int i = strings.size() - 1; i >= 0; i--) {

                ModuleString module =
                        strings.get(i);

                String source =
                        module.getRussianText();

                if (source == null) {
                    continue;
                }

                String translated =
                        translations.get(source);

                if (translated == null ||
                        translated.isBlank()) {
                    continue;
                }

                module.setTranslation(
                        translated.trim()
                );

                String replacement =
                        "НСтр(\""
                                + serializer.serialize(
                                module.getExpression()
                        )
                                + "\")";

                builder.replace(
                        module.getStart(),
                        module.getEnd(),
                        replacement
                );

            }

            Files.writeString(
                    path,
                    builder.toString(),
                    StandardCharsets.UTF_8
            );

        } catch (Exception ex) {

            throw new RuntimeException(
                    "Error importing translations into "
                            + path,
                    ex
            );

        }

    }

    private boolean isModuleFile(Path path) {

        String file =
                path.getFileName()
                        .toString()
                        .toLowerCase();

        return file.endsWith(".bsl");

    }

}
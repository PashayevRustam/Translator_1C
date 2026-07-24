package az.translator;

import az.translator.parser.XmlProcessor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileWalker {

    public static void walk(Path root) throws IOException {

        Files.walk(root)
                .filter(f -> f.toString().endsWith(".mdo"))
                .forEach(file -> {

                    try {

                        System.out.println(file);

                        XmlProcessor.process(file);

                    } catch (Exception e) {

                        e.printStackTrace();

                    }

                });

    }

}
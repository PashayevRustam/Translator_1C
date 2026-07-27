package az.translator.scanner;

import az.translator.model.MetadataFile;
import az.translator.model.MetadataType;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class ProjectScanner {

    public List<MetadataFile> scan(Path root) throws IOException {

        List<MetadataFile> result = new ArrayList<>();

        Files.walk(root)

                .filter(path -> {

                    String name = path.getFileName().toString();

                    return name.endsWith(".mdo")
                            || name.equals("Form.form");

                })

                .forEach(file -> {

                    result.add(

                            new MetadataFile(

                                    file,

                                    detect(file)

                            )

                    );

                });

        return result;

    }

    private MetadataType detect(Path path) {

        String p = path.toString().replace("\\", "/");

        if (p.contains("/Catalogs/"))
            return MetadataType.CATALOG;

        if (p.contains("/Documents/"))
            return MetadataType.DOCUMENT;

        if (p.contains("/Reports/"))
            return MetadataType.REPORT;

        if (p.contains("/Enums/"))
            return MetadataType.ENUM;

        if (p.contains("/Forms/"))
            return MetadataType.FORM;

        if (p.contains("/CommonForms/"))
            return MetadataType.COMMON_FORM;

        if (p.contains("/CommonModules/"))
            return MetadataType.COMMON_MODULE;

        return MetadataType.UNKNOWN;

    }

}
package az.translator.model;

import java.nio.file.Path;

public record MetadataFile(

        Path path,

        MetadataType type

) {
}
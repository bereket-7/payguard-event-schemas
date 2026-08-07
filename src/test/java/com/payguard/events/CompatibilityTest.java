package com.payguard.events;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.apache.avro.Schema;
import org.apache.avro.SchemaCompatibility;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CompatibilityTest {

    static Stream<Path> goldenSchemas() throws IOException {
        Path goldenDir = Path.of("src/test/resources/golden");
        return Files.walk(goldenDir).filter(path -> path.toString().endsWith(".avsc"));
    }

    @ParameterizedTest
    @MethodSource("goldenSchemas")
    void currentSchemaIsBackwardCompatibleWithReleasedVersion(Path goldenFile) throws IOException {
        String relative = goldenDirRelativePath(goldenFile);
        Path currentFile = Path.of("schemas").resolve(relative);
        Schema golden = new Schema.Parser().parse(Files.readString(goldenFile));
        Schema current = new Schema.Parser().parse(Files.readString(currentFile));

        for (Schema.Field field : golden.getFields()) {
            assertNotNull(
                    current.getField(field.name()),
                    relative + ": removed field '" + field.name() + "' — bump the major version instead");
        }

        SchemaCompatibility.SchemaPairCompatibility compatibility =
                SchemaCompatibility.checkReaderWriterCompatibility(current, golden);
        assertEquals(
                SchemaCompatibility.SchemaCompatibilityType.COMPATIBLE,
                compatibility.getType(),
                relative + ": " + compatibility.getDescription());
    }

    private static String goldenDirRelativePath(Path goldenFile) {
        Path goldenRoot = Path.of("src/test/resources/golden");
        return goldenRoot.relativize(goldenFile).toString();
    }
}

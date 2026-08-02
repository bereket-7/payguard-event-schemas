package com.payguard.events;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.apache.avro.Schema;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class SchemaParsesTest {

    static Stream<Path> schemaFiles() throws IOException {
        Path schemasDir = Path.of("schemas");
        return Files.walk(schemasDir)
                .filter(path -> path.toString().endsWith(".avsc"));
    }

    @ParameterizedTest
    @MethodSource("schemaFiles")
    void everySchemaParses(Path schemaFile) throws IOException {
        String json = Files.readString(schemaFile);
        Schema schema = new Schema.Parser().parse(json);
        assertNotNull(schema.getName());
    }

    @Test
    void paymentFailedSchemaExists() throws IOException {
        Path schemaFile = Path.of("schemas/payment/payment-failed.avsc");
        Schema schema = new Schema.Parser().parse(Files.readString(schemaFile));
        assertNotNull(schema.getField("merchant_id"));
    }
}

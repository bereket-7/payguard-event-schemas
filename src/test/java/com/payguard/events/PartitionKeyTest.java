package com.payguard.events;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.apache.avro.Schema;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class PartitionKeyTest {

    static Stream<Path> schemaFiles() throws IOException {
        Path schemasDir = Path.of("schemas");
        return Files.walk(schemasDir)
                .filter(path -> path.toString().endsWith(".avsc"));
    }

    @ParameterizedTest
    @MethodSource("schemaFiles")
    void everyRecordCarriesMerchantId(Path schemaFile) throws IOException {
        Schema schema = new Schema.Parser().parse(Files.readString(schemaFile));
        assertNotNull(schema.getField("merchant_id"), schemaFile + " must carry merchant_id");
    }
}

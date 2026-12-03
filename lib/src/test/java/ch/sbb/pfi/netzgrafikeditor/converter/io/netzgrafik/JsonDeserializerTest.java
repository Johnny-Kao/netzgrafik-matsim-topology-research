package ch.sbb.pfi.netzgrafikeditor.converter.io.netzgrafik;

import ch.sbb.pfi.netzgrafikeditor.converter.core.model.NetworkGraphic;
import ch.sbb.pfi.netzgrafikeditor.converter.test.TestCase;
import ch.sbb.pfi.netzgrafikeditor.converter.test.TestScenario;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

class JsonDeserializerTest {

    private JsonDeserializer deserializer;

    @BeforeEach
    void setUp() {
        deserializer = new JsonDeserializer();
    }

    @Test
    void testRead_fromString() throws IOException {
        String jsonString = Files.readString(TestCase.SIMPLE.getPath());

        NetworkGraphic networkGraphic = deserializer.read(jsonString);

        System.out.println(networkGraphic);
        Assertions.assertNotNull(networkGraphic);
    }

    @Test
    void testRead_timeWarnings() throws IOException {
        NetworkGraphic networkGraphic = deserializer.read(TestScenario.REALISTIC_SCENARIO.getNetworkGraphicFilePath());
        var section = networkGraphic.getTrainrunSections().stream()
                .filter(candidate -> candidate.getId() == 579).findFirst().orElseThrow();

        var warning = section.getSourceArrival().getWarning();
        Assertions.assertNotNull(warning);
        Assertions.assertEquals("Source Arrival Warning", warning.getTitle());
        Assertions.assertEquals("Target arrival time cannot be reached", warning.getDescription());
        Assertions.assertNull(section.getSourceDeparture().getWarning());
    }

    @Test
    void testRead_fromFile() throws IOException {
        Path filePath = TestCase.SIMPLE.getPath();

        NetworkGraphic networkGraphic = deserializer.read(filePath);

        Assertions.assertNotNull(networkGraphic);
    }

    @Test
    void testRead_fromURL() throws IOException {
        URL url = TestCase.SIMPLE.getPath().toUri().toURL();

        NetworkGraphic networkGraphic = deserializer.read(url);

        Assertions.assertNotNull(networkGraphic);
    }
}
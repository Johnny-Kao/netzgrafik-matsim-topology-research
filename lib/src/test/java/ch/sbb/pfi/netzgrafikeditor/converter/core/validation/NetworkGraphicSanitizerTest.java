package ch.sbb.pfi.netzgrafikeditor.converter.core.validation;

import ch.sbb.pfi.netzgrafikeditor.converter.core.model.NetworkGraphic;
import ch.sbb.pfi.netzgrafikeditor.converter.core.model.Node;
import ch.sbb.pfi.netzgrafikeditor.converter.core.model.Trainrun;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NetworkGraphicSanitizerTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void preservesUnnamedTrainruns(String name) {
        NetworkGraphic original = NetworkGraphic.builder()
                .nodes(List.of(Node.builder().betriebspunktName("A").build()))
                .trainruns(List.of(Trainrun.builder().name(name).build(),
                        Trainrun.builder().name("IC 1").build()))
                .build();

        NetworkGraphic result = new NetworkGraphicSanitizer(original, true,
                id -> id.trim().replace(" ", "_")).run();

        assertEquals(name, result.getTrainruns().getFirst().getName());
        assertEquals("IC_1", result.getTrainruns().getLast().getName());
    }

    @Test
    void rejectsEmptyNodeName() {
        NetworkGraphic original = NetworkGraphic.builder()
                .nodes(List.of(Node.builder().betriebspunktName("").build()))
                .trainruns(List.of())
                .build();

        assertThrows(IllegalArgumentException.class,
                () -> new NetworkGraphicSanitizer(original, true, String::trim).run());
    }
}

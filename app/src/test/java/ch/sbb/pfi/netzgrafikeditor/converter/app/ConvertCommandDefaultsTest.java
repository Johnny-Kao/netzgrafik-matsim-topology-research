package ch.sbb.pfi.netzgrafikeditor.converter.app;

import ch.sbb.pfi.netzgrafikeditor.converter.core.NetworkGraphicConverterConfig;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConvertCommandDefaultsTest {

    @Test
    void serviceDayDefaultsMatchLibrary() {
        var spec = new CommandLine(new ConvertCommand(null, null)).getCommandSpec();
        var defaults = NetworkGraphicConverterConfig.builder().build();
        var converter = new ServiceDayTimeConverter();

        assertEquals(defaults.getServiceDayStart(), converter.convert(spec.findOption("-s").defaultValue()));
        assertEquals(defaults.getServiceDayEnd(), converter.convert(spec.findOption("-e").defaultValue()));
    }
}

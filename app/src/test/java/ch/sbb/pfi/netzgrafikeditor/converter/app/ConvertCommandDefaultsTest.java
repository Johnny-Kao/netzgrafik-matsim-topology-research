package ch.sbb.pfi.netzgrafikeditor.converter.app;

import ch.sbb.pfi.netzgrafikeditor.converter.core.NetworkGraphicConverterConfig;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConvertCommandDefaultsTest {

    @Test
    void serviceDayDefaultsMatchLibrary() {
        var command = new ConvertCommand(null, null);
        var factory = new CommandLine.IFactory() {
            @Override
            public <K> K create(Class<K> type) throws Exception {
                if (type == ConvertCommand.ManifestVersionProvider.class) {
                    return type.cast(command.new ManifestVersionProvider());
                }
                return CommandLine.defaultFactory().create(type);
            }
        };
        var spec = new CommandLine(command, factory).getCommandSpec();
        var defaults = NetworkGraphicConverterConfig.builder().build();
        var converter = new ServiceDayTimeConverter();

        assertEquals(defaults.getServiceDayStart(), converter.convert(spec.findOption("-s").defaultValue()));
        assertEquals(defaults.getServiceDayEnd(), converter.convert(spec.findOption("-e").defaultValue()));
    }
}

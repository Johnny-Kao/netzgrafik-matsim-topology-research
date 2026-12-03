package ch.sbb.pfi.netzgrafikeditor.converter.core;

import ch.sbb.pfi.netzgrafikeditor.converter.adapter.gtfs.GtfsSupplyBuilder;
import ch.sbb.pfi.netzgrafikeditor.converter.adapter.gtfs.model.Calendar;
import ch.sbb.pfi.netzgrafikeditor.converter.adapter.gtfs.model.GtfsSchedule;
import ch.sbb.pfi.netzgrafikeditor.converter.adapter.gtfs.model.Route;
import ch.sbb.pfi.netzgrafikeditor.converter.core.supply.fallback.NoInfrastructureRepository;
import ch.sbb.pfi.netzgrafikeditor.converter.core.supply.fallback.NoRollingStockRepository;
import ch.sbb.pfi.netzgrafikeditor.converter.core.supply.fallback.NoVehicleCircuitsPlanner;
import ch.sbb.pfi.netzgrafikeditor.converter.io.netzgrafik.JsonFileReader;
import ch.sbb.pfi.netzgrafikeditor.converter.test.TestCase;
import ch.sbb.pfi.netzgrafikeditor.converter.test.TestScenario;
import ch.sbb.pfi.netzgrafikeditor.converter.util.time.ServiceDayTime;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Research-only characterization: these assertions describe observed behavior,
 * not an endorsement of the unresolved input/output contracts.
 */
class ResearchConversionContractsTest {

    @TempDir
    Path directory;

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void weekdayRestrictedInputStillProducesAnAlwaysCalendar() throws IOException {
        ObjectNode input = read(TestCase.SIMPLE.getPath());
        ((ObjectNode) input.path("metadata").path("trainrunTimeCategories").get(0))
                .putArray("weekday").add(1).add(2).add(3).add(4).add(5);

        GtfsSchedule schedule = convert(input, "weekday");
        assertEquals(1, schedule.getCalendars().size());
        assertEquals(Calendar.Type.AVAILABLE, schedule.getCalendars().getFirst().getSaturday());
        assertFalse(schedule.getTrips().isEmpty());
        assertTrue(schedule.getTrips().stream()
                .allMatch(trip -> Calendar.DEFAULT_ID.equals(trip.getServiceId())));
    }

    @Test
    void explicitIntervalExcludesDepartureExactlyAtUpperBound() throws IOException {
        ObjectNode input = read(TestCase.SIMPLE.getPath());
        ((ObjectNode) input.path("metadata").path("trainrunTimeCategories").get(1))
                .putArray("dayTimeInterval").addObject().put("from", 360).put("to", 425);
        ((ObjectNode) input.path("trainruns").get(0)).put("trainrunTimeCategoryId", 1);

        GtfsSchedule schedule = convert(input, "interval");
        assertTrue(schedule.getStopTimes().stream().anyMatch(stop -> stop.getStopSequence() == 1
                && stop.getTripId().contains("_FORWARD_")
                && stop.getDepartureTime().equals(ServiceDayTime.of(6, 5, 0))));
        assertFalse(schedule.getStopTimes().stream().anyMatch(stop -> stop.getStopSequence() == 1
                && stop.getTripId().contains("_FORWARD_")
                && stop.getDepartureTime().equals(ServiceDayTime.of(7, 5, 0))));
    }

    @Test
    void duplicateInternalNodeIdRetainsFirstNodeInConvertedSchedule() throws IOException {
        ObjectNode input = read(TestCase.SIMPLE.getPath());
        ObjectNode original = (ObjectNode) input.path("nodes").get(0);
        ObjectNode duplicate = original.deepCopy();
        duplicate.put("betriebspunktName", "ResearchDuplicate");
        duplicate.put("fullName", "Different station");
        // Avoid unrelated duplicated port identifiers.
        duplicate.putArray("ports");
        duplicate.putArray("transitions");
        input.withArray("nodes").add(duplicate);

        GtfsSchedule schedule = convert(input, "duplicate");
        assertTrue(schedule.getStops().stream().anyMatch(stop -> stop.getStopId().equals("A")));
        assertFalse(schedule.getStops().stream().anyMatch(stop -> stop.getStopId().equals("ResearchDuplicate")));
        assertTrue(schedule.getStopTimes().stream().anyMatch(stop -> stop.getStopId().equals("A")));
    }

    @Test
    void changingOneCollidingTrainNameRenamesTheOtherRoute() throws IOException {
        ObjectNode input = read(TestScenario.REALISTIC_SCENARIO.getNetworkGraphicFilePath());
        ObjectNode first = (ObjectNode) input.path("trainruns").get(0);
        ObjectNode second = (ObjectNode) input.path("trainruns").get(1);
        GtfsSchedule original = convert(input, "original");
        String firstRoute = route(original, first.path("name").asText()).getRouteShortName();
        String secondRoute = route(original, second.path("name").asText()).getRouteShortName();
        assertNotEquals(firstRoute, secondRoute);

        first.put("name", "ResearchCollision");
        second.put("name", "ResearchCollision");
        GtfsSchedule collision = convert(input, "collision");
        String baseRoute = route(collision, "ResearchCollision").getRouteShortName();
        String suffixedRoute = route(collision, "ResearchCollision_2").getRouteShortName();
        assertNotEquals(baseRoute, suffixedRoute);

        if (baseRoute.equals(firstRoute)) {
            first.put("name", "ResearchOther");
        } else {
            assertEquals(secondRoute, baseRoute);
            second.put("name", "ResearchOther");
        }
        GtfsSchedule edited = convert(input, "edited");
        assertEquals(suffixedRoute, route(edited, "ResearchCollision").getRouteShortName());
        assertFalse(edited.getRoutes().stream().anyMatch(route -> route.getRouteId().equals("ResearchCollision_2")));
    }

    private static Route route(GtfsSchedule schedule, String id) {
        return schedule.getRoutes().stream().filter(route -> id.equals(route.getRouteId()))
                .findFirst().orElseThrow(() -> new AssertionError("Missing route " + id));
    }

    private ObjectNode read(Path path) throws IOException {
        return (ObjectNode) mapper.readTree(path.toFile());
    }

    private GtfsSchedule convert(ObjectNode input, String name) throws IOException {
        Path path = directory.resolve(name + ".json");
        mapper.writeValue(path.toFile(), input);
        var config = NetworkGraphicConverterConfig.builder().useTrainNamesAsIds(true).build();
        var stock = new NoRollingStockRepository();
        var builder = new GtfsSupplyBuilder(new NoInfrastructureRepository(), stock,
                new NoVehicleCircuitsPlanner(stock));
        AtomicReference<GtfsSchedule> result = new AtomicReference<>();
        new NetworkGraphicConverter<>(config, new JsonFileReader(path), builder, result::set).run();
        assertNotNull(result.get());
        return result.get();
    }
}

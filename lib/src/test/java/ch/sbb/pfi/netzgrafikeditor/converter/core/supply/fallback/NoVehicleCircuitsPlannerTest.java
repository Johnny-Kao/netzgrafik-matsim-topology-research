package ch.sbb.pfi.netzgrafikeditor.converter.core.supply.fallback;

import ch.sbb.pfi.netzgrafikeditor.converter.core.supply.DepartureInfo;
import ch.sbb.pfi.netzgrafikeditor.converter.core.supply.TransitLineInfo;
import ch.sbb.pfi.netzgrafikeditor.converter.core.supply.TransitRouteInfo;
import ch.sbb.pfi.netzgrafikeditor.converter.core.supply.TransportMode;
import ch.sbb.pfi.netzgrafikeditor.converter.util.time.ServiceDayTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NoVehicleCircuitsPlannerTest {

    @Test
    void planConsumesRegisteredDepartures() {
        var planner = new NoVehicleCircuitsPlanner(new NoRollingStockRepository());
        var route = new TransitRouteInfo("route", new TransitLineInfo("line", "IC", TransportMode.RAIL));
        planner.register(new DepartureInfo(route, ServiceDayTime.of(6, 0, 0)));
        planner.register(new DepartureInfo(route, ServiceDayTime.of(6, 30, 0)));

        assertEquals(2, planner.plan().size());
        assertEquals(0, planner.plan().size());
    }
}

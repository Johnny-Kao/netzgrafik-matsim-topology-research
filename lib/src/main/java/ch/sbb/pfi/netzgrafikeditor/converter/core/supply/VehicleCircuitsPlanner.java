package ch.sbb.pfi.netzgrafikeditor.converter.core.supply;

import java.util.List;

/**
 * Create a fresh planner for each conversion so departures from different conversions are not mixed.
 */
public interface VehicleCircuitsPlanner {

    void register(DepartureInfo departureInfo);

    List<VehicleAllocation> plan();

}

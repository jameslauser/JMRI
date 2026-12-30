package jmri.jmrit.operations.rollingstock.cars;

import org.junit.Assert;
import org.junit.jupiter.api.Test;

import jmri.InstanceManager;
import jmri.jmrit.operations.OperationsTestCase;
import jmri.jmrit.operations.locations.*;
import jmri.jmrit.operations.locations.schedules.Schedule;
import jmri.jmrit.operations.locations.schedules.ScheduleManager;
import jmri.jmrit.operations.router.Router;
import jmri.jmrit.operations.setup.Setup;

/**
 *
 * @author Paul Bender Copyright (C) 2017
 */
public class CarTest extends OperationsTestCase {

    @Test
    public void testCTor() {
        Car t = new Car();
        Assert.assertNotNull("exists", t);
    }

    @Test
    public void testLoadNames() {
        Car car = new Car();
        car.setLoadName("the load");
        car.setReturnWhenEmptyLoadName("Return empty load");
        car.setReturnWhenLoadedLoadName("Return loaded load");

        Assert.assertEquals("confirm load name", "the load", car.getLoadName());
        Assert.assertEquals("confirm RWE load name", "Return empty load", car.getReturnWhenEmptyLoadName());
        Assert.assertEquals("confirm RWL load name", "Return loaded load", car.getReturnWhenLoadedLoadName());
    }

    @Test
    public void testSameScheduleMove() {
        Location location = InstanceManager.getDefault(LocationManager.class).newLocation("Town");
        Schedule schedule = InstanceManager.getDefault(ScheduleManager.class).newSchedule("Paper");
        schedule.addItem("Boxcar");
        Track spurA = location.addTrack("Spur A", Track.SPUR);
        Track spurB = location.addTrack("Spur B", Track.SPUR);
        Track spurC = location.addTrack("Spur C", Track.SPUR);
        for (Track track : location.getTracksList()) {
            track.setLength(500);
            track.addTypeName("Boxcar");
        }
        location.addTypeName("Boxcar");
        spurA.setSchedule(schedule);
        spurB.setSchedule(schedule);

        Car car = InstanceManager.getDefault(CarManager.class).newRS("CP", "1");
        car.setTypeName("Boxcar");
        car.setLength("40");
        Assert.assertEquals(Track.OKAY, car.setLocation(location, spurA));

        Assert.assertEquals("option disabled", Track.OKAY, car.checkDestination(location, spurB));

        Setup.setPreventSameScheduleMovesEnabled(true);
        Assert.assertEquals("same schedule (Paper) as track (Spur A)", car.checkDestination(location, spurB));
        Assert.assertEquals("no schedule", Track.OKAY, car.checkDestination(location, spurC));
        Assert.assertEquals("current track", Track.OKAY, car.checkSameScheduleMove(spurA));

        // the router won't move the car either
        car.setFinalDestination(location);
        car.setFinalDestinationTrack(spurB);
        Router router = InstanceManager.getDefault(Router.class);
        Assert.assertFalse("not routed", router.setDestination(car, null, null));
        Assert.assertEquals("same schedule (Paper) as track (Spur A)", router.getStatus());

        // manual moves are still allowed
        Assert.assertEquals(Track.OKAY, car.setDestination(location, spurB));
    }

    @Test
    public void testReturnFromStagingToStaging() {
        LocationManager locationManager = InstanceManager.getDefault(LocationManager.class);
        Location east = locationManager.newLocation("East Staging");
        Location west = locationManager.newLocation("West Staging");
        Track eastTrack = east.addTrack("East 1", Track.STAGING);
        Track westTrack = west.addTrack("West 1", Track.STAGING);
        eastTrack.setLength(500);
        eastTrack.addTypeName("Boxcar");
        eastTrack.setLoadSwapEnabled(true);
        east.addTypeName("Boxcar");

        Car car = InstanceManager.getDefault(CarManager.class).newRS("CP", "1");
        car.setTypeName("Boxcar");
        car.setLength("40");
        car.setReturnWhenEmptyDestination(west);
        car.setReturnWhenEmptyDestTrack(westTrack);
        car.setReturnWhenLoadedDestination(west);
        car.setReturnWhenEmptyLoadName("MT");
        car.setReturnWhenLoadedLoadName("Full");
        Assert.assertEquals(Track.OKAY, car.setLocation(east, eastTrack));

        // arrive loaded, becomes empty
        car.setLoadName("L");
        car.loadNext(eastTrack);
        Assert.assertEquals("E", car.getLoadName());
        Assert.assertNull("RWE not set", car.getFinalDestination());

        // arrive empty, becomes loaded
        car.loadNext(eastTrack);
        Assert.assertEquals("L", car.getLoadName());
        Assert.assertNull("RWL not set", car.getFinalDestination());

        Setup.setStagingAllowReturnEnabled(true);
        car.setLoadName("L");
        car.loadNext(eastTrack);
        Assert.assertEquals("MT", car.getLoadName());
        Assert.assertEquals("RWE set", west, car.getFinalDestination());
        Assert.assertEquals(westTrack, car.getFinalDestinationTrack());
    }
}

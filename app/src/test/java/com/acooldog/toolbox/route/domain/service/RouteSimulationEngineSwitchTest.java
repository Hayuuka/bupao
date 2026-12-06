package com.acooldog.toolbox.route.domain.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.acooldog.toolbox.route.domain.model.RouteDefinition;
import com.acooldog.toolbox.route.domain.model.RoutePoint;
import com.acooldog.toolbox.route.domain.model.RouteSimulationConfig;
import com.acooldog.toolbox.route.domain.model.SimulationFrame;

import org.junit.Test;

import java.util.Arrays;

public class RouteSimulationEngineSwitchTest {
    private static final double METERS_PER_LONGITUDE_DEGREE = 111319.49d;

    @Test
    public void switchRoute_keepsFirstFrameWithinOneStep() {
        RouteSimulationEngine engine = new RouteSimulationEngine(buildEastRoute(), speedConfig(3.0d, 1));
        SimulationFrame last = null;
        for (int i = 0; i < 5; i++) {
            last = engine.next();
        }

        engine.switchRoute(buildNorthRoute());
        assertTrue(engine.isInTransition());
        SimulationFrame first = engine.next();

        assertTrue(distanceMeters(last.getPoint(), first.getPoint()) <= 3.05d);
    }

    @Test
    public void switchRoute_neverTeleportsDuringWholeTransition() {
        RouteSimulationEngine engine = new RouteSimulationEngine(buildEastRoute(), speedConfig(3.0d, 1));
        SimulationFrame previous = engine.next();
        engine.switchRoute(buildNorthRoute());

        int ticks = 0;
        while (engine.isInTransition() && ticks < 500) {
            SimulationFrame frame = engine.next();
            assertTrue("teleport at tick " + ticks,
                    distanceMeters(previous.getPoint(), frame.getPoint()) <= 3.05d);
            previous = frame;
            ticks++;
        }
        assertFalse(engine.isInTransition());
        assertEquals(0.001d, previous.getPoint().getWgsLatitude(), 0.000001d);
    }

    @Test
    public void switchRoute_departsAlongCurrentBearing() {
        RouteSimulationEngine engine = new RouteSimulationEngine(buildEastRoute(), speedConfig(3.0d, 1));
        SimulationFrame last = engine.next();
        float departureBearing = last.getBearing();

        engine.switchRoute(buildNorthRoute());
        SimulationFrame first = engine.next();

        assertTrue(bearingDifference(departureBearing, first.getBearing()) < 25f);
    }

    @Test
    public void switchRoute_entersNewRouteAtNearestProjection() {
        RouteDefinition longEast = buildRoute("long-east",
                new RoutePoint(0d, 0d, 0d, 0d, 0d),
                new RoutePoint(0.002d, 0d, 0.002d, 0d, 0d));
        RouteSimulationEngine engine = new RouteSimulationEngine(longEast, speedConfig(3.0d, 1));
        for (int i = 0; i < 40; i++) {
            engine.next();
        }
        double currentLongitude = 120d / METERS_PER_LONGITUDE_DEGREE;

        RouteDefinition lShaped = buildRoute("l-shaped",
                new RoutePoint(0.0005d, 0.001d, 0.0005d, 0.001d, 0d),
                new RoutePoint(0.0015d, 0.001d, 0.0015d, 0.001d, 0d),
                new RoutePoint(0.0015d, 0.002d, 0.0015d, 0.002d, 0d));
        engine.switchRoute(lShaped);
        drainTransition(engine);

        SimulationFrame frame = engine.next();
        assertEquals(0.001d, frame.getPoint().getWgsLatitude(), 0.000001d);
        assertTrue(frame.getPoint().getWgsLongitude() >= currentLongitude - 0.00005d);
        assertTrue(frame.getPoint().getWgsLongitude() <= 0.0015d);
        for (int i = 0; i < 5; i++) {
            frame = engine.next();
            assertEquals(0.001d, frame.getPoint().getWgsLatitude(), 0.000001d);
        }
    }

    @Test
    public void switchRoute_routeStartPolicyEntersAtFirstPoint() {
        RouteSimulationEngine engine = new RouteSimulationEngine(buildEastRoute(), speedConfig(3.0d, 1));
        for (int i = 0; i < 5; i++) {
            engine.next();
        }

        engine.switchRoute(buildNorthRoute(), RouteSimulationEngine.EntryPolicy.ROUTE_START);
        drainTransition(engine);

        SimulationFrame frame = engine.next();
        assertEquals(0.001d, frame.getPoint().getWgsLatitude(), 0.000001d);
        assertTrue(frame.getPoint().getWgsLongitude() < 0.0005d + 10d / METERS_PER_LONGITUDE_DEGREE);
    }

    @Test
    public void switchRoute_snapsWhenEntryIsWithinOneMeter() {
        RouteSimulationEngine engine = new RouteSimulationEngine(buildEastRoute(), speedConfig(3.0d, 1));
        SimulationFrame last = engine.next();
        RoutePoint here = last.getPoint();
        RouteDefinition continuation = buildRoute("continuation",
                here,
                new RoutePoint(here.getBdLongitude() + 0.001d, here.getBdLatitude(),
                        here.getWgsLongitude() + 0.001d, here.getWgsLatitude(), 0d));

        engine.switchRoute(continuation);

        assertFalse(engine.isInTransition());
        assertSame(continuation, engine.getActiveRoute());
    }

    @Test
    public void switchRoute_beforeFirstFrameAdoptsRouteDirectly() {
        RouteSimulationEngine engine = new RouteSimulationEngine(buildEastRoute(), speedConfig(3.0d, 1));
        RouteDefinition north = buildNorthRoute();

        engine.switchRoute(north);

        assertSame(north, engine.getActiveRoute());
        assertFalse(engine.isInTransition());
        SimulationFrame frame = engine.next();
        assertEquals(0.001d, frame.getPoint().getWgsLatitude(), 0.000001d);
    }

    @Test
    public void queue_autoAdvancesWhenLoopsComplete() {
        RouteDefinition shortEast = buildRoute("short-east",
                new RoutePoint(0d, 0d, 0d, 0d, 0d),
                new RoutePoint(0.0001d, 0d, 0.0001d, 0d, 0d));
        RouteSimulationEngine engine = new RouteSimulationEngine(shortEast, speedConfig(3.0d, 1));
        RouteDefinition north = buildNorthRoute();
        engine.enqueueRoute(north);

        SimulationFrame frame = null;
        int ticks = 0;
        while (engine.getActiveRoute() != north && ticks < 200) {
            frame = engine.next();
            assertFalse(frame.isFinished());
            ticks++;
        }
        assertSame(north, engine.getActiveRoute());
        assertEquals(0, engine.getQueuedRouteCount());
        assertFalse(engine.isFinished());
    }

    @Test
    public void switchRoute_afterFinishedRestartsSimulation() {
        RouteDefinition shortEast = buildRoute("short-east",
                new RoutePoint(0d, 0d, 0d, 0d, 0d),
                new RoutePoint(0.0001d, 0d, 0.0001d, 0d, 0d));
        RouteSimulationEngine engine = new RouteSimulationEngine(shortEast, speedConfig(3.0d, 1));
        SimulationFrame frame = engine.next();
        while (!frame.isFinished()) {
            frame = engine.next();
        }

        engine.switchRoute(buildNorthRoute());
        assertTrue(engine.isInTransition());
        SimulationFrame restarted = engine.next();
        assertFalse(restarted.isFinished());
        assertTrue(restarted.getSpeedMetersPerSecond() > 0f);
    }

    @Test
    public void switchRoute_easesSpeedTowardUpdatedConfig() {
        RouteSimulationEngine engine = new RouteSimulationEngine(buildEastRoute(), speedConfig(3.0d, 1));
        engine.next();
        engine.switchRoute(buildNorthRoute());

        SimulationFrame first = engine.next();
        assertTrue(first.getSpeedMetersPerSecond() <= 3.2f);
        engine.updateConfig(speedConfig(6.0d, 1));

        float maxDuringTransition = 0f;
        int ticks = 0;
        while (engine.isInTransition() && ticks < 500) {
            SimulationFrame frame = engine.next();
            maxDuringTransition = Math.max(maxDuringTransition, frame.getSpeedMetersPerSecond());
            ticks++;
        }
        assertTrue(maxDuringTransition > 4.5f);
        assertEquals(6.0f, engine.next().getSpeedMetersPerSecond(), 0.0001f);
    }

    @Test
    public void switchRoute_lowSpeedHoldThenResume() {
        RouteSimulationEngine engine = new RouteSimulationEngine(buildEastRoute(), speedConfig(0.05d, 1));
        engine.next();
        engine.switchRoute(buildNorthRoute());

        SimulationFrame held = engine.next();
        assertTrue(engine.isInTransition());
        assertTrue(held.getSpeedMetersPerSecond() < 0.1f);

        engine.updateConfig(speedConfig(3.0d, 1));
        boolean accelerated = false;
        int ticks = 0;
        while (engine.isInTransition() && ticks < 1000) {
            SimulationFrame frame = engine.next();
            if (frame.getSpeedMetersPerSecond() > 0.5f) {
                accelerated = true;
            }
            ticks++;
        }
        assertTrue(accelerated);
        assertEquals(3.0f, engine.next().getSpeedMetersPerSecond(), 0.0001f);
    }

    @Test
    public void switchRoute_retargetDuringTransitionRebuildsBridge() {
        RouteSimulationEngine engine = new RouteSimulationEngine(buildEastRoute(), speedConfig(3.0d, 1));
        engine.next();
        engine.switchRoute(buildNorthRoute());
        engine.next();
        engine.next();

        RouteDefinition farWest = buildRoute("far-west",
                new RoutePoint(-0.001d, -0.001d, -0.001d, -0.001d, 0d),
                new RoutePoint(-0.002d, -0.001d, -0.002d, -0.001d, 0d));
        engine.switchRoute(farWest);
        drainTransition(engine);

        assertSame(farWest, engine.getActiveRoute());
        SimulationFrame frame = engine.next();
        assertEquals(-0.001d, frame.getPoint().getWgsLatitude(), 0.000001d);
    }

    @Test
    public void switchRoute_interpolatesAltitudeAcrossBridge() {
        RouteSimulationEngine engine = new RouteSimulationEngine(buildEastRoute(), speedConfig(3.0d, 1));
        engine.next();
        RouteDefinition elevated = buildRoute("elevated",
                new RoutePoint(0d, 0.001d, 0d, 0.001d, 100d),
                new RoutePoint(0.001d, 0.001d, 0.001d, 0.001d, 100d));
        engine.switchRoute(elevated);

        boolean sawIntermediate = false;
        int ticks = 0;
        while (engine.isInTransition() && ticks < 500) {
            double altitude = engine.next().getPoint().getAltitude();
            if (altitude > 1d && altitude < 99d) {
                sawIntermediate = true;
            }
            ticks++;
        }
        assertTrue(sawIntermediate);
        assertEquals(100d, engine.next().getPoint().getAltitude(), 0.01d);
    }

    @Test
    public void switchRoute_nearEndEntryRunsWholeNewRoute() {
        RouteSimulationEngine engine = new RouteSimulationEngine(buildEastRoute(), speedConfig(3.0d, 1));
        for (int i = 0; i < 5; i++) {
            engine.next();
        }
        RouteDefinition endingHere = buildRoute("ending-here",
                new RoutePoint(-0.001d, 0.001d, -0.001d, 0.001d, 0d),
                new RoutePoint(0d, 0.001d, 0d, 0.001d, 0d));

        engine.switchRoute(endingHere);
        drainTransition(engine);

        assertSame(endingHere, engine.getActiveRoute());
        assertFalse(engine.isFinished());
        SimulationFrame frame = engine.next();
        assertEquals(0.001d, frame.getPoint().getWgsLatitude(), 0.00005d);
        assertTrue(frame.getPoint().getWgsLongitude() < -0.0009d);

        int ticks = 0;
        while (!frame.isFinished() && ticks < 500) {
            frame = engine.next();
            ticks++;
        }
        assertTrue(frame.isFinished());
        assertTrue("new route finished too early: " + ticks, ticks > 30);
        assertEquals(0d, frame.getPoint().getWgsLongitude(), 0.000001d);
        assertEquals(0.001d, frame.getPoint().getWgsLatitude(), 0.000001d);
    }

    @Test
    public void switchRoute_midRouteEntryContinuesToNewRouteEnd() {
        RouteSimulationEngine engine = new RouteSimulationEngine(buildEastRoute(), speedConfig(3.0d, 1));
        for (int i = 0; i < 5; i++) {
            engine.next();
        }
        RouteDefinition north = buildNorthRoute();

        engine.switchRoute(north);
        drainTransition(engine);

        SimulationFrame frame = engine.next();
        int ticks = 0;
        while (!frame.isFinished() && ticks < 500) {
            frame = engine.next();
            ticks++;
        }
        assertTrue(frame.isFinished());
        assertTrue("new route finished too early: " + ticks, ticks > 25);
        assertEquals(0.001d, frame.getPoint().getWgsLongitude(), 0.000001d);
        assertEquals(0.001d, frame.getPoint().getWgsLatitude(), 0.000001d);
    }

    @Test
    public void switchRoute_rejectsInvalidRoute() {
        RouteSimulationEngine engine = new RouteSimulationEngine(buildEastRoute(), speedConfig(3.0d, 1));
        try {
            engine.switchRoute(null);
            org.junit.Assert.fail("expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            assertNotEquals("", expected.getMessage());
        }
    }

    private void drainTransition(RouteSimulationEngine engine) {
        int ticks = 0;
        while (engine.isInTransition() && ticks < 1000) {
            engine.next();
            ticks++;
        }
        assertFalse(engine.isInTransition());
    }

    private RouteSimulationConfig speedConfig(double speed, int loops) {
        return new RouteSimulationConfig(RouteSimulationConfig.Mode.SPEED, speed, 0.0d, loops, false, 1000L);
    }

    private RouteDefinition buildEastRoute() {
        return buildRoute("east",
                new RoutePoint(0d, 0d, 0d, 0d, 0d),
                new RoutePoint(0.001d, 0d, 0.001d, 0d, 0d));
    }

    private RouteDefinition buildNorthRoute() {
        return buildRoute("north",
                new RoutePoint(0d, 0.001d, 0d, 0.001d, 0d),
                new RoutePoint(0.001d, 0.001d, 0.001d, 0.001d, 0d));
    }

    private RouteDefinition buildRoute(String id, RoutePoint... points) {
        return new RouteDefinition(id, id, 0L, 0L, Arrays.asList(points), null);
    }

    private float bearingDifference(float first, float second) {
        float difference = Math.abs(first - second) % 360f;
        return difference > 180f ? 360f - difference : difference;
    }

    private double distanceMeters(RoutePoint start, RoutePoint end) {
        double earthRadius = 6371000d;
        double lat1 = Math.toRadians(start.getWgsLatitude());
        double lat2 = Math.toRadians(end.getWgsLatitude());
        double deltaLat = lat2 - lat1;
        double deltaLon = Math.toRadians(end.getWgsLongitude() - start.getWgsLongitude());
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }
}
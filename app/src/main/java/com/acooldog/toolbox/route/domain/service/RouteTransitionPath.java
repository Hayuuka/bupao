package com.acooldog.toolbox.route.domain.service;

import com.acooldog.toolbox.route.domain.model.RoutePoint;

/**
 * Cubic Bezier bridge between two route positions, sampled into an arc-length
 * table so traversal stays constant-speed and tangents stay continuous.
 */
final class RouteTransitionPath {
    private static final double EARTH_RADIUS_METERS = 6371000d;
    private static final int SAMPLE_COUNT = 256;

    private final RoutePoint from;
    private final RoutePoint to;
    private final double referenceLatitudeRadians;
    private final double[] sampleEast;
    private final double[] sampleNorth;
    private final double[] cumulativeMeters;
    private final double lengthMeters;

    private RouteTransitionPath(RoutePoint from, RoutePoint to, double[] controlPoints) {
        this.from = from;
        this.to = to;
        this.referenceLatitudeRadians = Math.toRadians(from.getWgsLatitude());
        this.sampleEast = new double[SAMPLE_COUNT + 1];
        this.sampleNorth = new double[SAMPLE_COUNT + 1];
        this.cumulativeMeters = new double[SAMPLE_COUNT + 1];
        for (int index = 0; index <= SAMPLE_COUNT; index++) {
            double t = index / (double) SAMPLE_COUNT;
            double[] point = evaluateBezier(controlPoints, t);
            sampleEast[index] = point[0];
            sampleNorth[index] = point[1];
            if (index > 0) {
                double deltaEast = sampleEast[index] - sampleEast[index - 1];
                double deltaNorth = sampleNorth[index] - sampleNorth[index - 1];
                cumulativeMeters[index] = cumulativeMeters[index - 1] + Math.hypot(deltaEast, deltaNorth);
            }
        }
        this.lengthMeters = cumulativeMeters[SAMPLE_COUNT];
    }

    static RouteTransitionPath build(RoutePoint from, float fromBearingDegrees, RoutePoint to, float toBearingDegrees) {
        double[] target = toMeters(from, to);
        double distance = Math.hypot(target[0], target[1]);
        double armLength = Math.max(1d, distance / 3d);
        double[] controlPoints = new double[]{
                0d, 0d,
                Math.sin(Math.toRadians(fromBearingDegrees)) * armLength,
                Math.cos(Math.toRadians(fromBearingDegrees)) * armLength,
                target[0] - Math.sin(Math.toRadians(toBearingDegrees)) * armLength,
                target[1] - Math.cos(Math.toRadians(toBearingDegrees)) * armLength,
                target[0], target[1]
        };
        return new RouteTransitionPath(from, to, controlPoints);
    }

    double getLengthMeters() {
        return lengthMeters;
    }

    RoutePoint pointAt(double distanceMeters) {
        double clamped = Math.max(0d, Math.min(distanceMeters, lengthMeters));
        int segment = findSegment(clamped);
        double segmentLength = cumulativeMeters[segment + 1] - cumulativeMeters[segment];
        double ratio = segmentLength <= 0d ? 0d : (clamped - cumulativeMeters[segment]) / segmentLength;
        double east = sampleEast[segment] + (sampleEast[segment + 1] - sampleEast[segment]) * ratio;
        double north = sampleNorth[segment] + (sampleNorth[segment + 1] - sampleNorth[segment]) * ratio;
        double altitudeRatio = lengthMeters <= 0d ? 1d : clamped / lengthMeters;
        double altitude = from.getAltitude() + (to.getAltitude() - from.getAltitude()) * altitudeRatio;
        return fromMeters(from, east, north, altitude);
    }

    float bearingAt(double distanceMeters) {
        double clamped = Math.max(0d, Math.min(distanceMeters, lengthMeters));
        int segment = findSegment(clamped);
        int start = Math.max(0, segment - 1);
        int end = Math.min(SAMPLE_COUNT, segment + 2);
        double deltaEast = sampleEast[end] - sampleEast[start];
        double deltaNorth = sampleNorth[end] - sampleNorth[start];
        if (Math.abs(deltaEast) < 1e-9d && Math.abs(deltaNorth) < 1e-9d) {
            deltaEast = sampleEast[segment + 1] - sampleEast[segment];
            deltaNorth = sampleNorth[segment + 1] - sampleNorth[segment];
        }
        double bearing = Math.toDegrees(Math.atan2(deltaEast, deltaNorth));
        if (bearing < 0d) {
            bearing += 360d;
        }
        return (float) bearing;
    }

    private int findSegment(double distanceMeters) {
        int low = 0;
        int high = SAMPLE_COUNT - 1;
        while (low < high) {
            int mid = (low + high + 1) >>> 1;
            if (cumulativeMeters[mid] <= distanceMeters) {
                low = mid;
            } else {
                high = mid - 1;
            }
        }
        return low;
    }

    private static double[] evaluateBezier(double[] cp, double t) {
        double u = 1d - t;
        double w0 = u * u * u;
        double w1 = 3d * u * u * t;
        double w2 = 3d * u * t * t;
        double w3 = t * t * t;
        return new double[]{
                w0 * cp[0] + w1 * cp[2] + w2 * cp[4] + w3 * cp[6],
                w0 * cp[1] + w1 * cp[3] + w2 * cp[5] + w3 * cp[7]
        };
    }

    static double[] toMeters(RoutePoint reference, RoutePoint point) {
        double north = Math.toRadians(point.getWgsLatitude() - reference.getWgsLatitude()) * EARTH_RADIUS_METERS;
        double eastScale = EARTH_RADIUS_METERS * Math.cos(Math.toRadians(reference.getWgsLatitude()));
        double east = Math.abs(eastScale) < 0.000001d
                ? 0d
                : Math.toRadians(point.getWgsLongitude() - reference.getWgsLongitude()) * eastScale;
        return new double[]{east, north};
    }

    static RoutePoint fromMeters(RoutePoint reference, double east, double north, double altitude) {
        double deltaLatitude = Math.toDegrees(north / EARTH_RADIUS_METERS);
        double eastScale = EARTH_RADIUS_METERS * Math.cos(Math.toRadians(reference.getWgsLatitude()));
        double deltaLongitude = Math.abs(eastScale) < 0.000001d ? 0d : Math.toDegrees(east / eastScale);
        return new RoutePoint(
                reference.getBdLongitude() + deltaLongitude,
                reference.getBdLatitude() + deltaLatitude,
                reference.getWgsLongitude() + deltaLongitude,
                reference.getWgsLatitude() + deltaLatitude,
                altitude
        );
    }
}
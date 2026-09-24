package com.example.autopartsmarketplace.util;

public final class DistanceUtil {
    private static final double earthRadiusKm = 6371.0;

    private DistanceUtil() {
    }

    public static double calculateDistanceKm(
            double firstLatitude,
            double firstLongitude,
            double secondLatitude,
            double secondLongitude
    ) {
        double latitudeDifference =
                Math.toRadians(secondLatitude - firstLatitude);

        double longitudeDifference =
                Math.toRadians(secondLongitude - firstLongitude);

        double firstValue =
                Math.sin(latitudeDifference / 2)
                        * Math.sin(latitudeDifference / 2)
                        + Math.cos(Math.toRadians(firstLatitude))
                        * Math.cos(Math.toRadians(secondLatitude))
                        * Math.sin(longitudeDifference / 2)
                        * Math.sin(longitudeDifference / 2);

        double secondValue =
                2 * Math.atan2(Math.sqrt(firstValue),
                        Math.sqrt(1 - firstValue));

        return earthRadiusKm * secondValue;
    }
}

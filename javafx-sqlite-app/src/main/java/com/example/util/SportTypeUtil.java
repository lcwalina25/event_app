package com.example.util;

import java.util.Arrays;
import java.util.List;

/**
 * Utility class for sport types.
 */
public class SportTypeUtil {

    private SportTypeUtil() {
        // Private constructor to prevent instantiation
    }

    /**
     * Returns the list of sport types.
     *
     * @return List of sport types
     */
    public static List<String> getSportTypes() {
        return Arrays.asList(
            "Football", "Basketball", "Tennis", "Running",
            "Cycling", "Swimming", "Volleyball", "Yoga", "Other"
        );
    }
}

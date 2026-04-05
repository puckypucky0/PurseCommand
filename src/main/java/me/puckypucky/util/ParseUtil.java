package me.puckypucky.util;

public class ParseUtil {
    /**
     * Safe int parse method from MySQL StringUtils.
     * @param intAsString;
     */
    public static int safeIntParse(String intAsString) {
        try {
            return Integer.parseInt(intAsString);
        } catch (NumberFormatException nfe) {
            return 0;
        }
    }
}

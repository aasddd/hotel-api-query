package com.ceekee.hotel.query.utils;

public class AreaTimeUtils {

    public static String areaTimeMsg(long ms) {
        return areaTimeMsg(ms, false);
    }

    public static String areaTimeMsg(long ms, boolean goMS) {
        if (goMS) {
            if (ms > 0 && ms <= 100) {
                return "100ms内";
            } else if (ms > 100 && ms <= 200) {
                return "200ms内";
            } else if (ms > 200 && ms <= 300) {
                return "300ms内";
            } else if (ms > 300 && ms <= 400) {
                return "400ms内";
            } else if (ms > 400 && ms <= 500) {
                return "500ms内";
            } else if (ms > 500 && ms <= 600) {
                return "600ms内";
            } else if (ms > 600 && ms <= 700) {
                return "700ms内";
            } else if (ms > 700 && ms <= 800) {
                return "800ms内";
            } else if (ms > 800 && ms <= 900) {
                return "900ms内";
            } else if (ms > 900 && ms <= 1000) {
                return "1s内";
            } else {
                return "1s外";
            }
        }

        if (ms > 0 && ms <= 1000) {
            return "1s内";
        } else if (ms > 1000 && ms <= 2000) {
            return "1至2s内";
        } else if (ms > 2000 && ms <= 3000) {
            return "2至3s内";
        } else if (ms > 3000 && ms <= 4000) {
            return "3至4s内";
        } else if (ms > 4000 && ms <= 5000) {
            return "4至5s内";
        } else if (ms > 5000 && ms <= 6000) {
            return "5至6s内";
        } else if (ms > 6000 && ms <= 7000) {
            return "6至7s内";
        } else if (ms > 7000 && ms <= 8000) {
            return "7至8s内";
        } else if (ms > 8000 && ms <= 9000) {
            return "8至9s内";
        } else if (ms > 9000 && ms <= 10000) {
            return "9至10s内";
        } else if (ms > 10000) {
            return "10s外";
        }

        return "";
    }
}

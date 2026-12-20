package app.meridian;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

/**
 * Time-zone maths as plain Java: offsets, a 24-hour grid across cities, and the
 * windows where everyone is inside working hours. No android.* here, so the part
 * that decides whether your 4pm call lands at 11pm somewhere else can be tested
 * on a desktop JVM.
 */
public final class Zones {

    public static final int WORK_START = 9;
    public static final int WORK_END = 17;

    public static final class City {
        public final String name;
        public final String zoneId;

        public City(String name, String zoneId) {
            this.name = name;
            this.zoneId = zoneId;
        }
    }

    public static final class Slot {
        public final int referenceHour; // hour in the reference city
        public final int[] hours;       // local hour per city
        public final int awake;         // cities inside working hours

        Slot(int referenceHour, int[] hours, int awake) {
            this.referenceHour = referenceHour;
            this.hours = hours;
            this.awake = awake;
        }
    }

    private Zones() {}

    public static List<City> presets() {
        List<City> cities = new ArrayList<>();
        cities.add(new City("Cairo", "Africa/Cairo"));
        cities.add(new City("London", "Europe/London"));
        cities.add(new City("Berlin", "Europe/Berlin"));
        cities.add(new City("Istanbul", "Europe/Istanbul"));
        cities.add(new City("Dubai", "Asia/Dubai"));
        cities.add(new City("Mumbai", "Asia/Kolkata"));
        cities.add(new City("Singapore", "Asia/Singapore"));
        cities.add(new City("Tokyo", "Asia/Tokyo"));
        cities.add(new City("Sydney", "Australia/Sydney"));
        cities.add(new City("New York", "America/New_York"));
        cities.add(new City("Chicago", "America/Chicago"));
        cities.add(new City("San Francisco", "America/Los_Angeles"));
        cities.add(new City("São Paulo", "America/Sao_Paulo"));
        cities.add(new City("Lagos", "Africa/Lagos"));
        return cities;
    }

    /** Minutes east of UTC for a zone at an instant, including any DST in force. */
    public static int offsetMinutes(String zoneId, long epochMillis) {
        TimeZone zone = TimeZone.getTimeZone(zoneId);
        return zone.getOffset(epochMillis) / 60000;
    }

    public static int localHour(String zoneId, long epochMillis) {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
        calendar.setTimeInMillis(epochMillis);
        return calendar.get(Calendar.HOUR_OF_DAY);
    }

    public static int localMinute(String zoneId, long epochMillis) {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
        calendar.setTimeInMillis(epochMillis);
        return calendar.get(Calendar.MINUTE);
    }

    /**
     * One row per hour of the day in the reference city, with the local hour in
     * every listed city. The reference city is the first entry.
     */
    public static List<Slot> grid(List<City> cities, long dayStartMillis) {
        List<Slot> slots = new ArrayList<>();
        if (cities.isEmpty()) return slots;
        String reference = cities.get(0).zoneId;
        for (int hour = 0; hour < 24; hour++) {
            long instant = dayStartMillis + hour * 3600_000L;
            int[] hours = new int[cities.size()];
            int awake = 0;
            for (int i = 0; i < cities.size(); i++) {
                int local = localHour(cities.get(i).zoneId, instant);
                hours[i] = local;
                if (local >= WORK_START && local < WORK_END) awake++;
            }
            slots.add(new Slot(localHour(reference, instant), hours, awake));
        }
        return slots;
    }

    /** Start of the day (00:00) in the given zone, as epoch millis. */
    public static long dayStart(String zoneId, long nowMillis) {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
        calendar.setTimeInMillis(nowMillis);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    /** Hours where every city is inside working hours, as [startHour, endHour) ranges. */
    public static List<int[]> fullOverlaps(List<Slot> slots) {
        List<int[]> windows = new ArrayList<>();
        if (slots.isEmpty()) return windows;
        int total = slots.get(0).hours.length;
        int start = -1;
        for (int i = 0; i <= slots.size(); i++) {
            boolean inside = i < slots.size() && slots.get(i).awake == total;
            if (inside && start < 0) start = i;
            if (!inside && start >= 0) {
                windows.add(new int[]{slots.get(start).referenceHour, slots.get(i - 1).referenceHour + 1});
                start = -1;
            }
        }
        return windows;
    }

    /** Hours where the most cities are awake (best effort when a full overlap does not exist). */
    public static List<int[]> bestPartial(List<Slot> slots) {
        List<int[]> windows = new ArrayList<>();
        if (slots.isEmpty()) return windows;
        int best = 0;
        for (Slot slot : slots) best = Math.max(best, slot.awake);
        int start = -1;
        for (int i = 0; i <= slots.size(); i++) {
            boolean inside = i < slots.size() && slots.get(i).awake == best && best > 0;
            if (inside && start < 0) start = i;
            if (!inside && start >= 0) {
                windows.add(new int[]{slots.get(start).referenceHour, slots.get(i - 1).referenceHour + 1});
                start = -1;
            }
        }
        return windows;
    }

    public static String hourLabel(int hour) {
        int normalised = ((hour % 24) + 24) % 24;
        int display = normalised % 12;
        if (display == 0) display = 12;
        return display + (normalised < 12 ? "am" : "pm");
    }

    public static String clockLabel(int hour, int minute) {
        int normalised = ((hour % 24) + 24) % 24;
        int display = normalised % 12;
        if (display == 0) display = 12;
        String minutes = (minute < 10 ? ":0" : ":") + minute;
        return display + minutes + (normalised < 12 ? "am" : "pm");
    }

    public static String rangeLabel(int[] window) {
        return hourLabel(window[0]) + "\u2013" + hourLabel(window[1] % 24);
    }
}

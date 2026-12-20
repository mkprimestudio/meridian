import app.meridian.Zones;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

/** Plain-JVM checks for the time-zone maths. Run: java -cp out ZonesTest */
public class ZonesTest {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) { passed++; System.out.println("ok   " + name); }
        else { failed++; System.out.println("FAIL " + name); }
    }

    private static long utc(int year, int month, int day, int hour, int minute) {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.clear();
        calendar.set(year, month - 1, day, hour, minute, 0);
        return calendar.getTimeInMillis();
    }

    public static void main(String[] args) {
        // July: Cairo +3 (EEST), London +1 (BST), New York -4 (EDT)
        long july = utc(2026, 7, 15, 12, 0);
        check("cairo summer offset", Zones.offsetMinutes("Africa/Cairo", july) == 180);
        check("london summer offset", Zones.offsetMinutes("Europe/London", july) == 60);
        check("new york summer offset", Zones.offsetMinutes("America/New_York", july) == -240);
        check("london summer hour", Zones.localHour("Europe/London", july) == 13);
        check("new york summer hour", Zones.localHour("America/New_York", july) == 8);

        // January: Cairo +2, London +0, New York -5
        long january = utc(2026, 1, 15, 12, 0);
        check("cairo winter offset", Zones.offsetMinutes("Africa/Cairo", january) == 120);
        check("london winter offset", Zones.offsetMinutes("Europe/London", january) == 0);
        check("new york winter offset", Zones.offsetMinutes("America/New_York", january) == -300);

        // Half-hour and 45-minute zones
        check("mumbai offset", Zones.offsetMinutes("Asia/Kolkata", july) == 330);
        check("mumbai minutes", Zones.localMinute("Asia/Kolkata", july) == 30);
        check("kathmandu offset", Zones.offsetMinutes("Asia/Kathmandu", july) == 345);

        // London DST switch on 2026-03-29 at 01:00 UTC
        long before = utc(2026, 3, 29, 0, 30);
        long after = utc(2026, 3, 29, 1, 30);
        check("london before DST", Zones.offsetMinutes("Europe/London", before) == 0);
        check("london after DST", Zones.offsetMinutes("Europe/London", after) == 60);

        List<Zones.City> cities = new ArrayList<>();
        cities.add(new Zones.City("Cairo", "Africa/Cairo"));
        cities.add(new Zones.City("London", "Europe/London"));
        cities.add(new Zones.City("New York", "America/New_York"));

        long dayStart = Zones.dayStart("Africa/Cairo", july);
        List<Zones.Slot> grid = Zones.grid(cities, dayStart);
        check("24 rows", grid.size() == 24);
        check("row covers every city", grid.get(0).hours.length == 3);
        check("reference starts at midnight", grid.get(0).referenceHour == 0);
        check("reference ends at 11pm", grid.get(23).referenceHour == 23);
        check("cairo noon is 9am in new york", grid.get(12).hours[2] == 5);

        int awakeMax = 0;
        for (Zones.Slot slot : grid) awakeMax = Math.max(awakeMax, slot.awake);
        check("all three awake for one hour (Cairo 4pm = London 2pm = NY 9am)", awakeMax == 3);

        List<int[]> cairoFull = Zones.fullOverlaps(grid);
        check("the only Cairo/London/NY window is 4pm-5pm Cairo",
                cairoFull.size() == 1 && cairoFull.get(0)[0] == 16 && cairoFull.get(0)[1] == 17);
        check("window label looks like a range", Zones.rangeLabel(cairoFull.get(0)).equals("4pm\u20135pm"));

        List<Zones.City> two = new ArrayList<>();
        two.add(new Zones.City("London", "Europe/London"));
        two.add(new Zones.City("Berlin", "Europe/Berlin"));
        List<Zones.Slot> europe = Zones.grid(two, Zones.dayStart("Europe/London", july));
        List<int[]> full = Zones.fullOverlaps(europe);
        check("london/berlin overlap exists", !full.isEmpty());
        check("overlap is 9am-4pm london time (Berlin is an hour ahead)",
                full.size() == 1 && full.get(0)[0] == 9 && full.get(0)[1] == 16);

        List<Zones.City> none = new ArrayList<>();
        none.add(new Zones.City("A", "Pacific/Auckland"));
        none.add(new Zones.City("B", "America/Los_Angeles"));
        List<Zones.Slot> spread = Zones.grid(none, Zones.dayStart("Pacific/Auckland", july));
        List<int[]> spreadFull = Zones.fullOverlaps(spread);
        check("19-hour gap still leaves a 3-hour window (Auckland 9am-12pm = LA 2pm-5pm)",
                spreadFull.size() == 1 && spreadFull.get(0)[0] == 9 && spreadFull.get(0)[1] == 12);

        check("empty city list", Zones.grid(new ArrayList<Zones.City>(), july).isEmpty());
        check("clock labels", Zones.clockLabel(19, 5).equals("7:05pm") && Zones.clockLabel(0, 30).equals("12:30am")
                && Zones.clockLabel(12, 0).equals("12:00pm") && Zones.clockLabel(9, 45).equals("9:45am"));
        check("hour labels", Zones.hourLabel(0).equals("12am") && Zones.hourLabel(12).equals("12pm")
                && Zones.hourLabel(13).equals("1pm") && Zones.hourLabel(23).equals("11pm"));

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}

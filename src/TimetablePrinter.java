import java.util.Comparator;
import java.util.List;

public class TimetablePrinter {
    private static final String[] DAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};

    public static void printTimetableForYear(Timetable timetable, int year) {
        List<Assignment> yearAssignments = timetable.getTimetableForYear(year);

        System.out.println("\n================ YEAR " + year + " WEEKLY TIMETABLE ================");
        if (yearAssignments.isEmpty()) {
            System.out.println("No scheduled sessions found for Year " + year + ".");
            System.out.println("(Make sure you ran Option 1 and Option 2 first.)\n");
            return;
        }

        String line = "+-------------+--------------------+--------------------+--------------------+--------------------+--------------------+";
        System.out.println(line);
        System.out.printf("| %-11s | %-18s | %-18s | %-18s | %-18s | %-18s |%n",
                "Time", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday");
        System.out.println(line);

        for (int hour = 9; hour < 17; hour++) {
            String timeLabel = String.format("%02d:00-%02d:00", hour, hour + 1);
            String[] cells = new String[5];

            for (int d = 0; d < DAYS.length; d++) {
                cells[d] = findCellContent(yearAssignments, DAYS[d], hour);
            }

            System.out.printf("| %-11s | %-18s | %-18s | %-18s | %-18s | %-18s |%n",
                    timeLabel, cells[0], cells[1], cells[2], cells[3], cells[4]);
            System.out.println(line);
        }
        System.out.println();
    }

    private static String findCellContent(List<Assignment> assignments, String day, int hour) {
        for (Assignment a : assignments) {
            TimeSlot slot = a.getTimeSlot();
            if (slot.getDay().equalsIgnoreCase(day)
                    && slot.getStartHour() <= hour
                    && hour < slot.getEndHour()) {
                String text = a.getSession().getName() + "(" + a.getRoom().getId() + ")";
                return text.length() > 18 ? text.substring(0, 18) : text;
            }
        }
        return "---";
    }

    public static void printAllScheduledSessions(Timetable timetable) {
        List<Assignment> all = timetable.getAllAssignments();

        System.out.println("\n==================== ALL SCHEDULED SESSIONS ====================");
        if (all.isEmpty()) {
            System.out.println("No scheduled sessions yet. Please run Option 1 and Option 2 first.\n");
            return;
        }

        all.sort(Comparator
                .comparingInt((Assignment a) -> getDayOrder(a.getTimeSlot().getDay()))
                .thenComparingInt(a -> a.getTimeSlot().getStartHour()));

        System.out.printf("%-12s | %-4s | %-10s | %-13s | %-8s | %-10s%n",
                "Session", "Year", "Day", "Time", "Room", "Instructor");
        System.out.println("------------------------------------------------------------------------");

        for (Assignment a : all) {
            TimeSlot slot = a.getTimeSlot();
            String timeRange = String.format("%02d:00-%02d:00", slot.getStartHour(), slot.getEndHour());
            System.out.printf("%-12s | %-4d | %-10s | %-13s | %-8s | %-10s%n",
                    a.getSession().getName(),
                    a.getSession().getYear(),
                    slot.getDay(),
                    timeRange,
                    a.getRoom().getId(),
                    a.getInstructorId());
        }
        System.out.println("------------------------------------------------------------------------");
        System.out.println("Total scheduled sessions: " + all.size() + "\n");
    }

    private static int getDayOrder(String day) {
        for (int i = 0; i < DAYS.length; i++) {
            if (DAYS[i].equalsIgnoreCase(day)) {
                return i;
            }
        }
        return 99;
    }
}
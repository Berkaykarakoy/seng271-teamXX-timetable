import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;

public class ReportGenerator {
    private static final String[] DAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
    private static final String OUTPUT_DIR = "output";

    public static void generateClassroomRequestEmail(List<Session> unscheduledSessions) {
        System.out.println("\n================ CLASSROOM REQUEST EMAIL ================");

        if (unscheduledSessions == null || unscheduledSessions.isEmpty()) {
            System.out.println("All sessions are currently scheduled. No extra classroom request is needed.");
            System.out.println("(Tip: To test this feature, remove a session via Option 6 or add a course exceeding room capacity.)");
            System.out.println("=========================================================\n");
            return;
        }

        StringBuilder email = new StringBuilder();
        email.append("To: Faculty Dean's Office / Classroom Allocation Unit\n");
        email.append("From: Software Engineering Department\n");
        email.append("Subject: Additional Classroom / Laboratory Request for Weekly Timetable\n\n");
        email.append("Dear Sir/Madam,\n\n");
        email.append("During the automatic scheduling of the Software Engineering Department courses, ");
        email.append("the following session(s) could not be assigned due to room capacity, room type, or slot constraints:\n\n");

        int index = 1;
        for (Session s : unscheduledSessions) {
            email.append(index++).append(". ")
                    .append(s.getName())
                    .append(" | Year ").append(s.getYear())
                    .append(" | Required Type: ").append(s.getRequiredRoomType())
                    .append(" | Min Capacity: ").append(s.getExpectedStudents())
                    .append(" | Duration: ").append(s.getHours()).append(" consecutive hours\n");
        }

        email.append("\nCould you please allocate suitable room(s) within working hours (Monday-Friday, 09:00-17:00) ");
        email.append("for the session(s) listed above?\n\n");
        email.append("Best regards,\n");
        email.append("Software Engineering Department Timetable Committee\n");

        System.out.println(email);
        System.out.println("=========================================================");

        ensureOutputDirectory();
        String filePath = OUTPUT_DIR + File.separator + "classroom_request_email.txt";
        if (writeTextFile(filePath, email.toString())) {
            System.out.println("[SAVED] Email draft exported to: " + filePath + "\n");
        }
    }

    public static void saveTimetableToFiles(Timetable timetable, List<Session> unscheduledSessions) {
        List<Assignment> all = timetable.getAllAssignments();
        if (all.isEmpty()) {
            System.out.println("\n[ERROR] No scheduled sessions to save. Please run Option 1 and Option 2 first.\n");
            return;
        }

        ensureOutputDirectory();

        all.sort(Comparator
                .comparingInt((Assignment a) -> getDayOrder(a.getTimeSlot().getDay()))
                .thenComparingInt(a -> a.getTimeSlot().getStartHour()));

        String txtPath = OUTPUT_DIR + File.separator + "timetable_all.txt";
        String csvPath = OUTPUT_DIR + File.separator + "timetable_all.csv";

        String txtContent = buildTextReport(timetable, all, unscheduledSessions);
        String csvContent = buildCsvReport(all);

        boolean txtOk = writeTextFile(txtPath, txtContent);
        boolean csvOk = writeTextFile(csvPath, csvContent);

        if (txtOk && csvOk) {
            System.out.println("\n--- Timetable Exported Successfully ---");
            System.out.println("Text Report : " + txtPath);
            System.out.println("CSV Export  : " + csvPath);
            System.out.println("---------------------------------------\n");
        }
    }

    private static String buildTextReport(Timetable timetable, List<Assignment> all, List<Session> unscheduled) {
        StringBuilder sb = new StringBuilder();
        sb.append("DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM\n");
        sb.append("========================================================================\n\n");

        sb.append("1. ALL SCHEDULED SESSIONS\n");
        sb.append(String.format("%-12s | %-4s | %-10s | %-13s | %-8s | %-10s%n",
                "Session", "Year", "Day", "Time", "Room", "Instructor"));
        sb.append("------------------------------------------------------------------------\n");

        for (Assignment a : all) {
            TimeSlot slot = a.getTimeSlot();
            String timeRange = String.format("%02d:00-%02d:00", slot.getStartHour(), slot.getEndHour());
            sb.append(String.format("%-12s | %-4d | %-10s | %-13s | %-8s | %-10s%n",
                    a.getSession().getName(),
                    a.getSession().getYear(),
                    slot.getDay(),
                    timeRange,
                    a.getRoom().getId(),
                    a.getInstructorId()));
        }

        sb.append("\n2. WEEKLY TIMETABLES BY YEAR GROUP\n");
        String line = "+-------------+--------------------+--------------------+--------------------+--------------------+--------------------+";

        for (int year = 1; year <= 4; year++) {
            List<Assignment> yearList = timetable.getTimetableForYear(year);
            if (yearList.isEmpty()) continue;

            sb.append("\n--- YEAR ").append(year).append(" ---\n");
            sb.append(line).append("\n");
            sb.append(String.format("| %-11s | %-18s | %-18s | %-18s | %-18s | %-18s |%n",
                    "Time", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"));
            sb.append(line).append("\n");

            for (int hour = 9; hour < 17; hour++) {
                String timeLabel = String.format("%02d:00-%02d:00", hour, hour + 1);
                String[] cells = new String[5];
                for (int d = 0; d < DAYS.length; d++) {
                    cells[d] = findCellContent(yearList, DAYS[d], hour);
                }
                sb.append(String.format("| %-11s | %-18s | %-18s | %-18s | %-18s | %-18s |%n",
                        timeLabel, cells[0], cells[1], cells[2], cells[3], cells[4]));
                sb.append(line).append("\n");
            }
        }

        sb.append("\n3. UNSCHEDULED SESSIONS SUMMARY\n");
        if (unscheduled == null || unscheduled.isEmpty()) {
            sb.append("None. All sessions scheduled successfully.\n");
        } else {
            for (Session s : unscheduled) {
                sb.append(" - ").append(s.getName())
                        .append(" (Year ").append(s.getYear())
                        .append(", ").append(s.getRequiredRoomType())
                        .append(", ").append(s.getExpectedStudents()).append(" students)\n");
            }
        }

        return sb.toString();
    }

    private static String buildCsvReport(List<Assignment> all) {
        StringBuilder sb = new StringBuilder();
        sb.append("Session,Year,Day,StartHour,EndHour,Room,Instructor\n");
        for (Assignment a : all) {
            TimeSlot slot = a.getTimeSlot();
            sb.append(a.getSession().getName()).append(",")
                    .append(a.getSession().getYear()).append(",")
                    .append(slot.getDay()).append(",")
                    .append(slot.getStartHour()).append(",")
                    .append(slot.getEndHour()).append(",")
                    .append(a.getRoom().getId()).append(",")
                    .append(a.getInstructorId()).append("\n");
        }
        return sb.toString();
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

    private static int getDayOrder(String day) {
        for (int i = 0; i < DAYS.length; i++) {
            if (DAYS[i].equalsIgnoreCase(day)) {
                return i;
            }
        }
        return 99;
    }

    private static void ensureOutputDirectory() {
        File dir = new File(OUTPUT_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private static boolean writeTextFile(String path, String content) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path))) {
            bw.write(content);
            return true;
        } catch (IOException e) {
            System.out.println("[ERROR] Could not write file: " + path);
            return false;
        }
    }
}

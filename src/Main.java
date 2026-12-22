import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        Scheduler scheduler = new Scheduler();
        int choice = -1;

        while (choice != 0) {
            printMenu();
            String line = in.nextLine().trim();
            try {
                choice = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number from the menu.");
                continue;
            }

            switch (choice) {
                case 1 -> scheduler.loadData();
                case 2 -> scheduler.generateTimetable();
                case 3 -> {
                    System.out.print("Enter year group (1-4): ");
                    String yearInput = in.nextLine().trim();
                    try {
                        int year = Integer.parseInt(yearInput);
                        if (year < 1 || year > 4) {
                            System.out.println("Please enter a year between 1 and 4.");
                        } else {
                            TimetablePrinter.printTimetableForYear(scheduler.getTimetable(), year);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid year number.");
                    }
                }
                case 4 -> TimetablePrinter.printAllScheduledSessions(scheduler.getTimetable());
                case 5 -> scheduler.printUnscheduledReport();
                case 6 -> {
                    System.out.println("\n--- Modify / Remove Assignment ---");
                    System.out.println("1. Move a session to a new time/room");
                    System.out.println("2. Remove a session from timetable");
                    System.out.print("Choose action (1-2): ");
                    String sub = in.nextLine().trim();

                    if (sub.equals("1")) {
                        System.out.print("Enter session name (e.g. SENG101-T): ");
                        String sName = in.nextLine().trim();
                        System.out.print("Enter new day (Monday-Friday): ");
                        String newDay = in.nextLine().trim();
                        System.out.print("Enter new start hour (9-16): ");
                        try {
                            int newStart = Integer.parseInt(in.nextLine().trim());
                            System.out.print("Enter new room ID (e.g. R101): ");
                            String newRoom = in.nextLine().trim();
                            scheduler.modifySessionAssignment(sName, newDay, newStart, newRoom);
                        } catch (NumberFormatException e) {
                            System.out.println("[ERROR] Invalid start hour.");
                        }
                    } else if (sub.equals("2")) {
                        System.out.print("Enter session name to remove (e.g. SENG101-T): ");
                        String sName = in.nextLine().trim();
                        scheduler.removeSessionAssignment(sName);
                    } else {
                        System.out.println("Cancelled.");
                    }
                }
                case 7 -> ReportGenerator.generateClassroomRequestEmail(scheduler.getUnscheduled());
                case 8 -> ReportGenerator.saveTimetableToFiles(scheduler.getTimetable(), scheduler.getUnscheduled());
                case 0 -> System.out.println("Goodbye!");
                default -> System.out.println("Unknown option: " + choice);
            }
        }
    }

    private static void printMenu() {
        System.out.println("==================================================");
        System.out.println("DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM");
        System.out.println("Software Engineering Department");
        System.out.println("==================================================");
        System.out.println("1. Load input data");
        System.out.println("2. Generate timetable automatically");
        System.out.println("3. View timetable by year group");
        System.out.println("4. View all scheduled sessions");
        System.out.println("5. View unscheduled sessions and warnings");
        System.out.println("6. Modify / remove an assignment");
        System.out.println("7. Generate classroom request email");
        System.out.println("8. Save timetable to file");
        System.out.println("0. Exit");
        System.out.print("Select an option: ");
    }
}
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
                case 6 -> System.out.println("Modify / remove an assignment: planned for code-v5.");
                case 7 -> System.out.println("Generate classroom request email: planned for code-v6.");
                case 8 -> System.out.println("Save timetable to file: planned for code-v6.");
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
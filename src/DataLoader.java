import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DataLoader {

    public boolean validateRecord(String line) {
        return line != null && !line.trim().isEmpty() && !line.trim().startsWith("#");
    }

    private boolean hasExactColumns(String[] parts, int expected) {
        return parts.length == expected;
    }

    public List<Course> loadCourses(String filePath) {
        List<Course> courses = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine(); // Baslik satirini atla
            int lineNum = 1;
            while ((line = br.readLine()) != null) {
                lineNum++;
                if (!validateRecord(line)) continue;

                String[] parts = line.split(",");
                if (!hasExactColumns(parts, 7)) {
                    System.out.println("[WARNING] courses.csv line " + lineNum + " skipped (invalid column count).");
                    continue;
                }
                try {
                    String code = parts[0].trim();
                    String title = parts[1].trim();
                    int year = Integer.parseInt(parts[2].trim());
                    int students = Integer.parseInt(parts[3].trim());
                    int theoryHours = Integer.parseInt(parts[4].trim());
                    int labHours = Integer.parseInt(parts[5].trim());
                    String instructorId = parts[6].trim();

                    courses.add(new Course(code, title, year, students, theoryHours, labHours, instructorId));
                } catch (NumberFormatException e) {
                    System.out.println("[WARNING] courses.csv line " + lineNum + " skipped (invalid number format).");
                }
            }
        } catch (IOException e) {
            System.out.println("[ERROR] Could not read courses file: " + filePath);
        }
        return courses;
    }

    public List<Room> loadRooms(String filePath) {
        List<Room> rooms = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine(); // Baslik satirini atla
            int lineNum = 1;
            while ((line = br.readLine()) != null) {
                lineNum++;
                if (!validateRecord(line)) continue;

                String[] parts = line.split(",");
                if (!hasExactColumns(parts, 3)) {
                    System.out.println("[WARNING] rooms.csv line " + lineNum + " skipped (invalid column count).");
                    continue;
                }
                try {
                    String id = parts[0].trim();
                    String type = parts[1].trim();
                    int capacity = Integer.parseInt(parts[2].trim());
                    rooms.add(new Room(id, type, capacity));
                } catch (NumberFormatException e) {
                    System.out.println("[WARNING] rooms.csv line " + lineNum + " skipped (invalid capacity).");
                }
            }
        } catch (IOException e) {
            System.out.println("[ERROR] Could not read rooms file: " + filePath);
        }
        return rooms;
    }

    public List<Instructor> loadInstructors(String filePath) {
        List<Instructor> instructors = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine(); // Baslik satirini atla
            int lineNum = 1;
            while ((line = br.readLine()) != null) {
                lineNum++;
                if (!validateRecord(line)) continue;

                String[] parts = line.split(",");
                if (!hasExactColumns(parts, 2)) {
                    System.out.println("[WARNING] instructors.txt line " + lineNum + " skipped (invalid column count).");
                    continue;
                }
                instructors.add(new Instructor(parts[0].trim(), parts[1].trim()));
            }
        } catch (IOException e) {
            System.out.println("[ERROR] Could not read instructors file: " + filePath);
        }
        return instructors;
    }

    public List<String> loadConstraints(String filePath, List<Instructor> instructors, List<Room> rooms) {
        List<String> fixedRequests = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine(); // Baslik satirini atla
            int lineNum = 1;
            while ((line = br.readLine()) != null) {
                lineNum++;
                if (!validateRecord(line)) continue;

                String[] parts = line.split(",");
                if (!hasExactColumns(parts, 5)) {
                    System.out.println("[WARNING] constraints.txt line " + lineNum + " skipped (invalid column count).");
                    continue;
                }
                try {
                    String type = parts[0].trim().toUpperCase();
                    String targetId = parts[1].trim();
                    String day = parts[2].trim();
                    int startHour = Integer.parseInt(parts[3].trim());
                    int endHour = Integer.parseInt(parts[4].trim());
                    TimeSlot slot = new TimeSlot(day, startHour, endHour);

                    if (type.equals("INSTRUCTOR_UNAVAILABLE")) {
                        for (Instructor ins : instructors) {
                            if (ins.getId().equalsIgnoreCase(targetId)) {
                                ins.addUnavailableSlot(slot);
                            }
                        }
                    } else if (type.equals("ROOM_UNAVAILABLE")) {
                        for (Room room : rooms) {
                            if (room.getId().equalsIgnoreCase(targetId)) {
                                room.addUnavailableSlot(slot);
                            }
                        }
                    } else if (type.equals("FIXED_TIME")) {
                        fixedRequests.add(line.trim());
                    } else if (type.equals("INSTRUCTOR_PREFERENCE")) {
                        for (Instructor ins : instructors) {
                            if (ins.getId().equalsIgnoreCase(targetId)) {
                                ins.addPreference(day);
                            }
                        }
                    } else {
                        System.out.println("[WARNING] constraints.txt line " + lineNum + " skipped (unknown type: " + type + ").");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("[WARNING] constraints.txt line " + lineNum + " skipped (invalid hour format).");
                }
            }
        } catch (IOException e) {
            System.out.println("[ERROR] Could not read constraints file: " + filePath);
        }
        return fixedRequests;
    }

    public void loadAllData(Scheduler scheduler) {
        List<Course> courses = loadCourses("data/courses.csv");
        List<Room> rooms = loadRooms("data/rooms.csv");
        List<Instructor> instructors = loadInstructors("data/instructors.txt");
        List<String> fixedRequests = loadConstraints("data/constraints.txt", instructors, rooms);

        scheduler.setLoadedData(courses, rooms, instructors, fixedRequests);
    }
}
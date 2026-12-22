import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Scheduler {
    private static final String[] DAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};

    private List<Course> courses;
    private List<Instructor> instructors;
    private List<Room> rooms;
    private List<Session> allSessions;
    private List<Session> unscheduledSessions;
    private List<String> unscheduledReasons;
    private List<String> fixedRequests;
    private Set<Session> handledSessions;
    private Timetable timetable;
    private boolean dataLoaded;

    public Scheduler() {
        this.courses = new ArrayList<>();
        this.instructors = new ArrayList<>();
        this.rooms = new ArrayList<>();
        this.allSessions = new ArrayList<>();
        this.unscheduledSessions = new ArrayList<>();
        this.unscheduledReasons = new ArrayList<>();
        this.fixedRequests = new ArrayList<>();
        this.handledSessions = new HashSet<>();
        this.timetable = new Timetable();
        this.dataLoaded = false;
    }

    public void loadData() {
        DataLoader loader = new DataLoader();
        loader.loadAllData(this);
    }

    public void setLoadedData(List<Course> courses, List<Room> rooms,
                              List<Instructor> instructors, List<String> fixedRequests) {
        this.courses = courses;
        this.rooms = rooms;
        this.instructors = instructors;
        this.fixedRequests = fixedRequests;
        this.allSessions.clear();

        for (Course c : courses) {
            this.allSessions.addAll(c.createSessions());
        }
        this.dataLoaded = true;

        System.out.println("\n--- Input Data Loaded Successfully ---");
        System.out.println("Courses loaded     : " + this.courses.size());
        System.out.println("Sessions generated : " + this.allSessions.size());
        System.out.println("Rooms loaded       : " + this.rooms.size());
        System.out.println("Instructors loaded : " + this.instructors.size());
        System.out.println("Fixed requests     : " + this.fixedRequests.size());
        System.out.println("--------------------------------------\n");
    }

    public void generateTimetable() {
        if (!dataLoaded) {
            System.out.println("[ERROR] Please load input data first (Option 1).");
            return;
        }

        this.timetable = new Timetable();
        this.unscheduledSessions.clear();
        this.unscheduledReasons.clear();
        this.handledSessions.clear();

        scheduleFixedRequests();
        scheduleRemainingSessions();

        int scheduledCount = timetable.getAllAssignments().size();
        System.out.println("\n=== Timetable Generation Completed ===");
        System.out.println("Scheduled sessions   : " + scheduledCount + " / " + allSessions.size());
        System.out.println("Unscheduled sessions : " + unscheduledSessions.size());
        System.out.println("======================================\n");
    }

    public void scheduleFixedRequests() {
        for (String req : fixedRequests) {
            String[] parts = req.split(",");
            if (parts.length != 5) continue;

            String courseCode = parts[1].trim();
            String day = parts[2].trim();
            int startHour = Integer.parseInt(parts[3].trim());
            int endHour = Integer.parseInt(parts[4].trim());
            int duration = endHour - startHour;

            Session target = findMatchingSessionForFixed(courseCode, duration);
            if (target == null) {
                System.out.println("[WARNING] No matching session found for fixed request: " + req);
                continue;
            }

            handledSessions.add(target);
            TimeSlot fixedSlot = new TimeSlot(day, startHour, endHour);
            String instructorId = getInstructorIdForCourse(target.getCourseCode());
            Instructor instructor = findInstructorById(instructorId);

            if (!fixedSlot.isWithinWorkingHours()
                    || (instructor != null && !instructor.isAvailable(fixedSlot))
                    || !timetable.isInstructorFree(instructorId, fixedSlot)
                    || !timetable.isYearGroupFree(target.getYear(), fixedSlot)) {
                recordUnscheduled(target, "CONSTRAINT (HC-08 fixed-time conflict)");
                continue;
            }

            Room suitableRoom = findAvailableRoom(target, fixedSlot);
            if (suitableRoom != null && timetable.assign(target, fixedSlot, suitableRoom, instructorId)) {
                System.out.println("[FIXED] " + target.getName() + " -> " + fixedSlot + " in " + suitableRoom.getId());
            } else {
                recordUnscheduled(target, "NO ROOM (HC-08 no suitable room at fixed time)");
            }
        }
    }

    public void scheduleRemainingSessions() {
        for (Session session : allSessions) {
            if (handledSessions.contains(session)) continue;

            if (!hasAnySuitableRoom(session)) {
                recordUnscheduled(session, "NO ROOM (capacity or room type mismatch)");
                continue;
            }

            String instructorId = getInstructorIdForCourse(session.getCourseCode());
            Instructor instructor = findInstructorById(instructorId);

            TimeSlot bestSlot = null;
            Room bestRoom = null;
            int bestScore = -1;

            for (String day : DAYS) {
                for (int startHour = 9; startHour <= 17 - session.getHours(); startHour++) {
                    TimeSlot candidateSlot = new TimeSlot(day, startHour, startHour + session.getHours());

                    if (!candidateSlot.isWithinWorkingHours()) continue;
                    if (instructor != null && !instructor.isAvailable(candidateSlot)) continue;
                    if (!timetable.isInstructorFree(instructorId, candidateSlot)) continue;
                    if (!timetable.isYearGroupFree(session.getYear(), candidateSlot)) continue;

                    Room room = findAvailableRoom(session, candidateSlot);
                    if (room != null) {
                        int score = evaluateSoftConstraints(session, candidateSlot);
                        if (score > bestScore) {
                            bestScore = score;
                            bestSlot = candidateSlot;
                            bestRoom = room;
                        }
                    }
                }
            }

            if (bestSlot != null && bestRoom != null
                    && timetable.assign(session, bestSlot, bestRoom, instructorId)) {
                // Yerleştirildi
            } else {
                recordUnscheduled(session, "CONSTRAINT (no conflict-free slot/room available)");
            }
        }
    }

    private Room findAvailableRoom(Session session, TimeSlot slot) {
        for (Room room : rooms) {
            if (room.isSuitableFor(session)
                    && room.isAvailable(slot)
                    && timetable.isRoomFree(room, slot)) {
                return room;
            }
        }
        return null;
    }

    private boolean hasAnySuitableRoom(Session session) {
        for (Room room : rooms) {
            if (room.isSuitableFor(session)) {
                return true;
            }
        }
        return false;
    }

    private Session findMatchingSessionForFixed(String courseCode, int duration) {
        for (Session s : allSessions) {
            if (!handledSessions.contains(s)
                    && s.getCourseCode().equalsIgnoreCase(courseCode)
                    && s.getHours() == duration) {
                return s;
            }
        }
        for (Session s : allSessions) {
            if (!handledSessions.contains(s)
                    && s.getCourseCode().equalsIgnoreCase(courseCode)) {
                return s;
            }
        }
        return null;
    }

    private String getInstructorIdForCourse(String courseCode) {
        for (Course c : courses) {
            if (c.getCode().equalsIgnoreCase(courseCode)) {
                return c.getInstructorId();
            }
        }
        return "";
    }

    private Instructor findInstructorById(String instructorId) {
        for (Instructor ins : instructors) {
            if (ins.getId().equalsIgnoreCase(instructorId)) {
                return ins;
            }
        }
        return null;
    }

    private void recordUnscheduled(Session session, String reason) {
        unscheduledSessions.add(session);
        unscheduledReasons.add(session.getName() + " -> " + reason);
    }

    public void printUnscheduledReport() {
        System.out.println("\n--- Unscheduled Sessions Report ---");
        if (unscheduledReasons.isEmpty()) {
            System.out.println("All sessions have been scheduled without conflicts.");
        } else {
            for (String item : unscheduledReasons) {
                System.out.println(" - " + item);
            }
        }
        System.out.println("-----------------------------------\n");
    }

    public int evaluateSoftConstraints(Session session, TimeSlot slot) {
        int score = 0;
        String instructorId = getInstructorIdForCourse(session.getCourseCode());
        Instructor instructor = findInstructorById(instructorId);

        if (instructor != null && instructor.prefers(slot)) {
            score += 10; // Hoca tercihine uyan saat
        }
        if (slot.getStartHour() >= 10 && slot.getEndHour() <= 16) {
            score += 2; // Aşırı erken/geç olmayan dengeli saat
        }
        return score;
    }
    public Timetable getTimetable() { return timetable; }
    public List<Session> getUnscheduled() { return unscheduledSessions; }

    public boolean modifySessionAssignment(String sessionName, String newDay, int newStartHour, String newRoomId) {
        Assignment current = null;
        for (Assignment a : timetable.getAllAssignments()) {
            if (a.getSession().getName().equalsIgnoreCase(sessionName)) {
                current = a;
                break;
            }
        }
        if (current == null) {
            System.out.println("[ERROR] Scheduled session not found: " + sessionName);
            return false;
        }

        Session session = current.getSession();
        Room targetRoom = null;
        for (Room r : rooms) {
            if (r.getId().equalsIgnoreCase(newRoomId)) {
                targetRoom = r;
                break;
            }
        }
        if (targetRoom == null) {
            System.out.println("[ERROR] Room not found: " + newRoomId);
            return false;
        }

        TimeSlot newSlot = new TimeSlot(newDay, newStartHour, newStartHour + session.getHours());
        if (!newSlot.isWithinWorkingHours()) {
            System.out.println("[CONFLICT] HC-04 violation: Outside working hours (Mon-Fri 09:00-17:00).");
            return false;
        }
        if (!targetRoom.isSuitableFor(session)) {
            System.out.println("[CONFLICT] HC-05/HC-06 violation: Room capacity or type mismatch.");
            return false;
        }
        if (!targetRoom.isAvailable(newSlot)) {
            System.out.println("[CONFLICT] HC-09 violation: Room is unavailable at " + newSlot);
            return false;
        }

        Instructor instructor = findInstructorById(current.getInstructorId());
        if (instructor != null && !instructor.isAvailable(newSlot)) {
            System.out.println("[CONFLICT] HC-07 violation: Instructor is unavailable at " + newSlot);
            return false;
        }

        boolean updated = timetable.modifyAssignment(session, newSlot, targetRoom);
        if (updated) {
            System.out.println("[SUCCESS] " + session.getName() + " moved to " + newSlot + " in " + targetRoom.getId());
        } else {
            System.out.println("[CONFLICT] HC-01/HC-02/HC-03 violation: Instructor, room, or year group conflict.");
        }
        return updated;
    }

    public boolean removeSessionAssignment(String sessionName) {
        for (Assignment a : timetable.getAllAssignments()) {
            if (a.getSession().getName().equalsIgnoreCase(sessionName)) {
                timetable.remove(a.getSession());
                recordUnscheduled(a.getSession(), "MANUALLY REMOVED");
                System.out.println("[SUCCESS] " + sessionName + " removed from timetable.");
                return true;
            }
        }
        System.out.println("[ERROR] Scheduled session not found: " + sessionName);
        return false;
    }
}
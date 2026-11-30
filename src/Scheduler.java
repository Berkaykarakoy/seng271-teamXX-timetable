import java.util.ArrayList;
import java.util.List;

public class Scheduler {
    private List<Course> courses;
    private List<Instructor> instructors;
    private List<Room> rooms;
    private List<Session> allSessions;
    private List<Session> unscheduledSessions;
    private List<String> fixedRequests;
    private Timetable timetable;
    private boolean dataLoaded;

    public Scheduler() {
        this.courses = new ArrayList<>();
        this.instructors = new ArrayList<>();
        this.rooms = new ArrayList<>();
        this.allSessions = new ArrayList<>();
        this.unscheduledSessions = new ArrayList<>();
        this.fixedRequests = new ArrayList<>();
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

    public boolean isDataLoaded() { return dataLoaded; }
    public List<Course> getCourses() { return courses; }
    public List<Room> getRooms() { return rooms; }
    public List<Instructor> getInstructors() { return instructors; }
    public List<Session> getAllSessions() { return allSessions; }
    public List<Session> getUnscheduled() { return unscheduledSessions; }

    public void generateTimetable() {}
    public void scheduleFixedRequests() {}
    public void scheduleRemainingSessions() {}
    public void evaluateSoftConstraints(Session session, TimeSlot slot) {}
    public void printUnscheduledReport() {}
}
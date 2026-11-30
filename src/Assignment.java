public class Assignment {
    private Session session;
    private TimeSlot timeSlot;
    private Room room;
    private String instructorId;

    public Assignment(Session session, TimeSlot timeSlot, Room room) {
        this(session, timeSlot, room, "");
    }

    public Assignment(Session session, TimeSlot timeSlot, Room room, String instructorId) {
        this.session = session;
        this.timeSlot = timeSlot;
        this.room = room;
        this.instructorId = instructorId;
    }

    public Session getSession() { return session; }
    public TimeSlot getTimeSlot() { return timeSlot; }
    public Room getRoom() { return room; }
    public String getInstructorId() { return instructorId; }
}
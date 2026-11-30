import java.util.ArrayList;
import java.util.List;

public class Timetable {
    private List<Assignment> assignments;

    public Timetable() {
        this.assignments = new ArrayList<>();
    }

    public boolean isInstructorFree(String instructorId, TimeSlot slot) {
        for (Assignment a : assignments) {
            if (a.getInstructorId().equalsIgnoreCase(instructorId)
                    && a.getTimeSlot().overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    public boolean isRoomFree(Room room, TimeSlot slot) {
        for (Assignment a : assignments) {
            if (a.getRoom().getId().equalsIgnoreCase(room.getId())
                    && a.getTimeSlot().overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    public boolean isYearGroupFree(int year, TimeSlot slot) {
        for (Assignment a : assignments) {
            if (a.getSession().getYear() == year
                    && a.getTimeSlot().overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    public boolean isSlotFree(TimeSlot slot, Room room) {
        return isRoomFree(room, slot);
    }

    public boolean assign(Session session, TimeSlot slot, Room room) {
        return assign(session, slot, room, "");
    }

    public boolean assign(Session session, TimeSlot slot, Room room, String instructorId) {
        if (!slot.isWithinWorkingHours()) return false;
        if (!isInstructorFree(instructorId, slot)) return false;
        if (!isRoomFree(room, slot)) return false;
        if (!isYearGroupFree(session.getYear(), slot)) return false;

        assignments.add(new Assignment(session, slot, room, instructorId));
        return true;
    }

    public boolean remove(Session session) {
        return assignments.removeIf(a -> a.getSession().equals(session));
    }

    public boolean modifyAssignment(Session session, TimeSlot newSlot, Room newRoom) {
        Assignment existing = null;
        for (Assignment a : assignments) {
            if (a.getSession().equals(session)) {
                existing = a;
                break;
            }
        }
        if (existing == null) return false;

        assignments.remove(existing);
        if (assign(session, newSlot, newRoom, existing.getInstructorId())) {
            return true;
        }
        assignments.add(existing);
        return false;
    }

    public List<Assignment> getAllAssignments() {
        return new ArrayList<>(assignments);
    }

    public List<Assignment> getTimetableForYear(int year) {
        List<Assignment> result = new ArrayList<>();
        for (Assignment a : assignments) {
            if (a.getSession().getYear() == year) {
                result.add(a);
            }
        }
        return result;
    }
}
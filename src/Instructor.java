import java.util.ArrayList;
import java.util.List;

public class Instructor {
    private String id;
    private String name;
    private List<TimeSlot> unavailableSlots;
    private List<String> preferences;

    public Instructor(String id, String name) {
        this.id = id;
        this.name = name;
        this.unavailableSlots = new ArrayList<>();
        this.preferences = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public boolean isAvailable(TimeSlot slot) {
        for (TimeSlot unavailable : unavailableSlots) {
            if (unavailable.overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }
    public void addPreference(String preference) {
        this.preferences.add(preference.toUpperCase());
    }

    public boolean prefers(TimeSlot slot) {
        if (preferences.isEmpty()) return false;
        for (String pref : preferences) {
            if (pref.equals("MORNING") && slot.getStartHour() < 12) {
                return true;
            }
            if (pref.equals("AFTERNOON") && slot.getStartHour() >= 12) {
                return true;
            }
            if (pref.equalsIgnoreCase(slot.getDay())) {
                return true;
            }
        }
        return false;
    }

    public void addUnavailableSlot(TimeSlot slot) {
        this.unavailableSlots.add(slot);
    }

    public List<TimeSlot> getUnavailableSlots() {
        return unavailableSlots;
    }
}

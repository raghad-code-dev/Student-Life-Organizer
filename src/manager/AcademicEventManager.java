
package manager;

import model.AcademicEvent;
import java.util.ArrayList;

public class AcademicEventManager {

    private ArrayList<AcademicEvent> events = new ArrayList<>();

    // Add a new academic event
    public void addEvent(AcademicEvent event) {
        events.add(event);
    }

    // Get all academic events
    public ArrayList<AcademicEvent> getAllEvents() {
        return events;
    }

    // Find an event by ID
    public AcademicEvent findEventById(int id) {
        for (AcademicEvent event : events) {
            if (event.getId() == id) {
                return event;
            }
        }
        return null;
    }

    // Update an academic event
    public boolean updateEvent(int id, String title, String type,
            String date, String time, String description) {

        AcademicEvent event = findEventById(id);

        if (event != null) {
            event.setTitle(title);
            event.setType(type);
            event.setDate(date);
            event.setTime(time);
            event.setDescription(description);
            return true;
        }

        return false;
    }

    // Delete an academic event
    public boolean deleteEvent(int id) {
        AcademicEvent event = findEventById(id);

        if (event != null) {
            events.remove(event);
            return true;
        }

        return false;
    }
}

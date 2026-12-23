
package manager;

import model.Task;
import model.AcademicEvent;
import java.util.ArrayList;
import java.time.LocalDate;

public class DashboardManager {

    private TaskManager taskManager;
    private AcademicEventManager eventManager;

    public DashboardManager(TaskManager taskManager,
            AcademicEventManager eventManager) {
        this.taskManager = taskManager;
        this.eventManager = eventManager;
    }

    // Get total number of tasks
    public int getTotalTasks() {
        return taskManager.getAllTasks().size();
    }

    // Get completed tasks count
    public int getCompletedTasks() {
        int count = 0;

        for (Task task : taskManager.getAllTasks()) {
            if (task.isCompleted()) {
                count++;
            }
        }

        return count;
    }

    // Get pending tasks count
    public int getPendingTasks() {
        return getTotalTasks() - getCompletedTasks();
    }

    // Get upcoming academic events
    public ArrayList<AcademicEvent> getUpcomingEvents() {
        ArrayList<AcademicEvent> upcomingEvents = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (AcademicEvent event : eventManager.getAllEvents()) {
            LocalDate eventDate = LocalDate.parse(event.getDate());

            if (!eventDate.isBefore(today)) {
                upcomingEvents.add(event);
            }
        }

        upcomingEvents.sort((first, second) -> first.getDate().compareTo(second.getDate()));

        return upcomingEvents;
    }
}

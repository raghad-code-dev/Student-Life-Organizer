
package manager;

import model.Task;
import java.util.ArrayList;

public class TaskManager {

    private ArrayList<Task> tasks = new ArrayList<>();

    // Add a new task
    public void addTask(Task task) {
        tasks.add(task);
    }

    // Get all tasks
    public ArrayList<Task> getAllTasks() {
        return tasks;
    }

    // Find a task by ID
    public Task findTaskById(int id) {
        for (Task task : tasks) {
            if (task.getId() == id) {
                return task;
            }
        }
        return null;
    }

    // Edit a task
    public boolean updateTask(int id, String title,
            String description, String dueDate) {

        Task task = findTaskById(id);

        if (task != null) {
            task.setTitle(title);
            task.setDescription(description);
            task.setDueDate(dueDate);
            return true;
        }

        return false;
    }

    // Delete a task
    public boolean deleteTask(int id) {
        Task task = findTaskById(id);

        if (task != null) {
            tasks.remove(task);
            return true;
        }

        return false;
    }

    // Update task completion status
    public boolean updateTaskStatus(int id, boolean completed) {
        Task task = findTaskById(id);

        if (task != null) {
            task.setCompleted(completed);
            return true;
        }

        return false;
    }
}

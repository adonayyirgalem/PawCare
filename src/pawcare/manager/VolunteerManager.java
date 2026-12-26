package pawcare.manager;

import pawcare.db.DatabaseManager;
import pawcare.model.ShelterTask;
import pawcare.model.Volunteer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

/**
 * Coordinates volunteers and their shelter tasks, persisting changes to SQLite.
 *
 * <p>Maintains volunteers in an ID-keyed map and tasks in an ordered list, validating
 * volunteer references when tasks are added or reassigned.
 */
public class VolunteerManager {
    private final HashMap<String, Volunteer> volunteers = new HashMap<>();
    private final ArrayList<ShelterTask> tasks = new ArrayList<>();

    /** Rebuilds the volunteer and task collections from the SQLite database. */
    public void loadFromDatabase() {
        volunteers.clear();
        tasks.clear();
        for (Volunteer v : DatabaseManager.loadAllVolunteers()) {
            volunteers.put(v.getVolunteerId(), v);
        }
        tasks.addAll(DatabaseManager.loadAllTasks());
    }

    /**
     * Generates the next volunteer ID ({@code VOL-000001}, ...) from the maximum
     * numeric value of existing IDs, tolerating legacy non-prefixed IDs.
     */
    public String generateNextVolunteerId() {
        return nextFormattedId("VOL", volunteers.keySet());
    }

    /**
     * Generates the next task ID ({@code TSK-000001}, ...) from the maximum
     * numeric value of existing IDs, tolerating legacy non-prefixed IDs.
     */
    public String generateNextTaskId() {
        List<String> ids = new ArrayList<>();
        for (ShelterTask task : tasks) {
            ids.add(task.getTaskId());
        }
        return nextFormattedId("TSK", ids);
    }

    /** Extracts trailing digits from a legacy ID, returning 0 when none are present. */
    private static int trailingNumber(String id) {
        if (id == null) {
            return 0;
        }
        String text = id.trim();
        int end = text.length();
        while (end > 0 && text.charAt(end - 1) >= '0'
                && text.charAt(end - 1) <= '9') {
            end--;
        }
        if (end == text.length()) {
            return 0;
        }
        try {
            return Integer.parseInt(text.substring(end));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Returns the next unused prefixed ID based on max(existing numeric values) + 1. */
    private static String nextFormattedId(String prefix, Collection<String> existingIds) {
        int next = 1;
        for (String id : existingIds) {
            int value = trailingNumber(id);
            if (value >= next) {
                next = value + 1;
            }
        }
        String candidate;
        do {
            candidate = String.format("%s-%06d", prefix, next++);
        } while (existingIds.contains(candidate));
        return candidate;
    }

    /** Registers a new volunteer with a unique, non-blank ID and persists it. */
    public boolean registerVolunteer(Volunteer volunteer) {
        if (volunteer == null || volunteer.getVolunteerId() == null
                || volunteer.getVolunteerId().isBlank()) {
            return false;
        }
        if (volunteers.containsKey(volunteer.getVolunteerId())) {
            return false;
        }
        volunteers.put(volunteer.getVolunteerId(), volunteer);
        DatabaseManager.saveVolunteer(volunteer);
        return true;
    }

    /** Finds a volunteer by ID, or {@code null} if absent. */
    public Volunteer findVolunteerById(String volunteerId) {
        return volunteers.get(volunteerId);
    }

    /** Removes a volunteer from memory and the database by ID. */
    public boolean removeVolunteer(String volunteerId) {
        boolean removed = volunteers.remove(volunteerId) != null;
        if (removed) {
            DatabaseManager.deleteVolunteer(volunteerId);
        }
        return removed;
    }

    /** Returns a copy of all registered volunteers. */
    public ArrayList<Volunteer> getAllVolunteers() {
        return new ArrayList<>(volunteers.values());
    }

    /** Adds a new task with a unique ID and a valid volunteer reference, then persists it. */
    public boolean addTask(ShelterTask task) {
        if (task == null || findTaskById(task.getTaskId()) != null) {
            return false;
        }
        if (task.getVolunteerId() != null && !task.getVolunteerId().isBlank()
                && !volunteers.containsKey(task.getVolunteerId())) {
            return false;
        }
        tasks.add(task);
        DatabaseManager.saveTask(task);
        return true;
    }

    /** Finds a task by ID, or {@code null} if absent. */
    public ShelterTask findTaskById(String taskId) {
        for (ShelterTask task : tasks) {
            if (task.getTaskId().equals(taskId)) {
                return task;
            }
        }
        return null;
    }

    /** Reassigns an existing task to a registered volunteer and persists it. */
    public boolean assignTask(String taskId, String volunteerId) {
        ShelterTask task = findTaskById(taskId);
        if (task == null || !volunteers.containsKey(volunteerId)) {
            return false;
        }
        task.setVolunteerId(volunteerId);
        DatabaseManager.saveTask(task);
        return true;
    }

    /** Marks a pending task complete and persists the change. */
    public boolean completeTask(String taskId) {
        ShelterTask task = findTaskById(taskId);
        if (task == null || task.isCompleted()) {
            return false;
        }
        task.markCompleted();
        DatabaseManager.saveTask(task);
        return true;
    }

    /** Returns a copy of all shelter tasks. */
    public ArrayList<ShelterTask> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    /** Returns all tasks assigned to the given volunteer ID. */
    public ArrayList<ShelterTask> getTasksByVolunteer(String volunteerId) {
        ArrayList<ShelterTask> result = new ArrayList<>();
        for (ShelterTask task : tasks) {
            if (volunteerId != null && volunteerId.equals(task.getVolunteerId())) {
                result.add(task);
            }
        }
        return result;
    }

    /** Returns all tasks that are not yet completed. */
    public ArrayList<ShelterTask> getPendingTasks() {
        ArrayList<ShelterTask> pending = new ArrayList<>();
        for (ShelterTask task : tasks) {
            if (!task.isCompleted()) {
                pending.add(task);
            }
        }
        return pending;
    }

    /** Alias for {@link #completeTask(String)} used by the task panel. */
    public boolean markTaskCompleted(String taskId) {
        return completeTask(taskId);
    }
}
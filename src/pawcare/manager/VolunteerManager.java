package pawcare.manager;

import pawcare.db.DatabaseManager;
import pawcare.model.ShelterTask;
import pawcare.model.Volunteer;

import java.util.ArrayList;
import java.util.HashMap;

public class VolunteerManager {
    private final HashMap<String, Volunteer> volunteers = new HashMap<>();
    private final ArrayList<ShelterTask> tasks = new ArrayList<>();

    public void loadFromDatabase() {
        volunteers.clear();
        tasks.clear();
        for (Volunteer v : DatabaseManager.loadAllVolunteers()) {
            volunteers.put(v.getVolunteerId(), v);
        }
        tasks.addAll(DatabaseManager.loadAllTasks());
    }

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

    public Volunteer findVolunteerById(String volunteerId) {
        return volunteers.get(volunteerId);
    }

    public boolean removeVolunteer(String volunteerId) {
        boolean removed = volunteers.remove(volunteerId) != null;
        if (removed) {
            DatabaseManager.deleteVolunteer(volunteerId);
        }
        return removed;
    }

    public ArrayList<Volunteer> getAllVolunteers() {
        return new ArrayList<>(volunteers.values());
    }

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

    public ShelterTask findTaskById(String taskId) {
        for (ShelterTask task : tasks) {
            if (task.getTaskId().equals(taskId)) {
                return task;
            }
        }
        return null;
    }

    public boolean assignTask(String taskId, String volunteerId) {
        ShelterTask task = findTaskById(taskId);
        if (task == null || !volunteers.containsKey(volunteerId)) {
            return false;
        }
        task.setVolunteerId(volunteerId);
        DatabaseManager.saveTask(task);
        return true;
    }

    public boolean completeTask(String taskId) {
        ShelterTask task = findTaskById(taskId);
        if (task == null || task.isCompleted()) {
            return false;
        }
        task.markCompleted();
        DatabaseManager.saveTask(task);
        return true;
    }

    public ArrayList<ShelterTask> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public ArrayList<ShelterTask> getTasksByVolunteer(String volunteerId) {
        ArrayList<ShelterTask> result = new ArrayList<>();
        for (ShelterTask task : tasks) {
            if (volunteerId != null && volunteerId.equals(task.getVolunteerId())) {
                result.add(task);
            }
        }
        return result;
    }

    public ArrayList<ShelterTask> getPendingTasks() {
        ArrayList<ShelterTask> pending = new ArrayList<>();
        for (ShelterTask task : tasks) {
            if (!task.isCompleted()) {
                pending.add(task);
            }
        }
        return pending;
    }

    public void markTaskCompleted(String taskId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'markTaskCompleted'");
    }
}
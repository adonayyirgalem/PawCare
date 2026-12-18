package pawcare.model;
import java.time.LocalDate;

public class AdoptionApplication {

    public enum Status {
        PENDING, APPROVED, REJECTED
    }

    private String applicationId;
    private Adopter adopter;
    private Animal animal;
    private LocalDate applicationDate;
    private Status status;

    public AdoptionApplication(String applicationId,
                               Adopter adopter,
                               Animal animal) {
        this.applicationId = applicationId;
        this.adopter = adopter;
        this.animal = animal;
        this.applicationDate = LocalDate.now();
        this.status = Status.PENDING;
    }

    public AdoptionApplication(String applicationId,
                               Adopter adopter,
                               Animal animal,
                               LocalDate applicationDate,
                               Status status) {
        if (applicationId == null || applicationId.trim().isEmpty()) {
            throw new IllegalArgumentException("Application ID cannot be null or empty.");
        }
        if (adopter == null || animal == null) {
            throw new IllegalArgumentException("Adopter and animal cannot be null.");
        }
        if (applicationDate == null || status == null) {
            throw new IllegalArgumentException("Application date and status cannot be null.");
        }
        this.applicationId = applicationId;
        this.adopter = adopter;
        this.animal = animal;
        this.applicationDate = applicationDate;
        this.status = status;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public Adopter getAdopter() {
        return adopter;
    }

    public Animal getAnimal() {
        return animal;
    }

    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void approveApplication() {
        if (this.status != Status.PENDING) {
            return;
        }

        if (animal instanceof Adoptable) {
            Adoptable adoptableAnimal = (Adoptable) animal;
            if (!adoptableAnimal.isAvailableForAdoption()) {
                this.status = Status.REJECTED;
                return;
            }
            adoptableAnimal.setAvailableForAdoption(false);
            this.status = Status.APPROVED;
        }
    }

    public void rejectApplication() {
        if (this.status != Status.PENDING) {
            return;
        }
        this.status = Status.REJECTED;
    }

    @Override
    public String toString() {
        return "Application ID: " + applicationId +
               "\nAdopter: " + adopter.getName() +
               "\nAnimal: " + animal.getName() +
               "\nApplication Date: " + applicationDate +
               "\nStatus: " + status;
    }
}
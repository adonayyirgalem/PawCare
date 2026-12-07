package pawcare.model;
public interface Adoptable {

    boolean isAvailableForAdoption();

    void setAvailableForAdoption(boolean available);

    void displayAdoptionStatus();
}

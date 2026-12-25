package pawcare.model;

/** Contract for animals that can be offered for adoption and have their availability toggled. */
public interface Adoptable {

    boolean isAvailableForAdoption();

    void setAvailableForAdoption(boolean available);

    void displayAdoptionStatus();
}

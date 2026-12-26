
package pawcare.model;

/**
 * A rescued dog; extends {@link Animal} with training status and implements {@link Adoptable}.
 * The {@code age} constructor parameter is expressed in total months.
 */
public class Dog extends Animal implements Adoptable {
    private boolean trained;
    private boolean availableForAdoption;

    public Dog(int id, String name, int age, String breed,
               String healthStatus, String gender, String rescueLocation,
               boolean trained, boolean availableForAdoption) {

        super(id, name, age, breed, healthStatus, gender, rescueLocation);
        this.trained = trained;
        this.availableForAdoption = availableForAdoption;
    }

    public boolean isTrained() {
        return trained;
    }

    public void setTrained(boolean trained) {
        this.trained = trained;
    }

    @Override
    public String displayInfo() {
        return super.displayInfo() + " | Trained: " + (trained ? "Yes" : "No");
    }

    @Override
    public void makeSound() {
        System.out.println("Dog barks: Woof! Woof!");
    }

    @Override
    public void eat() {
        System.out.println(getName() + " is eating dog food.");
    }

    @Override
    public boolean isAvailableForAdoption() {
        return availableForAdoption;
    }

    @Override
    public void setAvailableForAdoption(boolean available) {
        availableForAdoption = available;
    }

    @Override
    public void displayAdoptionStatus() {
        System.out.println(
            isAvailableForAdoption()
            ? "Available for adoption"
            : "Not available for adoption"
        );
    }
}

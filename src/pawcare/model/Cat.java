
package pawcare.model;

/**
 * A rescued cat; extends {@link Animal} with indoor/outdoor status and implements {@link Adoptable}.
 * The {@code age} constructor parameter is expressed in total months.
 */
public class Cat extends Animal implements Adoptable {
    private boolean indoor;
    private boolean availableForAdoption;

    public Cat(int id, String name, int age, String breed,
               String healthStatus, String gender, String rescueLocation,
               boolean indoor, boolean availableForAdoption) {

        super(id, name, age, breed, healthStatus, gender, rescueLocation);
        this.indoor = indoor;
        this.availableForAdoption = availableForAdoption;
    }

    public boolean isIndoor() {
        return indoor;
    }

    public void setIndoor(boolean indoor) {
        this.indoor = indoor;
    }

    @Override
    public String displayInfo() {
        return super.displayInfo() + " | Indoor: " + (indoor ? "Yes" : "No");
    }

    @Override
    public void makeSound() {
        System.out.println("Cat meows: Meow! Meow!");
    }

    @Override
    public void eat() {
        System.out.println(getName() + " is eating cat food.");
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

package pawcare.model;

/** Value object describing a prospective adopter and their species/age preferences. */
public class Adopter {

    private String adopterId;
    private String name;
    private String email;
    private String phoneNumber;
    private String address;

    // Adoption preferences used for animal matching
    private String preferredSpecies;
    private int preferredAgeMax;

    public Adopter(String adopterId, String name, String email,
                   String phoneNumber, String address) {

        this.adopterId = adopterId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.address = address;

        // Default preferences
        this.preferredSpecies = "Any";
        this.preferredAgeMax = Integer.MAX_VALUE;
    }

    public String getAdopterId() {
        return adopterId;
    }

    public void setAdopterId(String adopterId) {
        this.adopterId = adopterId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPreferredSpecies() {
        return preferredSpecies;
    }

    public void setPreferredSpecies(String preferredSpecies) {
        this.preferredSpecies = preferredSpecies;
    }

    public int getPreferredAgeMax() {
        return preferredAgeMax;
    }

    /** Sets the maximum acceptable animal age; {@code Integer.MAX_VALUE} means no age limit. */
    public void setPreferredAgeMax(int preferredAgeMax) {
        if (preferredAgeMax < 0) {
            throw new IllegalArgumentException(
                "Preferred maximum age cannot be negative."
            );
        }
        this.preferredAgeMax = preferredAgeMax;
    }

    @Override
    public String toString() {
        return "Adopter{" +
                "adopterId='" + adopterId + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", address='" + address + '\'' +
                ", preferredSpecies='" + preferredSpecies + '\'' +
                ", preferredAgeMax=" +
                (preferredAgeMax == Integer.MAX_VALUE
                    ? "Any" : preferredAgeMax) +
                '}';
    }
}

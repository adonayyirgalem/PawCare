package pawcare.model;

/** Value object describing a shelter volunteer and their contact, skills, and availability details. */
public class Volunteer {

    private String volunteerId;
    private String name;
    private String phone;
    private String skills;
    private String availability;

    public Volunteer(String volunteerId, String name,
                     String phone, String skills,
                     String availability) {

        this.volunteerId = volunteerId;
        this.name = name;
        this.phone = validatePhone(phone);
        this.skills = skills;
        this.availability = availability;
    }

    private static String validatePhone(String phone) {
        if (phone == null || !phone.trim().matches("\\d{10}")) {
            throw new IllegalArgumentException(
                    "Phone number must be exactly 10 digits (e.g., 0911223344).");
        }
        return phone.trim();
    }

    public String getVolunteerId() {
        return volunteerId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    /** Validates and sets a 10-digit phone number. */
    public void setPhone(String phone) {
        this.phone = validatePhone(phone);
    }

    public String getSkills() {
        return skills;
    }

    public String getAvailability() {
        return availability;
    }

    public void displayInfo() {

        System.out.println("Volunteer ID: " + volunteerId);
        System.out.println("Name: " + name);
        System.out.println("Phone: " + phone);
        System.out.println("Skills: " + skills);
        System.out.println("Availability: " + availability);
    }

    @Override
    public String toString() {

        return "Volunteer ID: " + volunteerId +
               "\nName: " + name +
               "\nPhone: " + phone +
               "\nSkills: " + skills +
               "\nAvailability: " + availability;
    }

    
}
package model;

/**
 * Represents a staff member who operates the parcel system.
 */
public class Staff extends Person {
    private String password;

    public Staff(String staffId, String name, String phoneNumber, String password) {
        super(staffId, name, phoneNumber);
        this.password = password;
    }

    /**
     * Checks whether the supplied password matches this account.
     */
    public boolean login(String password) {
        return password != null && this.password.equals(password);
    }

    /**
     * Logs the staff member out.
     */
    public void logout() {
        System.out.println("Staff logged out: " + id + " (" + name + ")");
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}

package model;

// Represents one laundry customer.
public class Customer {
    private String id;
    private String name;
    private String contact;

    public Customer(String id, String name, String contact) {
        this.id = id;
        this.name = name;
        this.contact = contact;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getContact() { return contact; }

    public void setName(String name) { this.name = name; }
    public void setContact(String contact) { this.contact = contact; }

    // This text is shown inside the JComboBox
    public String toString() {
        return id + " - " + name;
    }
}

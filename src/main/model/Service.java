package model;

// Represents a laundry service type, like "Wash and Fold", with a price per kilo.
public class Service {
    private String id;
    private String name;
    private double ratePerKg;

    public Service(String id, String name, double ratePerKg) {
        this.id = id;
        this.name = name;
        this.ratePerKg = ratePerKg;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getRatePerKg() { return ratePerKg; }

    public void setName(String name) { this.name = name; }
    public void setRatePerKg(double ratePerKg) { this.ratePerKg = ratePerKg; }

    public String toString() {
        return name + " (PHP " + ratePerKg + "/kg)";
    }
}

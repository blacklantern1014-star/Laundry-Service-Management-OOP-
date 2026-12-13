package model;
public class Service{
    private String name;
    private double ratePerKg;

    public Service(String name, double ratePerKg){
        this.name = name;
        this.ratePerKg = ratePerKg;
    }

    public String getName(){
        return name;
    }
    
    public double getRatePerKg(){
        return ratePerKg;
    }

    public void setName(String name){
        this.name = name;
    }

    public void setRatePerKg(double ratePerKg){
        this.ratePerKg = ratePerKg;
    }

    public String toString(){
        return name + " (PHP " + ratePerKg + "/kg)";
    }

}

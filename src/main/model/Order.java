import java.time.*;

public class Order{
    private String orderId;
    private Customer customer;
    private Service service;
    private double weight;
    private String date;
    private String status;
    private boolean paid;

    public Order (String orderId, Customer customer, Service service,
    double weight, boolean paid){
        this.orderId = orderId;
        this.customer = customer;
        this.service = service;
        this.weight = weight;
        this.paid = paid;
        this.date = date;
        this.status = "Recieved";
    }

    

}
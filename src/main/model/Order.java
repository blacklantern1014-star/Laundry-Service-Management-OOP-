package model;
import java.time.*;
import exception.InvalidInputException;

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

    public String getOrderId(){ 
        return orderId; 
    }
    public Customer getCustomer(){ 
        return customer; 
    }
    public Service getService(){ 
        return service; 
    }
    public double getWeight(){ 
        return weight; 
    }
    public String getDate(){ 
        return date; 
    }
    public String getStatus(){ 
        return status;
    }
    public boolean isPaid(){ 
        return paid; 
    }

    public double getTotal() {
        return weight * service.getRatePerKg();
    }

    public void markAsPaid() throws InvalidInputException {
        if (paid) {
            throw new InvalidInputException("This order is already paid.");
        }
        paid = true;
    }

    public void moveToNextStatus() throws InvalidInputException {
        if (status.equals("Received")) {
            status = "Washing";
        } else if (status.equals("Washing")) {
            status = "Ready for Pickup";
        } else if (status.equals("Ready for Pickup")) {
            if (!paid) {
                throw new InvalidInputException("Record the payment before releasing the order.");
            }
            status = "Released";
        } else {
            throw new InvalidInputException("This order is already released.");
        }
    }

    public String getReceipt() {
        String paymentText = paid ? "PAID" : "UNPAID";
        return "===== LAUNDRY RECEIPT =====\n"
             + "Order No: " + orderId + "\n"
             + "Date: " + date + "\n"
             + "Customer: " + customer.getName() + "\n"
             + "Service: " + service.getName() + "\n"
             + "Weight: " + weight + " kg\n"
             + "Rate: PHP " + service.getRatePerKg() + " per kg\n"
             + "TOTAL: PHP " + String.format("%.2f", getTotal()) + "\n"
             + "Payment: " + paymentText + "\n"
             + "Status: " + status + "\n"
             + "===========================";
    }

}
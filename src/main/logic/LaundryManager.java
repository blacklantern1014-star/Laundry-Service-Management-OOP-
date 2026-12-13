package logic;

import database.Database;
import exception.InvalidInputException;
import model.Customer;
import model.Order;
import model.Service;

import java.util.ArrayList;

// This class stores the lists and applies the rules of the system.
// It has NO Swing code, so the GUI and the logic are separated.
// Every change is also saved in the database (see the Database class).
public class LaundryManager {
    private Database db;
    private ArrayList<Customer> customers;
    private ArrayList<Service> services;
    private ArrayList<Order> orders;
    private int nextCustomerNo = 1;
    private int nextServiceNo = 1;
    private int nextOrderNo = 1;

    // Opens the database and loads the saved records into the ArrayLists
    public LaundryManager() throws InvalidInputException {
        db = new Database();
        customers = db.loadCustomers();
        services = db.loadServices();
        orders = db.loadOrders(customers, services);

        // Continue the numbering after the highest saved number (C3 -> next is C4)
        for (Customer c : customers) {
            nextCustomerNo = Math.max(nextCustomerNo, Integer.parseInt(c.getId().substring(1)) + 1);
        }
        for (Service s : services) {
            nextServiceNo = Math.max(nextServiceNo, Integer.parseInt(s.getId().substring(1)) + 1);
        }
        for (Order o : orders) {
            nextOrderNo = Math.max(nextOrderNo, Integer.parseInt(o.getOrderId().substring(3)) + 1);
        }
    }

    // True only the very first time the program runs (the database file was just created)
    public boolean isFirstRun() { return db.isNewDatabase(); }

    public void close() { db.close(); }

    public ArrayList<Customer> getCustomers() { return customers; }
    public ArrayList<Service> getServices() { return services; }
    public ArrayList<Order> getOrders() { return orders; }

    // ---------- CUSTOMERS ----------

    private void checkCustomer(String name, String contact, Customer current) throws InvalidInputException {
        if (name.isEmpty() || contact.isEmpty()) {
            throw new InvalidInputException("Name and contact number cannot be empty.");
        }
        if (!contact.matches("[0-9]+") || contact.length() < 7 || contact.length() > 11) {
            throw new InvalidInputException("Contact number must be 7 to 11 digits only.");
        }
        for (Customer c : customers) {
            if (c != current && c.getContact().equals(contact)) {
                throw new InvalidInputException("A customer with this contact number already exists.");
            }
        }
    }

    public void addCustomer(String name, String contact) throws InvalidInputException {
        name = name.trim();
        contact = contact.trim();
        checkCustomer(name, contact, null);
        Customer customer = new Customer("C" + nextCustomerNo, name, contact);
        db.insertCustomer(customer);   // save first; if it fails nothing is added
        nextCustomerNo++;
        customers.add(customer);
    }

    public void updateCustomer(Customer customer, String name, String contact) throws InvalidInputException {
        name = name.trim();
        contact = contact.trim();
        checkCustomer(name, contact, customer);
        db.updateCustomer(customer.getId(), name, contact);
        customer.setName(name);
        customer.setContact(contact);
    }

    public void deleteCustomer(Customer customer) throws InvalidInputException {
        for (Order o : orders) {
            if (o.getCustomer() == customer) {
                throw new InvalidInputException("Cannot delete: this customer already has orders.");
            }
        }
        db.deleteCustomer(customer.getId());
        customers.remove(customer);
    }

    // ---------- SERVICES ----------

    private double readRate(String name, String rateText, Service current) throws InvalidInputException {
        if (name.isEmpty() || rateText.isEmpty()) {
            throw new InvalidInputException("Service name and rate cannot be empty.");
        }
        double rate;
        try {
            rate = Double.parseDouble(rateText);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Rate must be a number.");
        }
        if (rate <= 0) {
            throw new InvalidInputException("Rate must be greater than zero.");
        }
        for (Service s : services) {
            if (s != current && s.getName().equalsIgnoreCase(name)) {
                throw new InvalidInputException("This service already exists.");
            }
        }
        return rate;
    }

    public void addService(String name, String rateText) throws InvalidInputException {
        name = name.trim();
        double rate = readRate(name, rateText.trim(), null);
        Service service = new Service("S" + nextServiceNo, name, rate);
        db.insertService(service);
        nextServiceNo++;
        services.add(service);
    }

    public void updateService(Service service, String name, String rateText) throws InvalidInputException {
        name = name.trim();
        double rate = readRate(name, rateText.trim(), service);
        db.updateService(service.getId(), name, rate);
        service.setName(name);
        service.setRatePerKg(rate);
    }

    public void deleteService(Service service) throws InvalidInputException {
        for (Order o : orders) {
            if (o.getService() == service) {
                throw new InvalidInputException("Cannot delete: this service is used by an order.");
            }
        }
        db.deleteService(service.getId());
        services.remove(service);
    }

    // ---------- ORDERS ----------

    public Order createOrder(Customer customer, Service service, String weightText, boolean paid) throws InvalidInputException {
        if (customer == null) {
            throw new InvalidInputException("Please select a customer. Add one first if the list is empty.");
        }
        if (service == null) {
            throw new InvalidInputException("Please select a service.");
        }
        weightText = weightText.trim();
        if (weightText.isEmpty()) {
            throw new InvalidInputException("Please enter the weight in kg.");
        }
        double weight;
        try {
            weight = Double.parseDouble(weightText);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Weight must be a number.");
        }
        if (weight <= 0 || weight > 100) {
            throw new InvalidInputException("Weight must be more than 0 and not more than 100 kg.");
        }
        Order order = new Order("LD-" + nextOrderNo, customer, service, weight, paid);
        db.insertOrder(order);
        nextOrderNo++;
        orders.add(order);
        return order;
    }

    public void cancelOrder(Order order) throws InvalidInputException {
        if (!order.getStatus().equals("Received") || order.isPaid()) {
            throw new InvalidInputException("Only unpaid orders with 'Received' status can be cancelled.");
        }
        db.deleteOrder(order.getOrderId());
        orders.remove(order);
    }

    // Moves the order to its next status and saves it
    public void advanceOrderStatus(Order order) throws InvalidInputException {
        order.moveToNextStatus();
        db.updateOrder(order);
    }

    // Marks the order as paid and saves it
    public void recordPayment(Order order) throws InvalidInputException {
        order.markAsPaid();
        db.updateOrder(order);
    }

    // Search by order number or customer name. Status "All" means no status filter.
    public ArrayList<Order> searchOrders(String text, String status) {
        ArrayList<Order> result = new ArrayList<>();
        text = text.trim().toLowerCase();
        for (Order o : orders) {
            boolean textMatches = o.getOrderId().toLowerCase().contains(text)
                    || o.getCustomer().getName().toLowerCase().contains(text);
            boolean statusMatches = status.equals("All") || o.getStatus().equals(status);
            if (textMatches && statusMatches) {
                result.add(o);
            }
        }
        return result;
    }

    // ---------- REPORT ----------

    public String getDailyReport(String date) {
        int count = 0;
        double collected = 0;
        double unpaid = 0;
        String lines = "";
        for (Order o : orders) {
            if (o.getDate().equals(date)) {
                count++;
                if (o.isPaid()) {
                    collected += o.getTotal();
                } else {
                    unpaid += o.getTotal();
                }
                lines += o.getOrderId() + " | " + o.getCustomer().getName() + " | "
                        + o.getService().getName() + " | PHP " + String.format("%.2f", o.getTotal())
                        + " | " + o.getStatus() + " | " + (o.isPaid() ? "Paid" : "Unpaid") + "\n";
            }
        }
        String report = "DAILY SERVICE SUMMARY - " + date + "\n";
        report += "--------------------------------------------\n";
        if (count == 0) {
            return report + "No orders for this date.";
        }
        report += lines;
        report += "--------------------------------------------\n";
        report += "Total orders: " + count + "\n";
        report += "Money collected: PHP " + String.format("%.2f", collected) + "\n";
        report += "Unpaid balance: PHP " + String.format("%.2f", unpaid) + "\n";
        return report;
    }

    // Sample data for demonstration (not real customers)
    public void loadSampleData() {
        try {
            addCustomer("Maria Santos", "09171234567");
            addCustomer("Juan Dela Cruz", "09281112222");
            addService("Wash and Fold", "45");
            addService("Wash, Dry and Press", "70");
            createOrder(customers.get(0), services.get(0), "4.5", false);
            createOrder(customers.get(1), services.get(1), "3", true);
        } catch (InvalidInputException e) {
            System.out.println("Sample data error: " + e.getMessage());
        }
    }
}

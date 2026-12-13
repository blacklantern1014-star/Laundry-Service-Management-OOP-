package database;

import exception.InvalidInputException;
import model.Customer;
import model.Order;
import model.Service;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

// This class talks to the SQLite database file (laundry.db).
// It only saves and loads records. The rules are still checked in LaundryManager.
// It has NO Swing code.
public class Database {
    private static final String FILE_NAME = "laundry.db";
    private Connection connection;
    private boolean newDatabase; // true when the database file did not exist yet (first run)

    // Opens the database file (it is created automatically) and makes the tables.
    public Database() throws InvalidInputException {
        newDatabase = !new File(FILE_NAME).exists();
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:" + FILE_NAME);
            createTables();
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("No suitable driver")) {
                throw new InvalidInputException("SQLite driver not found. Add the jar file in the lib folder to the project.");
            }
            throw error("opening the database", e);
        }
    }

    public boolean isNewDatabase() {
        return newDatabase;
    }

    private void createTables() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON"); // do not allow an order to point to a missing customer or service
            st.execute("CREATE TABLE IF NOT EXISTS customers ("
                    + "id TEXT PRIMARY KEY, "
                    + "name TEXT NOT NULL, "
                    + "contact TEXT NOT NULL UNIQUE)");
            st.execute("CREATE TABLE IF NOT EXISTS services ("
                    + "id TEXT PRIMARY KEY, "
                    + "name TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                    + "rate_per_kg REAL NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS orders ("
                    + "order_id TEXT PRIMARY KEY, "
                    + "customer_id TEXT NOT NULL REFERENCES customers(id), "
                    + "service_id TEXT NOT NULL REFERENCES services(id), "
                    + "weight REAL NOT NULL, "
                    + "order_date TEXT NOT NULL, "
                    + "status TEXT NOT NULL, "
                    + "paid INTEGER NOT NULL)");
        }
    }

    private InvalidInputException error(String action, SQLException e) {
        return new InvalidInputException("Database error while " + action + ": " + e.getMessage());
    }

    // ---------- LOAD (SELECT) ----------

    public ArrayList<Customer> loadCustomers() throws InvalidInputException {
        ArrayList<Customer> list = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, name, contact FROM customers ORDER BY rowid")) {
            while (rs.next()) {
                list.add(new Customer(rs.getString("id"), rs.getString("name"), rs.getString("contact")));
            }
        } catch (SQLException e) {
            throw error("loading customers", e);
        }
        return list;
    }

    public ArrayList<Service> loadServices() throws InvalidInputException {
        ArrayList<Service> list = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, name, rate_per_kg FROM services ORDER BY rowid")) {
            while (rs.next()) {
                list.add(new Service(rs.getString("id"), rs.getString("name"), rs.getDouble("rate_per_kg")));
            }
        } catch (SQLException e) {
            throw error("loading services", e);
        }
        return list;
    }

    // The customer and service lists are needed so each order can point to its real Customer and Service objects.
    public ArrayList<Order> loadOrders(ArrayList<Customer> customers, ArrayList<Service> services) throws InvalidInputException {
        ArrayList<Order> list = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT order_id, customer_id, service_id, weight, order_date, status, paid "
                     + "FROM orders ORDER BY rowid")) {
            while (rs.next()) {
                Customer customer = null;
                for (Customer c : customers) {
                    if (c.getId().equals(rs.getString("customer_id"))) {
                        customer = c;
                    }
                }
                Service service = null;
                for (Service s : services) {
                    if (s.getId().equals(rs.getString("service_id"))) {
                        service = s;
                    }
                }
                if (customer != null && service != null) {
                    list.add(new Order(rs.getString("order_id"), customer, service, rs.getDouble("weight"),
                            rs.getInt("paid") == 1, rs.getString("order_date"), rs.getString("status")));
                }
            }
        } catch (SQLException e) {
            throw error("loading orders", e);
        }
        return list;
    }

    // ---------- CUSTOMERS (INSERT, UPDATE, DELETE) ----------

    public void insertCustomer(Customer c) throws InvalidInputException {
        String sql = "INSERT INTO customers (id, name, contact) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, c.getId());
            ps.setString(2, c.getName());
            ps.setString(3, c.getContact());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error("saving the customer", e);
        }
    }

    public void updateCustomer(String id, String name, String contact) throws InvalidInputException {
        String sql = "UPDATE customers SET name = ?, contact = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, contact);
            ps.setString(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error("updating the customer", e);
        }
    }

    public void deleteCustomer(String id) throws InvalidInputException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM customers WHERE id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error("deleting the customer", e);
        }
    }

    // ---------- SERVICES (INSERT, UPDATE, DELETE) ----------

    public void insertService(Service s) throws InvalidInputException {
        String sql = "INSERT INTO services (id, name, rate_per_kg) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, s.getId());
            ps.setString(2, s.getName());
            ps.setDouble(3, s.getRatePerKg());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error("saving the service", e);
        }
    }

    public void updateService(String id, String name, double rate) throws InvalidInputException {
        String sql = "UPDATE services SET name = ?, rate_per_kg = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setDouble(2, rate);
            ps.setString(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error("updating the service", e);
        }
    }

    public void deleteService(String id) throws InvalidInputException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM services WHERE id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error("deleting the service", e);
        }
    }

    // ---------- ORDERS (INSERT, UPDATE, DELETE) ----------

    public void insertOrder(Order o) throws InvalidInputException {
        String sql = "INSERT INTO orders (order_id, customer_id, service_id, weight, order_date, status, paid) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, o.getOrderId());
            ps.setString(2, o.getCustomer().getId());
            ps.setString(3, o.getService().getId());
            ps.setDouble(4, o.getWeight());
            ps.setString(5, o.getDate());
            ps.setString(6, o.getStatus());
            ps.setInt(7, o.isPaid() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error("saving the order", e);
        }
    }

    // Saves the current status and payment of an order
    public void updateOrder(Order o) throws InvalidInputException {
        String sql = "UPDATE orders SET status = ?, paid = ? WHERE order_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, o.getStatus());
            ps.setInt(2, o.isPaid() ? 1 : 0);
            ps.setString(3, o.getOrderId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error("updating the order", e);
        }
    }

    public void deleteOrder(String orderId) throws InvalidInputException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM orders WHERE order_id = ?")) {
            ps.setString(1, orderId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw error("cancelling the order", e);
        }
    }

    public void close() {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException e) {
            System.out.println("Could not close the database: " + e.getMessage());
        }
    }
}

package gui;

import exception.InvalidInputException;
import logic.LaundryManager;
import model.Customer;
import model.Order;
import model.Service;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

// The main window. It only shows things and calls LaundryManager to do the real work.
public class MainFrame extends JFrame {
    private LaundryManager manager;

    // ----- Customers tab -----
    private JTextField txtCustName = new JTextField(12);
    private JTextField txtCustContact = new JTextField(10);
    private DefaultTableModel custModel = new DefaultTableModel(new String[]{"ID", "Name", "Contact"}, 0);
    private JTable custTable = new JTable(custModel);

    // ----- Services tab -----
    private JTextField txtServName = new JTextField(12);
    private JTextField txtServRate = new JTextField(6);
    private DefaultTableModel servModel = new DefaultTableModel(new String[]{"Service", "Rate per kg (PHP)"}, 0);
    private JTable servTable = new JTable(servModel);

    // ----- Orders tab -----
    private JComboBox<Customer> cbCustomer = new JComboBox<>();
    private JComboBox<Service> cbService = new JComboBox<>();
    private JTextField txtWeight = new JTextField(5);
    private JCheckBox chkPaid = new JCheckBox("Paid now");
    private JTextField txtSearch = new JTextField(10);
    private JComboBox<String> cbFilter = new JComboBox<>(
            new String[]{"All", "Received", "Washing", "Ready for Pickup", "Released"});
    private DefaultTableModel orderModel = new DefaultTableModel(
            new String[]{"Order No", "Date", "Customer", "Service", "Kg", "Total (PHP)", "Status", "Payment"}, 0);
    private JTable orderTable = new JTable(orderModel);
    private ArrayList<Order> shownOrders = new ArrayList<>(); // the orders currently shown in the table

    // ----- Report tab -----
    private JTextField txtReportDate = new JTextField(LocalDate.now().toString(), 10);
    private JTextArea txtReport = new JTextArea();

    public MainFrame(LaundryManager manager) {
        this.manager = manager;
        setTitle("Laundry Service Management System");
        setSize(900, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Orders", createOrdersPanel());
        tabs.addTab("Customers", createCustomersPanel());
        tabs.addTab("Services", createServicesPanel());
        tabs.addTab("Report", createReportPanel());
        add(tabs);

        // Refresh the lists every time the user changes tabs
        tabs.addChangeListener(e -> refreshAll());
        refreshAll();
    }

    // ==================== BUILDING THE PANELS ====================

    private JPanel createCustomersPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel form = new JPanel();
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        form.add(new JLabel("Name:"));
        form.add(txtCustName);
        form.add(new JLabel("Contact:"));
        form.add(txtCustContact);
        form.add(btnAdd);
        form.add(btnUpdate);
        form.add(btnDelete);

        custTable.setDefaultEditor(Object.class, null); // makes the table read-only
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(custTable), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        custTable.getSelectionModel().addListSelectionListener(e -> fillCustomerForm());
        return panel;
    }

    private JPanel createServicesPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel form = new JPanel();
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        form.add(new JLabel("Service name:"));
        form.add(txtServName);
        form.add(new JLabel("Rate per kg:"));
        form.add(txtServRate);
        form.add(btnAdd);
        form.add(btnUpdate);
        form.add(btnDelete);

        servTable.setDefaultEditor(Object.class, null);
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(servTable), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addService());
        btnUpdate.addActionListener(e -> updateService());
        btnDelete.addActionListener(e -> deleteService());
        servTable.getSelectionModel().addListSelectionListener(e -> fillServiceForm());
        return panel;
    }

    private JPanel createOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Top: new order form + search row
        JPanel top = new JPanel(new GridLayout(2, 1));
        JPanel form = new JPanel();
        JButton btnCreate = new JButton("Create Order");
        form.add(new JLabel("Customer:"));
        form.add(cbCustomer);
        form.add(new JLabel("Service:"));
        form.add(cbService);
        form.add(new JLabel("Weight (kg):"));
        form.add(txtWeight);
        form.add(chkPaid);
        form.add(btnCreate);

        JPanel searchRow = new JPanel();
        JButton btnSearch = new JButton("Search");
        searchRow.add(new JLabel("Search (order no. or customer):"));
        searchRow.add(txtSearch);
        searchRow.add(new JLabel("Status:"));
        searchRow.add(cbFilter);
        searchRow.add(btnSearch);
        top.add(form);
        top.add(searchRow);

        // Bottom: action buttons
        JPanel bottom = new JPanel();
        JButton btnNext = new JButton("Next Status");
        JButton btnPay = new JButton("Record Payment");
        JButton btnReceipt = new JButton("View Receipt");
        JButton btnCancel = new JButton("Cancel Order");
        bottom.add(btnNext);
        bottom.add(btnPay);
        bottom.add(btnReceipt);
        bottom.add(btnCancel);

        orderTable.setDefaultEditor(Object.class, null);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(orderTable), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        btnCreate.addActionListener(e -> createOrder());
        btnSearch.addActionListener(e -> refreshOrderTable());
        cbFilter.addActionListener(e -> refreshOrderTable());
        btnNext.addActionListener(e -> nextStatus());
        btnPay.addActionListener(e -> recordPayment());
        btnReceipt.addActionListener(e -> viewReceipt());
        btnCancel.addActionListener(e -> cancelOrder());
        return panel;
    }

    private JPanel createReportPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel top = new JPanel();
        JButton btnGenerate = new JButton("Generate Daily Summary");
        top.add(new JLabel("Date (yyyy-mm-dd):"));
        top.add(txtReportDate);
        top.add(btnGenerate);

        txtReport.setEditable(false);
        txtReport.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtReport), BorderLayout.CENTER);

        btnGenerate.addActionListener(e -> generateReport());
        return panel;
    }

    // ==================== CUSTOMER ACTIONS ====================

    private void addCustomer() {
        try {
            manager.addCustomer(txtCustName.getText(), txtCustContact.getText());
            showInfo("Customer added successfully.");
            txtCustName.setText("");
            txtCustContact.setText("");
            refreshAll();
        } catch (InvalidInputException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateCustomer() {
        int row = custTable.getSelectedRow();
        if (row == -1) {
            showError("Please select a customer in the table first.");
            return;
        }
        try {
            Customer c = manager.getCustomers().get(row);
            manager.updateCustomer(c, txtCustName.getText(), txtCustContact.getText());
            showInfo("Customer updated.");
            refreshAll();
        } catch (InvalidInputException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteCustomer() {
        int row = custTable.getSelectedRow();
        if (row == -1) {
            showError("Please select a customer in the table first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete this customer?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            manager.deleteCustomer(manager.getCustomers().get(row));
            showInfo("Customer deleted.");
            txtCustName.setText("");
            txtCustContact.setText("");
            refreshAll();
        } catch (InvalidInputException ex) {
            showError(ex.getMessage());
        }
    }

    private void fillCustomerForm() {
        int row = custTable.getSelectedRow();
        if (row >= 0 && row < manager.getCustomers().size()) {
            Customer c = manager.getCustomers().get(row);
            txtCustName.setText(c.getName());
            txtCustContact.setText(c.getContact());
        }
    }

    // ==================== SERVICE ACTIONS ====================

    private void addService() {
        try {
            manager.addService(txtServName.getText(), txtServRate.getText());
            showInfo("Service added successfully.");
            txtServName.setText("");
            txtServRate.setText("");
            refreshAll();
        } catch (InvalidInputException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateService() {
        int row = servTable.getSelectedRow();
        if (row == -1) {
            showError("Please select a service in the table first.");
            return;
        }
        try {
            Service s = manager.getServices().get(row);
            manager.updateService(s, txtServName.getText(), txtServRate.getText());
            showInfo("Service updated.");
            refreshAll();
        } catch (InvalidInputException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteService() {
        int row = servTable.getSelectedRow();
        if (row == -1) {
            showError("Please select a service in the table first.");
            return;
        }
        try {
            manager.deleteService(manager.getServices().get(row));
            showInfo("Service deleted.");
            txtServName.setText("");
            txtServRate.setText("");
            refreshAll();
        } catch (InvalidInputException ex) {
            showError(ex.getMessage());
        }
    }

    private void fillServiceForm() {
        int row = servTable.getSelectedRow();
        if (row >= 0 && row < manager.getServices().size()) {
            Service s = manager.getServices().get(row);
            txtServName.setText(s.getName());
            txtServRate.setText(String.valueOf(s.getRatePerKg()));
        }
    }

    // ==================== ORDER ACTIONS ====================

    private void createOrder() {
        try {
            Customer customer = (Customer) cbCustomer.getSelectedItem();
            Service service = (Service) cbService.getSelectedItem();
            Order order = manager.createOrder(customer, service, txtWeight.getText(), chkPaid.isSelected());
            showInfo("Order " + order.getOrderId() + " created. Total: PHP " + String.format("%.2f", order.getTotal()));
            txtWeight.setText("");
            chkPaid.setSelected(false);
            refreshOrderTable();
        } catch (InvalidInputException ex) {
            showError(ex.getMessage());
        }
    }

    // Returns the selected order, or null (with a message) if nothing is selected
    private Order getSelectedOrder() {
        int row = orderTable.getSelectedRow();
        if (row == -1) {
            showError("Please select an order in the table first.");
            return null;
        }
        return shownOrders.get(row);
    }

    private void nextStatus() {
        Order order = getSelectedOrder();
        if (order == null) {
            return;
        }
        try {
            manager.advanceOrderStatus(order);
            showInfo(order.getOrderId() + " is now: " + order.getStatus());
            refreshOrderTable();
        } catch (InvalidInputException ex) {
            showError(ex.getMessage());
        }
    }

    private void recordPayment() {
        Order order = getSelectedOrder();
        if (order == null) {
            return;
        }
        try {
            manager.recordPayment(order);
            showInfo("Payment recorded for " + order.getOrderId() + ".");
            refreshOrderTable();
        } catch (InvalidInputException ex) {
            showError(ex.getMessage());
        }
    }

    private void viewReceipt() {
        Order order = getSelectedOrder();
        if (order != null) {
            JOptionPane.showMessageDialog(this, order.getReceipt(), "Receipt", JOptionPane.PLAIN_MESSAGE);
        }
    }

    private void cancelOrder() {
        Order order = getSelectedOrder();
        if (order == null) {
            return;
        }
        try {
            manager.cancelOrder(order);
            showInfo("Order cancelled.");
            refreshOrderTable();
        } catch (InvalidInputException ex) {
            showError(ex.getMessage());
        }
    }

    // ==================== REPORT ACTION ====================

    private void generateReport() {
        try {
            LocalDate.parse(txtReportDate.getText().trim()); // only checks that the date is valid
            txtReport.setText(manager.getDailyReport(txtReportDate.getText().trim()));
        } catch (DateTimeParseException ex) {
            showError("Invalid date. Please use the format yyyy-mm-dd, for example 2026-12-11.");
        }
    }

    // ==================== REFRESHING THE SCREEN ====================

    private void refreshAll() {
        // Customers table
        custModel.setRowCount(0);
        for (Customer c : manager.getCustomers()) {
            custModel.addRow(new Object[]{c.getId(), c.getName(), c.getContact()});
        }
        // Services table
        servModel.setRowCount(0);
        for (Service s : manager.getServices()) {
            servModel.addRow(new Object[]{s.getName(), s.getRatePerKg()});
        }
        // Combo boxes on the Orders tab
        cbCustomer.removeAllItems();
        for (Customer c : manager.getCustomers()) {
            cbCustomer.addItem(c);
        }
        cbService.removeAllItems();
        for (Service s : manager.getServices()) {
            cbService.addItem(s);
        }
        refreshOrderTable();
    }

    private void refreshOrderTable() {
        String status = (String) cbFilter.getSelectedItem();
        shownOrders = manager.searchOrders(txtSearch.getText(), status);
        orderModel.setRowCount(0);
        for (Order o : shownOrders) {
            String payment = o.isPaid() ? "Paid" : "Unpaid";
            orderModel.addRow(new Object[]{o.getOrderId(), o.getDate(), o.getCustomer().getName(),
                    o.getService().getName(), o.getWeight(), String.format("%.2f", o.getTotal()),
                    o.getStatus(), payment});
        }
    }

    // ==================== MESSAGE HELPERS ====================

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}

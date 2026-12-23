package com.mycompany.tailoringmanagement.controller;

import com.mycompany.tailoringmanagement.CustomerDAO;
import com.mycompany.tailoringmanagement.CustomerModel;
import java.sql.SQLException;
import java.util.List;

/** Validates customer input and coordinates the Customer View with the DAO. */
public class CustomerController {
    private final CustomerDAO customerDAO;

    public CustomerController() { this(new CustomerDAO()); }
    public CustomerController(CustomerDAO customerDAO) { this.customerDAO = customerDAO; }

    public CustomerModel createCustomer(String name, String phone, String address)
            throws SQLException {
        validate(name, phone);
        CustomerModel model = new CustomerModel(0, name.trim(), phone.trim(),
                address == null ? "" : address.trim());
        customerDAO.save(model);
        return model;
    }

    public CustomerModel updateCustomer(int id, String name, String phone, String address)
            throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Select a valid customer first.");
        validate(name, phone);
        CustomerModel model = new CustomerModel(id, name.trim(), phone.trim(),
                address == null ? "" : address.trim());
        customerDAO.update(model);
        return model;
    }

    public void deleteCustomer(int id) throws SQLException {
        if (id <= 0) throw new IllegalArgumentException("Select a valid customer first.");
        customerDAO.delete(id);
    }

    public List<CustomerModel> searchCustomers(String keyword) throws SQLException {
        return customerDAO.find(keyword == null ? "" : keyword.trim());
    }

    private void validate(String name, String phone) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Customer name is required.");
        if (phone == null || phone.trim().isEmpty())
            throw new IllegalArgumentException("Phone number is required.");
    }
}

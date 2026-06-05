package com.reza.sels.service;

import com.reza.sels.dao.CustomerDAO;
import com.reza.sels.exception.CustomerNotFoundException;
import com.reza.sels.model.customer.Customer;

import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Business rules and validation for customer operations.
 */
public class CustomerService {

    private final CustomerDAO customerDAO = new CustomerDAO();

    public Customer registerCustomer(String name, String email, String phone) throws SQLException {
        Customer customer = new Customer(name, email, phone);
        customerDAO.addCustomer(customer);
        return customer;
    }

    public ArrayList<Customer> getAllCustomers() throws SQLException {
        return customerDAO.getAllCustomers();
    }

    public Customer findCustomer(int id) throws SQLException {
        Customer customer = customerDAO.getCustomerById(id);
        if (customer == null) {
            throw new CustomerNotFoundException("Customer with ID " + id + " not found.");
        }
        return customer;
    }

    public void updateCustomer(Customer customer) throws SQLException {
        customerDAO.updateCustomer(customer);
    }

    public void deleteCustomer(int id) throws SQLException {
        customerDAO.deleteCustomer(id);
    }
}

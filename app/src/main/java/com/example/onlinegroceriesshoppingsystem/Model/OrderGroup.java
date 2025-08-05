package com.example.onlinegroceriesshoppingsystem.Model;


import java.io.Serializable;
import java.util.List;

public class OrderGroup implements Serializable {
    private String orderDate;
    private int orderID;
    private int cartID;
    private double totalAmount;
    private List<Product> products;

    public OrderGroup(String orderDate, int orderID, int cartID, double totalAmount ,List<Product> products) {
        this.orderDate = orderDate;
        this.products = products;
        this.orderID = orderID;
        this.cartID = cartID;
        this.totalAmount = totalAmount;
    }

    public int getOrderID() {
        return orderID;
    }

    public int getCartID() {
        return cartID;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public List<Product> getProducts() {
        return products;
    }
}

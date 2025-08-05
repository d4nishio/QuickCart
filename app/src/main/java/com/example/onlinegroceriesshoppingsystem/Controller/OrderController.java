package com.example.onlinegroceriesshoppingsystem.Controller;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.onlinegroceriesshoppingsystem.Model.Order;
import com.example.onlinegroceriesshoppingsystem.Model.Product;

public class OrderController {
    private Context context;
    private AppDatabase dbHelper;

    public OrderController(Context context) {
        this.context = context;
        this.dbHelper = new AppDatabase(context);
    }

    public boolean placeOrder(Order order, int customerID, int cartID) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            // Insert order details into the database
            db.execSQL("INSERT INTO ORDER_ITEM (customerID, cartID, delivery_address, total_amount, order_status, order_date) VALUES (?, ?, ?, ?, ?, CURRENT_DATE)",
                    new Object[]{customerID, cartID, order.getDeliveryAddress(), order.getTotalAmount(), order.getOrderStatus()});

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean addPayment(int orderID, String paymentMethod, double amount) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction(); // Begin transaction
        try {
            // Check if the order has already been paid
            Log.d("Database", "Checking if order already paid...");
            Cursor cursor = db.rawQuery("SELECT * FROM PAYMENT WHERE orderID = ?", new String[]{String.valueOf(orderID)});
            if (cursor != null && cursor.moveToFirst()) {
                Log.d("Database", "Order already paid. Skipping...");
                cursor.close();
                return false; // Order already paid
            }
            cursor.close();

            // Insert payment details into the PAYMENT table
            Log.d("Database", "Inserting payment details into the PAYMENT table...");
            db.execSQL("INSERT INTO PAYMENT (orderID, payment_method, amount) VALUES (?, ?, ?)",
                    new Object[]{orderID, paymentMethod, amount});

            // Update the ORDER_ITEM table to mark the order as paid
            Log.d("Database", "Updating ORDER_ITEM table for order ID: " + orderID);
            db.execSQL("UPDATE ORDER_ITEM SET order_status = ? WHERE orderID = ?",
                    new Object[]{"Paid", orderID});
            Log.d("Database", "ORDER_ITEM update query executed.");

            db.setTransactionSuccessful(); // Mark transaction successful
            Log.d("Database", "Payment transaction successfully completed for order ID: " + orderID);
            return true;
        } catch (Exception e) {
            Log.e("Database", "Error during transaction: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            db.endTransaction(); // End the transaction
            db.close(); // Close the database connection
        }
    }

    // Method to retrieve orderID based on cartID
    public int getOrderIDByCartID(String cartID) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        int orderID = -1;
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT orderID FROM ORDER_ITEM WHERE cartID = ?", new String[]{cartID});
            if (cursor != null && cursor.moveToFirst()) {
                orderID = cursor.getInt(cursor.getColumnIndexOrThrow("orderID"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        return orderID;
    }

    // Method to retrieve total amount based on cartID
    public double getTotalAmountByCartID(String cartID) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        double totalAmount = 0.0;
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT total_amount FROM ORDER_ITEM WHERE cartID = ?", new String[]{cartID});
            if (cursor != null && cursor.moveToFirst()) {
                totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        return totalAmount;
    }
}

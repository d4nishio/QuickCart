package com.example.onlinegroceriesshoppingsystem.Controller;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.onlinegroceriesshoppingsystem.Model.Customer;
import com.example.onlinegroceriesshoppingsystem.Model.OrderGroup;
import com.example.onlinegroceriesshoppingsystem.Model.Product;
import com.example.onlinegroceriesshoppingsystem.View.CustomerLogin;
import com.example.onlinegroceriesshoppingsystem.View.HomePage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class CustomerController {

    /*public void customerRegistration(Context context, String username, String email, String phoneNum, String address, String password) {
        if (username.isEmpty() || email.isEmpty() || phoneNum.isEmpty() || address.isEmpty() || password.isEmpty()) {
            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show();
        } else {
            new Thread(() -> {
                AppDatabase dbHelper = new AppDatabase(context);

                // Open the database for writing
                SQLiteDatabase db = dbHelper.getWritableDatabase();

                // Create a ContentValues object to insert the customer data
                ContentValues values = new ContentValues();
                values.put("username", username);
                values.put("password", password);
                values.put("email", email);
                values.put("phoneNum", phoneNum);
                values.put("address", address);

                // Insert the data into the CUSTOMER table
                long rowId = db.insert("CUSTOMER", null, values);

                db.close();

                ((AppCompatActivity) context).runOnUiThread(() -> {
                    if (rowId != -1) {
                        Toast.makeText(context, "Registration successful!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();
        }
    }*/

    public void customerRegistration(Context context, String username, String email, String phoneNum, String address, String password) {
        if (username.isEmpty() || email.isEmpty() || phoneNum.isEmpty() || address.isEmpty() || password.isEmpty()) {
            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show();
        } else {
            new RegisterCustomerTask(context, username, email, phoneNum, address, password).execute();
        }
    }

    private static class RegisterCustomerTask extends AsyncTask<Void, Void, Long> {
        private Context context;
        private String username, email, phoneNum, address, password;

        RegisterCustomerTask(Context context, String username, String email, String phoneNum, String address, String password) {
            this.context = context;
            this.username = username;
            this.email = email;
            this.phoneNum = phoneNum;
            this.address = address;
            this.password = password;
        }

        @Override
        protected Long doInBackground(Void... voids) {
            AppDatabase dbHelper = new AppDatabase(context);
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("username", username);
            values.put("password", password);
            values.put("email", email);
            values.put("phoneNum", phoneNum);
            values.put("address", address);
            long rowId = db.insert("CUSTOMER", null, values);
            db.close();
            return rowId;
        }

        @Override
        protected void onPostExecute(Long rowId) {
            if (rowId != -1) {
                Toast.makeText(context, "Registration successful!", Toast.LENGTH_SHORT).show();
                // Navigate back to the login page
                Intent loginIntent = new Intent(context, CustomerLogin.class);
                loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(loginIntent);
                ((AppCompatActivity) context).finish();
            } else {
                Toast.makeText(context, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
            }
        }
    }



    public void customerLogin(Context context, String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(context, "Please enter both username and password", Toast.LENGTH_SHORT).show();
        } else {
            // Initialize the database helper
            AppDatabase dbHelper = new AppDatabase(context);

            // Open the database for reading
            SQLiteDatabase db = dbHelper.getReadableDatabase();

            // Perform a raw query to check if the username and password exist
            Cursor cursor = db.rawQuery(
                    "SELECT * FROM CUSTOMER WHERE username = ? AND password = ?",
                    new String[]{username, password}
            );

            // Check if any matching record is found
            if (cursor.moveToFirst()) {
                // Create a Customer object and populate it with the data from the cursor
                Customer customer = new Customer();
                customer.setCustomerID(cursor.getInt(cursor.getColumnIndexOrThrow("customerID")));
                customer.setUsername(cursor.getString(cursor.getColumnIndexOrThrow("username")));
                customer.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
                customer.setPhoneNum(cursor.getString(cursor.getColumnIndexOrThrow("phoneNum")));
                customer.setAddress(cursor.getString(cursor.getColumnIndexOrThrow("address")));
                customer.setPassword(cursor.getString(cursor.getColumnIndexOrThrow("password")));

                cursor.close();
                db.close();

                Intent intent = new Intent(context, HomePage.class);
                intent.putExtra("customer", customer);
                context.startActivity(intent);
            } else {
                cursor.close();
                db.close();

                Toast.makeText(context, "Invalid username or password", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public List<HashMap<String, String>> getCustomerOrderSummary(Context context, int custID, String status) {
        Log.d("DatabaseQuery", "Fetching orders for customerID: " + custID + ", order_status: " + status);

        AppDatabase dbHelper = new AppDatabase(context);
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Query to fetch cartID and order_date where order_status is specified
        Cursor cursor = db.rawQuery(
                "SELECT cartID, order_date " +
                        "FROM ORDER_ITEM " +
                        "WHERE customerID = ? AND order_status = ? " +
                        "ORDER BY order_date DESC",
                new String[]{String.valueOf(custID), status}
        );

        List<HashMap<String, String>> orderList = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> orderData = new HashMap<>();
                orderData.put("cartID", String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow("cartID"))));
                orderData.put("orderDate", cursor.getString(cursor.getColumnIndexOrThrow("order_date")));

                // Log the fetched data
                Log.d("Database", "Fetched Order - Cart ID: " + orderData.get("cartID") + ", Order Date: " + orderData.get("orderDate"));

                // Add order data to the list
                orderList.add(orderData);
            } while (cursor.moveToNext());
        } else {
            Log.d("Database", "No orders found for customerID: " + custID + " with status: " + status);
        }

        cursor.close();
        db.close();

        Log.d("Database", "Total orders retrieved: " + orderList.size());
        return orderList;
    }

    public List<Map<String, String>> fetchOrderDetails(Context context, String cartID, String customerID, String status) {
        Log.d("DatabaseQuery", "Fetching details for cartID: " + cartID + " and customerID: " + customerID + " and statusOrder: " + status);
        AppDatabase dbHelper = new AppDatabase(context);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT P.productName, P.price, P.image, P.brand, CI.quantity " +
                        "FROM PRODUCT P " +
                        "JOIN CART_ITEM CI ON CI.productID = P.productID " +
                        "JOIN ORDER_ITEM OI ON OI.cartID = CI.cartID " +
                        "WHERE OI.cartID = ? AND OI.customerID = ? AND OI.order_status = ? ",
                new String[]{cartID, customerID, status}
        );

        List<Map<String, String>> products = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                Map<String, String> product = new HashMap<>();
                product.put("productName", cursor.getString(cursor.getColumnIndexOrThrow("productName")));
                product.put("price", String.valueOf(cursor.getDouble(cursor.getColumnIndexOrThrow("price"))));
                product.put("image", cursor.getString(cursor.getColumnIndexOrThrow("image")));
                product.put("brand", cursor.getString(cursor.getColumnIndexOrThrow("brand")));
                product.put("quantity", String.valueOf(cursor.getInt (cursor.getColumnIndexOrThrow("quantity"))));

                products.add(product);
            } while (cursor.moveToNext());
        } else {
            Log.d("Database", "No products found for cartID: " + cartID + " and customerID: " + customerID);
        }
        cursor.close();

        return products;
    }



}
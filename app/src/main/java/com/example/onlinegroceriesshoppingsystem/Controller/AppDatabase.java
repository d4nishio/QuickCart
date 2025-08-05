package com.example.onlinegroceriesshoppingsystem.Controller;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class AppDatabase extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ecommerce.db"; // Name of the database
    private static final int DATABASE_VERSION = 1; // Database version

    // Table creation queries (same as provided in the question)
    private static final String CREATE_CATEGORY_TABLE = "CREATE TABLE CATEGORY (" +
            "categoryID INTEGER PRIMARY KEY, " +
            "categoryName VARCHAR(50) NOT NULL);";

    private static final String CREATE_PRODUCT_TABLE = "CREATE TABLE PRODUCT (" +
            "productID INTEGER PRIMARY KEY, " +
            "categoryID INTEGER NOT NULL, " +
            "productName VARCHAR(100) NOT NULL, " +
            "price DOUBLE NOT NULL, " +
            "stock_quantity INTEGER NOT NULL, " +
            "image VARCHAR(255), " +
            "brand VARCHAR(50), " +
            "FOREIGN KEY (categoryID) REFERENCES CATEGORY(categoryID));";

    private static final String CREATE_CUSTOMER_TABLE = "CREATE TABLE CUSTOMER (" +
            "customerID INTEGER PRIMARY KEY, " +
            "username VARCHAR(50) NOT NULL, " +
            "password VARCHAR(100) NOT NULL, " +
            "email VARCHAR(100) NOT NULL, " +
            "phoneNum VARCHAR(15), " +
            "address VARCHAR(255));";

    private static final String CREATE_CART_TABLE = "CREATE TABLE CART (" +
            "cartID INTEGER PRIMARY KEY, " +
            "customerID INTEGER NOT NULL, " +
            "created_At DATE DEFAULT CURRENT_DATE NOT NULL, " +
            "FOREIGN KEY (customerID) REFERENCES CUSTOMER(customerID));";

    private static final String CREATE_CART_ITEM_TABLE = "CREATE TABLE CART_ITEM (" +
            "cartID INTEGER NOT NULL, " +
            "productID INTEGER NOT NULL, " +
            "quantity INTEGER NOT NULL, " +
            "subtotal DOUBLE NOT NULL, " +
            "PRIMARY KEY (cartID, productID), " +
            "FOREIGN KEY (cartID) REFERENCES CART(cartID), " +
            "FOREIGN KEY (productID) REFERENCES PRODUCT(productID));";

    private static final String CREATE_ORDER_TABLE = "CREATE TABLE ORDER_ITEM (" +
            "orderID INTEGER PRIMARY KEY, " +
            "customerID INTEGER NOT NULL, " +
            "cartID INTEGER NOT NULL, " +
            "delivery_address VARCHAR(255) NOT NULL, " +
            "total_amount DOUBLE NOT NULL, " +
            "order_status VARCHAR(20) NOT NULL, " +
            "order_date DATE DEFAULT CURRENT_DATE NOT NULL, " +
            "FOREIGN KEY (customerID) REFERENCES CUSTOMER(customerID), " +
            "FOREIGN KEY (cartID) REFERENCES CART(cartID));";

    private static final String CREATE_PAYMENT_TABLE = "CREATE TABLE PAYMENT (" +
            "paymentID INTEGER PRIMARY KEY, " +
            "orderID INTEGER NOT NULL, " +
            "payment_method VARCHAR(50) NOT NULL, " +
            "payment_date DATE DEFAULT CURRENT_DATE NOT NULL, " +
            "amount DOUBLE NOT NULL, " +
            "FOREIGN KEY (orderID) REFERENCES ORDER_ITEM(orderID));";

    public AppDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create tables
        db.execSQL(CREATE_CATEGORY_TABLE);
        db.execSQL(CREATE_PRODUCT_TABLE);
        db.execSQL(CREATE_CUSTOMER_TABLE);
        db.execSQL(CREATE_CART_TABLE);
        db.execSQL(CREATE_CART_ITEM_TABLE);
        db.execSQL(CREATE_ORDER_TABLE);
        db.execSQL(CREATE_PAYMENT_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // If the database version changes, drop all tables and recreate them
        db.execSQL("DROP TABLE IF EXISTS CATEGORY");
        db.execSQL("DROP TABLE IF EXISTS PRODUCT");
        db.execSQL("DROP TABLE IF EXISTS CUSTOMER");
        db.execSQL("DROP TABLE IF EXISTS CART");
        db.execSQL("DROP TABLE IF EXISTS CART_ITEM");
        db.execSQL("DROP TABLE IF EXISTS ORDERS");
        db.execSQL("DROP TABLE IF EXISTS PAYMENT");
        onCreate(db); // Recreate the tables
    }

//    public void insertInitialData() {
//        SQLiteDatabase db = this.getWritableDatabase();
//
//        // Insert into CATEGORY
//        db.execSQL("INSERT INTO CATEGORY (categoryID, categoryName) VALUES (1, 'Fruits'), (2, 'Vegetable'), (3, 'Frozen Food')");
//
//        // Insert into PRODUCT
//        db.execSQL("INSERT INTO PRODUCT (productID, categoryID, productName, price, description, stock_quantity, image, brand) " +
//                "VALUES (1, 1, 'Apple', 2.99, 'fresh red apple', 50, 'apple.jpg', 'Fuji'), " +
//                "(2, 2, 'Cucumber', 19.99, 'green and fresh', 100, 'cucumber.jpg', 'Eco')");
//
//        // Insert into CUSTOMER
//        db.execSQL("INSERT INTO CUSTOMER (customerID, username, password, email, phoneNum, address) " +
//                "VALUES (1, 'khalis', '123', 'khalis@gmail.com', '1234567890', '123 Main Street')");
//
//        // Insert into CART
//        db.execSQL("INSERT INTO CART (cartID, customerID, created_At) VALUES (1, 1, '2025-01-01')");
//
//        // Insert into CART_ITEM
//        db.execSQL("INSERT INTO CART_ITEM (cartID, productID, quantity, subtotal) VALUES (1, 1, 2, 5.98)");
//
//        // Insert into ORDER
//        db.execSQL("INSERT INTO ORDERS (orderID, customerID, cartID, delivery_address, total_amount, order_status, order_date) " +
//                "VALUES (1, 1, 1, '123 Main Street', 5.98, 'Pending', '2025-01-02')");
//
//        // Insert into PAYMENT
//        db.execSQL("INSERT INTO PAYMENT (paymentID, orderID, payment_method, payment_date, amount) " +
//                "VALUES (1, 1, 'Credit Card', '2025-01-02', 5.98)");
//    }
}

package com.example.onlinegroceriesshoppingsystem.Controller;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.widget.Toast;

import com.example.onlinegroceriesshoppingsystem.Model.Customer;
import com.example.onlinegroceriesshoppingsystem.Model.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductController {
    private Context context;
    private AppDatabase dbHelper;

    public ProductController(Context context) {
        this.context = context;
        this.dbHelper = new AppDatabase(context);
    }

    public List<Product> getProducts(int categoryID) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;
        if (categoryID > 0) {
            cursor = db.rawQuery("SELECT * FROM PRODUCT WHERE categoryID = ?", new String[]{String.valueOf(categoryID)});
        } else {
            cursor = db.rawQuery("SELECT * FROM PRODUCT", null);
        }
        List<Product> productList = new ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                Product product = new Product();
                product.setProductID(cursor.getInt(cursor.getColumnIndexOrThrow("productID")));
                product.setCategoryID(cursor.getInt(cursor.getColumnIndexOrThrow("categoryID")));
                product.setProductName(cursor.getString(cursor.getColumnIndexOrThrow("productName")));
                product.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("price")));
                product.setStock_quantity(cursor.getInt(cursor.getColumnIndexOrThrow("stock_quantity")));
                product.setImage(cursor.getString(cursor.getColumnIndexOrThrow("image")));
                product.setBrand(cursor.getString(cursor.getColumnIndexOrThrow("brand")));
                productList.add(product);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return productList;
    }

    public void addToCart(Product product, int quantity, Customer customer) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int cartID = getActiveCartID(customer.getCustomerID());

        if (cartID == -1) {
            // No active cart found, create a new cart
            db.execSQL("INSERT INTO CART (customerID, created_At) VALUES (?, CURRENT_DATE)", new Object[]{customer.getCustomerID()});
            Cursor cursor = db.rawQuery("SELECT last_insert_rowid()", null);
            if (cursor.moveToFirst()) {
                cartID = cursor.getInt(0);
            }
            cursor.close();
        }

        // Check if the product already exists in the cart
        Cursor cursor = db.rawQuery("SELECT quantity FROM CART_ITEM WHERE cartID = ? AND productID = ?", new String[]{String.valueOf(cartID), String.valueOf(product.getProductID())});
        if (cursor.moveToFirst()) {
            // Product exists in the cart, update the quantity
            int existingQuantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
            int newQuantity = existingQuantity + quantity;
            db.execSQL("UPDATE CART_ITEM SET quantity = ?, subtotal = ? WHERE cartID = ? AND productID = ?", new Object[]{newQuantity, product.getPrice() * newQuantity, cartID, product.getProductID()});
        } else {
            // Product does not exist in the cart, insert a new entry
            db.execSQL("INSERT INTO CART_ITEM (cartID, productID, quantity, subtotal) VALUES (?, ?, ?, ?)", new Object[]{cartID, product.getProductID(), quantity, product.getPrice() * quantity});
        }
        cursor.close();
    }

    public void updateCartItemQuantity(int cartID, int productID, int quantity) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("UPDATE CART_ITEM SET quantity = ?, subtotal = ? WHERE cartID = ? AND productID = ?",
                new Object[]{quantity, getProductPrice(productID) * quantity, cartID, productID});
    }

    private double getProductPrice(int productID) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT price FROM PRODUCT WHERE productID = ?", new String[]{String.valueOf(productID)});
        double price = 0;
        if (cursor.moveToFirst()) {
            price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
        }
        cursor.close();
        return price;
    }

    public int getActiveCartID(int customerID) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT cartID FROM CART WHERE customerID = ? AND cartID NOT IN (SELECT cartID FROM ORDER_ITEM)",
                new String[]{String.valueOf(customerID)}
        );
        int cartID = -1;
        if (cursor.moveToFirst()) {
            cartID = cursor.getInt(cursor.getColumnIndexOrThrow("cartID"));
        }
        cursor.close();
        return cartID;
    }

    public List<Product> getCartItems(int customerID) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT p.*, ci.quantity FROM PRODUCT p " +
                        "JOIN CART_ITEM ci ON p.productID = ci.productID " +
                        "JOIN CART c ON ci.cartID = c.cartID " +
                        "WHERE c.customerID = ? " +
                        "AND ci.cartID NOT IN (SELECT DISTINCT cartID FROM ORDER_ITEM)",
                new String[]{String.valueOf(customerID)}
        );
        List<Product> cartItems = new ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                Product product = new Product();
                product.setProductID(cursor.getInt(cursor.getColumnIndexOrThrow("productID")));
                product.setCategoryID(cursor.getInt(cursor.getColumnIndexOrThrow("categoryID")));
                product.setProductName(cursor.getString(cursor.getColumnIndexOrThrow("productName")));
                product.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("price")));
                product.setStock_quantity(cursor.getInt(cursor.getColumnIndexOrThrow("quantity")));
                product.setImage(cursor.getString(cursor.getColumnIndexOrThrow("image")));
                product.setBrand(cursor.getString(cursor.getColumnIndexOrThrow("brand")));
                cartItems.add(product);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return cartItems;
    }

    public void removeCartItem(int cartID, int productID) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("DELETE FROM CART_ITEM WHERE cartID = ? AND productID = ?", new Object[]{cartID, productID});
    }
}
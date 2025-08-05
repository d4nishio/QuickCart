package com.example.onlinegroceriesshoppingsystem.View;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlinegroceriesshoppingsystem.Controller.ProductController;
import com.example.onlinegroceriesshoppingsystem.Model.Customer;
import com.example.onlinegroceriesshoppingsystem.Model.Product;
import com.example.onlinegroceriesshoppingsystem.R;

import java.io.Serializable;
import java.util.List;

public class ShoppingCartActivity extends AppCompatActivity {

    private RecyclerView rvCartItems;
    private Button btnCheckout;
    private List<Product> productList;
    private CartAdapter cartAdapter;
    private TextView tvTotalPrice;
    private Customer customer;
    private int cartID;

    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        rvCartItems = findViewById(R.id.rvCartItems);
        btnCheckout = findViewById(R.id.btnCheckout);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        btnBack = findViewById(R.id.btnBack1);

        customer = (Customer) getIntent().getSerializableExtra("customer");
        if (customer == null) {
            Toast.makeText(this, "Invalid customer data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        cartID = getIntent().getIntExtra("cartID", -1);
        if (cartID == -1) {
            Toast.makeText(this, "Invalid cart ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadCartItems(customer.getCustomerID());

        btnCheckout.setOnClickListener(v -> {
            double totalPrice = calculateTotalPrice();
            Toast.makeText(this, "Total: RM" + String.format("%.2f", totalPrice), Toast.LENGTH_SHORT).show();
            Intent makeOrderIntent = new Intent(ShoppingCartActivity.this, MakeOrderActivity.class);
            makeOrderIntent.putExtra("customer", customer);
            makeOrderIntent.putExtra("productList", (Serializable) productList);
            makeOrderIntent.putExtra("totalPrice", calculateTotalPrice());
            makeOrderIntent.putExtra("cartID", cartID);
            startActivity(makeOrderIntent);
        });

        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(ShoppingCartActivity.this, HomePage.class);
            startActivity(intent);
            finish(); // Optional: Closes the current activity to prevent going back to it
        });
    }

    private void loadCartItems(int customerID) {
        ProductController productController = new ProductController(this);
        productList = productController.getCartItems(customerID);

        if (productList == null || productList.isEmpty()) {
            Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
            tvTotalPrice.setText("Total: RM 0.00");
            if (cartAdapter != null) {
                cartAdapter.notifyDataSetChanged();
            }
        } else {
            cartAdapter = new CartAdapter(productList, this::updateTotalPrice, this, cartID);
            rvCartItems.setLayoutManager(new LinearLayoutManager(this));
            rvCartItems.setAdapter(cartAdapter);
            updateTotalPrice();
        }
    }

    private double calculateTotalPrice() {
        double total = 0.0;
        for (Product product : productList) {
            total += product.getPrice() * product.getStock_quantity();
        }
        return total;
    }

    private void updateTotalPrice() {
        double totalPrice = calculateTotalPrice();
        tvTotalPrice.setText("Total: RM" + String.format("%.2f", totalPrice));
    }
}

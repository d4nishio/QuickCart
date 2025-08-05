package com.example.onlinegroceriesshoppingsystem.View;

import android.content.Intent;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlinegroceriesshoppingsystem.Controller.ProductController;
import com.example.onlinegroceriesshoppingsystem.Model.Customer;
import com.example.onlinegroceriesshoppingsystem.Model.Product;
import com.example.onlinegroceriesshoppingsystem.R;

import java.util.List;

public class HomePage extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private Spinner categorySpinner;
    private Customer customer;

    private ImageButton btnGoToCart, btnViewProfile;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_page);

        Intent intent = getIntent();
        customer = (Customer) intent.getSerializableExtra("customer");

        btnViewProfile = findViewById(R.id.btnViewProfile);
        recyclerView = findViewById(R.id.recyclerView);
        categorySpinner = findViewById(R.id.spinner);
        btnGoToCart = findViewById(R.id.btnGoToCart);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        btnViewProfile.setOnClickListener(v -> {
            Intent profileIntent = new Intent(HomePage.this, CustomerProfile.class);
            profileIntent.putExtra("customer", customer);
            startActivity(profileIntent);
        });

        btnGoToCart.setOnClickListener(v -> {
            ProductController productController = new ProductController(HomePage.this);
            int cartID = productController.getActiveCartID(customer.getCustomerID());
            if (cartID == -1) {
                Toast.makeText(HomePage.this, "No active cart found", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent cartIntent = new Intent(HomePage.this, ShoppingCartActivity.class);
            cartIntent.putExtra("customer", customer);
            cartIntent.putExtra("cartID", cartID);
            startActivity(cartIntent);
        });

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.product_categories, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);

        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, android.view.View selectedItemView, int position, long id) {
                loadProducts(position + 1);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {}
        });

        loadProducts(1);
    }

    private void loadProducts(int categoryIndex) {
        ProductController productController = new ProductController(this);
        List<Product> productList = productController.getProducts(categoryIndex);

        if (productList.isEmpty()) {
            Toast.makeText(this, "No products available", Toast.LENGTH_SHORT).show();
        } else {
            adapter = new ProductAdapter(productList, this, customer);
            recyclerView.setAdapter(adapter);
        }
    }
}
package com.example.onlinegroceriesshoppingsystem.View;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.onlinegroceriesshoppingsystem.Controller.CustomerController;
import com.example.onlinegroceriesshoppingsystem.Model.Customer;
import com.example.onlinegroceriesshoppingsystem.R;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class CustomerProfile extends AppCompatActivity {

    private ImageButton btnBack;
    private ImageView ivProfile;
    private TextView tvUsername, tvEmail;
    private Button btnPendingOrders, btnCompleteOrders;
    private RecyclerView rvOrders;

    private Button btnLogout;
    private OrderHistoryAdapter orderAdapter;
    private List<HashMap<String, String>> pendingOrders;
    private List<HashMap<String, String>> completeOrders;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize views
        btnBack = findViewById(R.id.btnBack);
        ivProfile = findViewById(R.id.ivProfile);
        tvUsername = findViewById(R.id.tvUsername);
        tvEmail = findViewById(R.id.tvEmail);
        btnPendingOrders = findViewById(R.id.btnPendingOrders);
        btnCompleteOrders = findViewById(R.id.btnCompleteOrders);
        rvOrders = findViewById(R.id.rvOrders);
        btnLogout = findViewById(R.id.btnLogout);

        // Get customer data from intent
        Customer customer = (Customer) getIntent().getSerializableExtra("customer");

        // Set profile info
        ivProfile.setImageResource(R.drawable.user_profile);
        if (customer != null) {
            tvUsername.setText(customer.getUsername());
            tvEmail.setText(customer.getEmail());
        } else {
            tvUsername.setText("Guest");
            tvEmail.setText("guest@example.com");
        }

        // Configure RecyclerView
        rvOrders.setLayoutManager(new LinearLayoutManager(this));

        // Fetch orders via controller
        CustomerController customerController = new CustomerController();
        if (customer != null) {
            pendingOrders = customerController.getCustomerOrderSummary(this, customer.getCustomerID(), "Pending");
            completeOrders = customerController.getCustomerOrderSummary(this, customer.getCustomerID(), "Paid");
        } else {
            pendingOrders = new ArrayList<>();
            completeOrders = new ArrayList<>();
        }

        final String selectedStatus = "Pending"; // Initialize with "Pending" as the default status
        // Set the adapter and pass the initial orders (Pending by default)
        orderAdapter = new OrderHistoryAdapter(pendingOrders, customer, selectedStatus);
        rvOrders.setAdapter(orderAdapter);

        // Button click listeners to switch between orders
        btnPendingOrders.setOnClickListener(v -> {
            final String selectedStatus1 = "Pending";  // Declare 'selectedStatus' as final
            // Update the adapter with pending orders
            orderAdapter.updateOrders(pendingOrders, selectedStatus1);
        });

        btnCompleteOrders.setOnClickListener(v -> {
            final String selectedStatus2 = "Paid";  // Declare 'selectedStatus' as final
            // Update the adapter with complete orders
            orderAdapter.updateOrders(completeOrders, selectedStatus2);
        });

        // Back button logic
        btnBack.setOnClickListener(v -> {
            Intent backIntent = new Intent(this, HomePage.class);
            backIntent.putExtra("customer", customer);
            startActivity(backIntent);
            finish();
        });

        btnLogout.setOnClickListener(v -> {
            // Clear login preferences
            SharedPreferences sharedPreferences = getSharedPreferences("LoginPrefs", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear(); // Clear all saved preferences
            editor.apply();

            // Redirect to CustomerLogin activity
            Intent intent = new Intent(CustomerProfile.this, CustomerLogin.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Clear activity stack
            startActivity(intent);

            // Optional: Show a message to the user
            Toast.makeText(CustomerProfile.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        });




    }
}

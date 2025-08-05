package com.example.onlinegroceriesshoppingsystem.View;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.onlinegroceriesshoppingsystem.Controller.CustomerController;
import com.example.onlinegroceriesshoppingsystem.Model.Customer;
import com.example.onlinegroceriesshoppingsystem.R;

import java.util.List;
import java.util.Map;

public class OrderDetailActivity extends AppCompatActivity {

    private RecyclerView rvProducts;
    private Button btnPayNow;
    private ImageButton btnBack;
    private TextView tvOrderDate;
    private TextView tvTotalAmount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        // Initialize views
        rvProducts = findViewById(R.id.rvProducts);
        btnPayNow = findViewById(R.id.btnPayNow);
        btnBack = findViewById(R.id.btnBack);
        tvOrderDate = findViewById(R.id.tvCartID);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);


        // Get data from the intent
        String cartID = getIntent().getStringExtra("cartID");
        Customer customer = (Customer) getIntent().getSerializableExtra("customer");
        String orderStatus = getIntent().getStringExtra("status");
        double totalAmount = getIntent().getDoubleExtra("totalAmount", 0.0); // Get total amount from intent
        int orderID = getIntent().getIntExtra("orderID", -1);
        String customerID = String.valueOf(customer.getCustomerID());

        // Fetch the products for this cartID and customerID
        List<Map<String, String>> products = fetchOrderDetails(cartID, customerID, orderStatus);

        // Set the back button click listener
        btnBack.setOnClickListener(v -> onBackPressed());

        // Handle the visibility of the payment button based on order status
        updatePaymentButtonVisibility(orderStatus);

        // Set order date (this can be fetched as well if needed)
        tvOrderDate.setText("Cart ID: " + cartID);
        tvTotalAmount.setText("Total Amount: RM" + String.format("%.2f", totalAmount));

        // Configure RecyclerView for displaying products
        rvProducts.setLayoutManager(new LinearLayoutManager(this));

        // Set the adapter for the RecyclerView
        rvProducts.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {

            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
                // Inflate the correct layout for each product item
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history_product, parent, false);
                return new ProductViewHolder(view);
            }

            @Override
            public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
                Map<String, String> product = products.get(position);  // Get the product from the list
                ProductViewHolder productHolder = (ProductViewHolder) holder;

                // Log the price to check if it's being fetched correctly
                Log.d("OrderDetailActivity", "Product Price: " + product.get("price"));
                // Convert price and quantity to appropriate types
                double price = Double.parseDouble(product.get("price"));
                int quantity = Integer.parseInt(product.get("quantity"));

                // Calculate subtotal
                double subtotal = price * quantity;

                // Bind data to the views
                productHolder.tvProductName.setText(product.get("productName"));
                productHolder.tvProductBrand.setText(product.get("brand"));
                productHolder.tvProductPrice.setText("Subtotal: $" + String.format("%.2f", subtotal));  // Display subtotal
                productHolder.tvProductQuantity.setText("Quantity: " + product.get("quantity"));
                Glide.with(OrderDetailActivity.this).load(product.get("image")).into(productHolder.ivProductImage);
            }

            @Override
            public int getItemCount() {
                return products.size();  // Return the number of products in the order
            }

            // ViewHolder for product items
            class ProductViewHolder extends RecyclerView.ViewHolder {
                TextView tvProductName, tvProductBrand, tvProductPrice, tvProductQuantity;
                ImageView ivProductImage;

                public ProductViewHolder(View itemView) {
                    super(itemView);
                    ivProductImage = itemView.findViewById(R.id.ivProductImage);
                    tvProductName = itemView.findViewById(R.id.tvProductName);
                    tvProductBrand = itemView.findViewById(R.id.tvProductBrand);
                    tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
                    tvProductQuantity = itemView.findViewById(R.id.tvProductQuantity);
                }
            }
        });

        // Set the click listener for the Pay Now button
        btnPayNow.setOnClickListener(v -> {
            Intent paymentIntent = new Intent(OrderDetailActivity.this, PaymentActivity.class);
            paymentIntent.putExtra("orderID", orderID); // Pass the correct orderID
            paymentIntent.putExtra("totalAmount", totalAmount);
            paymentIntent.putExtra("customer", customer);
            startActivity(paymentIntent);
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        // Get the updated order status from intent (if any change in status)
        String orderStatus = getIntent().getStringExtra("status");

        // Update the button visibility based on the updated order status
        updatePaymentButtonVisibility(orderStatus);
    }

    // Update the visibility of the "Pay Now" button based on order status
    private void updatePaymentButtonVisibility(String orderStatus) {
        if ("Pending".equals(orderStatus)) {
            btnPayNow.setVisibility(View.VISIBLE);  // Show Pay Now button
        } else {
            btnPayNow.setVisibility(View.GONE);  // Hide Pay Now button
        }
    }

    // Fetch the order details for a specific cartID and customerID
    private List<Map<String, String>> fetchOrderDetails(String cartID, String customerID, String status) {
        CustomerController customerController = new CustomerController(); // For now, returning a mock list
        Log.d("OrderDetailActivity", "Fetching order details for Cart ID: " + cartID + " and Customer ID: " + customerID);
        return customerController.fetchOrderDetails(this, cartID, customerID, status);  // Replace with actual fetching logic
    }
}

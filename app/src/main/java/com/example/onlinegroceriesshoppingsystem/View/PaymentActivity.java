package com.example.onlinegroceriesshoppingsystem.View;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.onlinegroceriesshoppingsystem.Controller.OrderController;
import com.example.onlinegroceriesshoppingsystem.Model.Customer;
import com.example.onlinegroceriesshoppingsystem.R;

public class PaymentActivity extends AppCompatActivity {

    private Button btnPay;
    private TextView tvTotal, tvAddress;
    private Spinner sPaymentMethod;
    private double totalAmount;
    private int orderID;
    private Customer customer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Initialize UI components
        btnPay = findViewById(R.id.btnPay);
        tvTotal = findViewById(R.id.tvTotal);
        tvAddress = findViewById(R.id.tvAddress);
        sPaymentMethod = findViewById(R.id.sPaymentMethod);

        // Populate Spinner with payment methods from strings.xml
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.payment_method,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sPaymentMethod.setAdapter(adapter);

        // Get order details from intent
        Intent intent = getIntent();
        orderID = intent.getIntExtra("orderID", -1);
        totalAmount = intent.getDoubleExtra("totalAmount", 0.0);
        customer = (Customer) intent.getSerializableExtra("customer");

        // Populate the UI with data
        tvTotal.setText("Total: RM" + String.format("%.2f", totalAmount));
        tvAddress.setText(customer.getAddress());

        btnPay.setOnClickListener(v -> processPayment());
    }

    private void processPayment() {
        String selectedPaymentMethod = sPaymentMethod.getSelectedItem().toString();

        if (selectedPaymentMethod.isEmpty()) {
            Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading indicator
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Processing payment...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        // Process payment using OrderController
        OrderController orderController = new OrderController(this);
        boolean success = orderController.addPayment(orderID, selectedPaymentMethod, totalAmount);

        progressDialog.dismiss(); // Hide loading indicator

        if (success) {
            Toast.makeText(this, "Payment successful!", Toast.LENGTH_SHORT).show();
            Intent homeIntent = new Intent(PaymentActivity.this, HomePage.class);
            homeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            homeIntent.putExtra("customer", customer);
            startActivity(homeIntent);
            finish();
        } else {
            Toast.makeText(this, "Payment failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

}

package com.example.onlinegroceriesshoppingsystem.View;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.onlinegroceriesshoppingsystem.Controller.CustomerController;
import com.example.onlinegroceriesshoppingsystem.R;

public class CustomerRegister extends AppCompatActivity {

    ImageView ivLogo;
    TextView tvRegister;
    EditText tfUsername, tfEmail, tfPhoneNum, tfAddress, tfPassword;
    Button btRegister;
    ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_register);

        // Initialize the views
        ivLogo = findViewById(R.id.ivLogo);
        ivLogo.setImageResource(R.drawable.grocery_logo);
        tvRegister = findViewById(R.id.tvRegister);
        tfUsername = findViewById(R.id.tfUsername);
        tfEmail = findViewById(R.id.tfEmail);
        tfPhoneNum = findViewById(R.id.tfPhoneNum);
        tfAddress = findViewById(R.id.tfAddress);
        tfPassword = findViewById(R.id.tfPassword);
        btRegister = findViewById(R.id.btRegister);
        btnBack = findViewById(R.id.btnBack);

        // Handle the back button click
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(CustomerRegister.this, CustomerLogin.class);
            startActivity(intent);
            finish(); // Optional: Closes the current activity to prevent going back to it
        });

        // Handle registration logic
        btRegister.setOnClickListener(v -> {
            // Get user input from the form
            String username = tfUsername.getText().toString();
            String email = tfEmail.getText().toString();
            String phoneNum = tfPhoneNum.getText().toString();
            String address = tfAddress.getText().toString();
            String password = tfPassword.getText().toString();

            // Delegate registration to the controller
            CustomerController controller = new CustomerController();
            controller.customerRegistration(CustomerRegister.this, username, email, phoneNum, address, password);
        });
    }
}

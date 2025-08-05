package com.example.onlinegroceriesshoppingsystem.View;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.onlinegroceriesshoppingsystem.Controller.CustomerController;
import com.example.onlinegroceriesshoppingsystem.R;

public class CustomerLogin extends AppCompatActivity {

    EditText tfUsername, tfPassword;
    CheckBox cbLogin;
    Button btLogin;
    TextView tvNotRegistered;
    ImageView ivLogo;

    private static final String PREFS_NAME = "LoginPrefs";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_KEEP_LOGGED_IN = "keepLoggedIn";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_login);

        tfUsername = findViewById(R.id.tfUsername);
        tfPassword = findViewById(R.id.tfPassword);
        cbLogin = findViewById(R.id.cbLogin);
        btLogin = findViewById(R.id.btRegister);
        tvNotRegistered = findViewById(R.id.tvNotRegistered);
        ivLogo = findViewById(R.id.ivLogo);
        ivLogo.setImageResource(R.drawable.grocery_logo);

        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // Check if the user is already logged in
        if (sharedPreferences.getBoolean(KEY_KEEP_LOGGED_IN, false)) {
            String username = sharedPreferences.getString(KEY_USERNAME, "");
            String password = sharedPreferences.getString(KEY_PASSWORD, "");
            CustomerController controller = new CustomerController();
            controller.customerLogin(CustomerLogin.this, username, password);
        }

        btLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = tfUsername.getText().toString();
                String password = tfPassword.getText().toString();

                if (cbLogin.isChecked()) {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString(KEY_USERNAME, username);
                    editor.putString(KEY_PASSWORD, password);
                    editor.putBoolean(KEY_KEEP_LOGGED_IN, true);
                    editor.apply();
                }

                CustomerController controller = new CustomerController();
                controller.customerLogin(CustomerLogin.this, username, password);
            }
        });

        tvNotRegistered.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CustomerLogin.this, CustomerRegister.class);
                startActivity(intent);
            }
        });
    }
}

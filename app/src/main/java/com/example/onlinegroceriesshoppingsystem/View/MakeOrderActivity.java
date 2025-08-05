package com.example.onlinegroceriesshoppingsystem.View;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlinegroceriesshoppingsystem.Controller.OrderController;
import com.example.onlinegroceriesshoppingsystem.Model.Customer;
import com.example.onlinegroceriesshoppingsystem.Model.Order;
import com.example.onlinegroceriesshoppingsystem.Model.Product;
import com.example.onlinegroceriesshoppingsystem.R;

import java.util.List;

public class MakeOrderActivity extends AppCompatActivity {

    private RecyclerView rvOrderItems;
    private EditText etAddress;
    private TextView tvTotalPrice;
    private Button btnPayment;
    private List<Product> productList;
    private Customer customer;
    private double totalPrice;
    private int cartID;
    private Button btnPinLocationMap;
    private static final int MAP_REQUEST_CODE = 1;

    private ImageButton btnBack;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_make_order);

        rvOrderItems = findViewById(R.id.rvOrderItems);
        etAddress = findViewById(R.id.etAddress);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        btnPayment = findViewById(R.id.btnPayment);
        btnPinLocationMap = findViewById(R.id.btnPinLocation);
        btnBack=findViewById(R.id.btnBack2);

        Intent intent = getIntent();
        customer = (Customer) intent.getSerializableExtra("customer");
        productList = (List<Product>) intent.getSerializableExtra("productList");
        totalPrice = intent.getDoubleExtra("totalPrice", 0.0);
        cartID = intent.getIntExtra("cartID", -1);

        tvTotalPrice.setText("Total: RM" + String.format("%.2f", totalPrice));
        etAddress.setText(customer.getAddress());

        OrderAdapter orderAdapter = new OrderAdapter(productList);
        rvOrderItems.setLayoutManager(new LinearLayoutManager(this));
        rvOrderItems.setAdapter(orderAdapter);

        btnPinLocationMap.setOnClickListener(v -> {
            Intent mapIntent = new Intent(MakeOrderActivity.this, MapsActivity.class);
            startActivityForResult(mapIntent, MAP_REQUEST_CODE);
        });

        btnPayment.setOnClickListener(v -> {
            Order order = new Order();
            order.setDeliveryAddress(etAddress.getText().toString());
            order.setTotalAmount(totalPrice);
            order.setOrderStatus("Pending");
            order.setProductList(productList);

            OrderController orderController = new OrderController(this);
            boolean success = orderController.placeOrder(order, customer.getCustomerID(), cartID);

            if (success) {
                Toast.makeText(MakeOrderActivity.this, "Order placed successfully!", Toast.LENGTH_SHORT).show();
                Intent paymentIntent = new Intent(MakeOrderActivity.this, PaymentActivity.class);
                paymentIntent.putExtra("orderID", cartID); // Assuming cartID is used as orderID
                paymentIntent.putExtra("totalAmount", totalPrice);
                paymentIntent.putExtra("customer", customer);
                startActivity(paymentIntent);
                finish();
            } else {
                Toast.makeText(MakeOrderActivity.this, "Failed to place order. Please try again.", Toast.LENGTH_SHORT).show();
            }

        });

        btnBack.setOnClickListener(v -> {
            onBackPressed();
        });

       

    }

    // Handle the returned address from MapsActivity
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == MAP_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            String selectedAddress = data.getStringExtra("selectedAddress");
            if (selectedAddress != null) {
                etAddress.setText(selectedAddress);
            }
        }
    }
}
package com.example.onlinegroceriesshoppingsystem.View;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.onlinegroceriesshoppingsystem.Controller.OrderController;
import com.example.onlinegroceriesshoppingsystem.Model.Customer;
import com.example.onlinegroceriesshoppingsystem.R;
import java.util.HashMap;
import java.util.List;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.OrderHistoryViewHolder> {

    private List<HashMap<String, String>> orders;
    private Customer customer; // Store the customer model
    private String status;  // Store the status ("Pending" or "Paid")



    public OrderHistoryAdapter(List<HashMap<String, String>> orders, Customer customer, String status) {
        this.orders = orders;
        this.customer = customer;
        this.status = status;
    }



    @NonNull
    @Override
    public OrderHistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_group, parent, false);
        return new OrderHistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderHistoryViewHolder holder, int position) {
        HashMap<String, String> order = orders.get(position);

        holder.tvCartID.setText("Cart ID: " + order.get("cartID"));
        holder.tvOrderDate.setText("Order Date: " + order.get("orderDate"));

        // Handle item click
        holder.itemView.setOnClickListener(v -> {
            String cartID = order.get("cartID");
            OrderController orderController = new OrderController(holder.itemView.getContext());
            int orderID = orderController.getOrderIDByCartID(cartID);
            double totalAmount = orderController.getTotalAmountByCartID(cartID);

            // Create an intent to pass cartID, customer model, and total amount
            Intent intent = new Intent(holder.itemView.getContext(), OrderDetailActivity.class);
            intent.putExtra("cartID", cartID); // Pass cartID
            intent.putExtra("orderID", orderID); // Pass cartID
            intent.putExtra("customer", customer); // Pass Customer model
            intent.putExtra("status", status); // Pass the status to OrderDetailActivity
            intent.putExtra("totalAmount", totalAmount); // Pass total amount
            holder.itemView.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public void updateOrders(List<HashMap<String, String>> newOrders, String status) {
        this.orders = newOrders;
        this.status = status;
        notifyDataSetChanged();
    }

    public static class OrderHistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvCartID, tvOrderDate;

        public OrderHistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCartID = itemView.findViewById(R.id.tvCartID);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
        }
    }
}

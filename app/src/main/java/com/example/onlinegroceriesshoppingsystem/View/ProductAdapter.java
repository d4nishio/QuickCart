package com.example.onlinegroceriesshoppingsystem.View;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.onlinegroceriesshoppingsystem.Controller.ProductController;
import com.example.onlinegroceriesshoppingsystem.Model.Customer;
import com.example.onlinegroceriesshoppingsystem.Model.Product;
import com.example.onlinegroceriesshoppingsystem.R;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList;
    private Context context;
    private Customer customer;


    public ProductAdapter(List<Product> productList, Context context, Customer customer) {

        this.productList = productList;
        this.context = context;
        this.customer = customer;

    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        // Set product name and price
        holder.productName.setText(product.getProductName());
        holder.productPrice.setText(String.format("RM%.2f", product.getPrice()));

        // Load product image from URL using Glide
        Glide.with(holder.itemView.getContext())
                .load(product.getImage()) // Assuming product.getImageUrl() returns the HTTPS URL of the image
                .placeholder(R.drawable.ic_launcher_background) // Optional placeholder while loading
                .error(R.drawable.ic_launcher_background) // Optional error image
                .into(holder.productImage);

        holder.btnPlus.setOnClickListener(v -> {
            int quantity = Integer.parseInt(holder.tvQuantity.getText().toString());
            holder.tvQuantity.setText(String.valueOf(++quantity));
        });

        holder.btnMinus.setOnClickListener(v -> {
            int quantity = Integer.parseInt(holder.tvQuantity.getText().toString());
            if (quantity > 1) {
                holder.tvQuantity.setText(String.valueOf(--quantity));
            }
        });

        holder.btnAddToCart.setOnClickListener(v -> {
            int quantity = Integer.parseInt(holder.tvQuantity.getText().toString());
            addToCart(product, quantity);
        });
    }

    @Override
    public int getItemCount() {

        return productList.size();
    }

    private void addToCart(Product product, int quantity) {
        if (customer == null) {
            Toast.makeText(context, "Please log in to add items to the cart", Toast.LENGTH_SHORT).show();
            return;
        }
        ProductController productController = new ProductController(context);
        productController.addToCart(product, quantity, customer);
        Toast.makeText(context, "Added to cart", Toast.LENGTH_SHORT).show();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView productName, productPrice, tvQuantity;
        ImageView productImage;
        Button btnPlus, btnMinus, btnAddToCart;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.tvProductname);
            productPrice = itemView.findViewById(R.id.tvProductprice);
            productImage = itemView.findViewById(R.id.piProduct);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnAddToCart = itemView.findViewById(R.id.btnAdd);
        }
    }
}

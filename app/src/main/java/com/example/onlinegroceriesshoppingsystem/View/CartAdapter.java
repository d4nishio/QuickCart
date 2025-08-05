package com.example.onlinegroceriesshoppingsystem.View;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.onlinegroceriesshoppingsystem.Controller.ProductController;
import com.example.onlinegroceriesshoppingsystem.Model.Product;
import com.example.onlinegroceriesshoppingsystem.R;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private List<Product> productList;
    private Runnable updateTotalPriceCallback;
    private ProductController productController;
    private int cartID;
    private Context context;

    public CartAdapter(List<Product> productList, Runnable updateTotalPriceCallback, Context context, int cartID) {
        this.productList = productList;
        this.updateTotalPriceCallback = updateTotalPriceCallback;
        this.productController = new ProductController(context);
        this.cartID = cartID;
        this.context = context;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.tvProductName.setText(product.getProductName());
        holder.tvProductPrice.setText("Price: RM" + String.format("%.2f", product.getPrice()));
        holder.tvQuantity.setText(String.valueOf(product.getStock_quantity()));

        double totalPrice = product.getPrice() * product.getStock_quantity();
        holder.tvTotalPrice.setText("Total: RM" + String.format("%.2f", totalPrice));

        Glide.with(holder.itemView.getContext()).load(product.getImage()).into(holder.ivProductImage);

        holder.btnPlus.setOnClickListener(v -> {
            int newQuantity = product.getStock_quantity() + 1;
            product.setStock_quantity(newQuantity);
            holder.tvQuantity.setText(String.valueOf(newQuantity));
            holder.tvTotalPrice.setText("Total: RM" + String.format("%.2f", product.getPrice() * newQuantity));
            productController.updateCartItemQuantity(cartID, product.getProductID(), newQuantity);
            notifyItemChanged(position);
            updateTotalPriceCallback.run();
        });

        holder.btnMinus.setOnClickListener(v -> {
            if (product.getStock_quantity() > 1) {
                int newQuantity = product.getStock_quantity() - 1;
                product.setStock_quantity(newQuantity);
                holder.tvQuantity.setText(String.valueOf(newQuantity));
                holder.tvTotalPrice.setText("Total: RM" + String.format("%.2f", product.getPrice() * newQuantity));
                productController.updateCartItemQuantity(cartID, product.getProductID(), newQuantity);
                notifyItemChanged(position);
                updateTotalPriceCallback.run();
            } else {
                // Show confirmation dialog to remove the item
                new AlertDialog.Builder(context)
                        .setTitle("Remove Item")
                        .setMessage("Do you want to remove this item from the cart?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            productList.remove(position);
                            productController.removeCartItem(cartID, product.getProductID());
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, productList.size());
                            updateTotalPriceCallback.run();
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvProductPrice, tvQuantity, tvTotalPrice;
        ImageView ivProductImage;
        Button btnMinus, btnPlus;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvTotalPrice = itemView.findViewById(R.id.tvTotalPrice);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
        }
    }
}
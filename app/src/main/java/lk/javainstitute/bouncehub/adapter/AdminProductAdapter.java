package lk.javainstitute.bouncehub.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

import lk.javainstitute.bouncehub.ProductRegisterActivity;
import lk.javainstitute.bouncehub.R;
import lk.javainstitute.bouncehub.model.Admin;
import lk.javainstitute.bouncehub.model.AdminProduct;
import lk.javainstitute.bouncehub.model.Category;
import lk.javainstitute.bouncehub.model.Product;

public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.AdminProductViewHolder>{

    ArrayList<AdminProduct> adminProducts;
    Context context;
    public AdminProductAdapter(ArrayList<AdminProduct> adminProducts, Context context) {
        this.adminProducts = adminProducts;
        this.context = context;
    }

    @NonNull
    @Override
    public AdminProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View inflatedView = inflater.inflate(R.layout.admin_product_item, parent,false);

        AdminProductViewHolder adminProductViewHolder = new AdminProductViewHolder(inflatedView);

        return adminProductViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull AdminProductViewHolder holder, int position) {
        AdminProduct adminProduct = adminProducts.get(position);


        // Set the product name and price
        holder.textViewProductName.setText(adminProduct.getProductName());
        holder.textViewProductPrice.setText(adminProduct.getProductPrice());

        // Load the product image using Glide
        String imageUrl = adminProduct.getProductImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(holder.imageViewProduct.getContext())
                    .load(imageUrl)  // Optional error image when the image fails to load
                    .into(holder.imageViewProduct);
        }

        // Handle Update button click
        holder.updateProduct.setOnClickListener(view -> {
            Intent intent = new Intent(context, ProductRegisterActivity.class);
            intent.putExtra("productName", adminProduct.getProductName());
            intent.putExtra("productPrice", adminProduct.getProductPrice());
            intent.putExtra("productImageUrl", adminProduct.getProductImageUrl());

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return adminProducts.size();
    }

    public void deleteItem(int position) {
        adminProducts.remove(position);
        notifyItemRemoved(position);
    }

    static class AdminProductViewHolder extends RecyclerView.ViewHolder{

        ImageView imageViewProduct;
        TextView textViewProductName;
        TextView textViewProductPrice;
        Button updateProduct;


        public AdminProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewProduct = itemView.findViewById(R.id.imageView14);
            textViewProductName = itemView.findViewById(R.id.textView47);
            textViewProductPrice = itemView.findViewById(R.id.textView48);
            updateProduct = itemView.findViewById(R.id.button15);
        }
    }
}

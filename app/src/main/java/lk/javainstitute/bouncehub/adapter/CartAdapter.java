package lk.javainstitute.bouncehub.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

import lk.javainstitute.bouncehub.CartActivity;
import lk.javainstitute.bouncehub.R;
import lk.javainstitute.bouncehub.model.AdminProduct;
import lk.javainstitute.bouncehub.model.Cart;
import lk.javainstitute.bouncehub.model.CartManager;
import lk.javainstitute.bouncehub.model.Product;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder>{
    ArrayList<Product> cartProducts;
    Context context;
    CartActivity cartActivity;

    public CartAdapter(Context context, ArrayList<Product> cartProductList, CartActivity cartActivity) {
        this.context = context;
        this.cartProducts = cartProductList;
        this.cartActivity = cartActivity;
    }


    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.cart_item, parent, false);

        CartViewHolder cartViewHolder = new CartViewHolder(view);

        return cartViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Product addToCart = cartProducts.get(position);

        // Set the product name and price
        holder.textViewCartName.setText(addToCart.getName());
        holder.textViewCartPrice.setText("LKR" + addToCart.getPrice());
        holder.textViewCartQty.setText(String.valueOf(addToCart.getQuantity()));
//
//        holder.textViewTotal.setText("LKR" + addToCart.getPrice());


        // Load the product image using Glide
        String imageUrl = addToCart.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(holder.imageViewCart.getContext())
                    .load(imageUrl)  // Optional error image when the image fails to load
                    .into(holder.imageViewCart);
        }
        // Update total price


        holder.incrementButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = holder.getAdapterPosition();  // Get the current position dynamically
                if (currentPosition != RecyclerView.NO_POSITION) {
                    Product prod = cartProducts.get(currentPosition);
                    prod.setQuantity(prod.getQuantity() + 1);
                    CartManager.getInstance().saveCartToPreferences(context);
                    holder.textViewCartQty.setText(String.valueOf(prod.getQuantity()));
                    cartActivity.updateTotalPrice();
                    notifyItemChanged(currentPosition);

                }
            }
        });

        holder.decrementButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = holder.getAdapterPosition();  // Get the current position dynamically
                if (currentPosition != RecyclerView.NO_POSITION) {
                    Product prod = cartProducts.get(currentPosition);
                    if (prod.getQuantity() > 1) {
                        prod.setQuantity(prod.getQuantity() - 1);
                        CartManager.getInstance().saveCartToPreferences(context);
                        holder.textViewCartQty.setText(String.valueOf(prod.getQuantity()));
                        cartActivity.updateTotalPrice();
                        notifyItemChanged(currentPosition);
                    }
                }
            }
        });
        holder.deleteCart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = holder.getAdapterPosition();  // Get the current position dynamically

                if (currentPosition != RecyclerView.NO_POSITION) {
                    Product prod = cartProducts.get(currentPosition);

                    // Remove from local list
                    cartProducts.remove(currentPosition);

                    // Remove from CartManager
                    CartManager.getInstance().removeProductFromCart(prod);
                    CartManager.getInstance().saveCartToPreferences(context);

                    // Notify adapter & update RecyclerView
                    notifyItemRemoved(currentPosition);
                    notifyItemRangeChanged(currentPosition, cartProducts.size()); // Shift item positions

                    // Update total price in CartActivity
                    cartActivity.updateTotalPrice();
                }
            }
        });

    }

    @Override
    public int getItemCount() {
        return cartProducts.size();
    }

    // Calculate total price

    static class CartViewHolder extends RecyclerView.ViewHolder{
        ImageView imageViewCart;
        TextView textViewCartName;
        TextView textViewCartPrice;
        TextView textViewCartQty;
        ImageButton incrementButton;
        ImageButton decrementButton;
        ImageButton deleteCart;
       public CartViewHolder(@NonNull View itemView) {
           super(itemView);
           imageViewCart = itemView.findViewById(R.id.imageView19);
           textViewCartName = itemView.findViewById(R.id.textView60);
           textViewCartPrice = itemView.findViewById(R.id.textView61);
           textViewCartQty = itemView.findViewById(R.id.textView64);
           incrementButton = itemView.findViewById(R.id.imageButton9);
           decrementButton = itemView.findViewById(R.id.imageButton8);
           deleteCart = itemView.findViewById(R.id.imageButton6);
       }
   }

}

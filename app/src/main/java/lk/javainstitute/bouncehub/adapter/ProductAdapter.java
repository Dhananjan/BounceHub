package lk.javainstitute.bouncehub.adapter;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

import lk.javainstitute.bouncehub.R;
import lk.javainstitute.bouncehub.RecyclerViewInterface;
import lk.javainstitute.bouncehub.SingleProductActivity;
import lk.javainstitute.bouncehub.model.CartManager;
import lk.javainstitute.bouncehub.model.Category;
import lk.javainstitute.bouncehub.model.Product;

public class ProductAdapter  extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder>{

    private  final RecyclerViewInterface recyclerViewInterface;
    ArrayList<Product> productArrayList;
    Context context;

    public ProductAdapter(ArrayList<Product> productArrayList, RecyclerViewInterface recyclerViewInterface, Context context) {
        this.productArrayList = productArrayList;
        this.recyclerViewInterface = recyclerViewInterface;
        this.context = context;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View inflatedView = inflater.inflate(R.layout.product_item, parent,false);

        ProductViewHolder productViewHolder = new ProductViewHolder(inflatedView, recyclerViewInterface);

        return productViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {


        Product product1 = productArrayList.get(position); // Get first product
        Product product2 = position * 2 + 1 < productArrayList.size() ? productArrayList.get(position * 2 + 1) : null; // Get second product (check if it exists)

        // Bind data for product 1
        holder.productName1.setText(product1.getName());
        holder.productCategory1.setText(product1.getCategory());
        holder.productPrice1.setText("Rs" + product1.getPrice());

        // Load image from Firebase Storage for product 1 using Glide
        Glide.with(holder.itemView.getContext())
                .load(product1.getImageUrl())  // URL of the image
                .into(holder.productImage1);

        holder.buttonView1.setOnClickListener(v -> {
            CartManager.getInstance().addProductToCart(product1);
            CartManager.getInstance().saveCartToPreferences(context);
        });

        // If second product exists, bind its data
        if (product2 != null) {
            holder.productName2.setText(product2.getName());
            holder.productCategory2.setText(product2.getCategory());
            holder.productPrice2.setText("Rs" + product2.getPrice());

            // Load image from Firebase Storage for product 2 using Glide
            Glide.with(holder.itemView.getContext())
                    .load(product2.getImageUrl())  // URL of the image
                    .into(holder.productImage2);

            holder.buttonView2.setOnClickListener(v -> {
                CartManager.getInstance().addProductToCart(product2);
                CartManager.getInstance().saveCartToPreferences(context);
            });
        } else {
            // Hide second product views if no second product
            holder.productImage2.setVisibility(View.GONE);
            holder.productName2.setVisibility(View.GONE);
            holder.productPrice2.setVisibility(View.GONE);
            holder.buttonView2.setVisibility(View.GONE);
        }


    }

    @Override
    public int getItemCount() {
        return (int) Math.ceil(productArrayList.size() / 2.0);
    }
    public void searchDataList(ArrayList<Product> searchList){
        productArrayList = searchList;
        notifyDataSetChanged();
    }
    public static class ProductViewHolder extends RecyclerView.ViewHolder{

        // First product views
        ImageView productImage1;
        TextView productName1;
        TextView productCategory1;
        TextView productPrice1;
        ImageButton buttonView1;

        // Second product views
        ImageView productImage2;
        TextView productName2;
        TextView productCategory2;
        TextView productPrice2;
        ImageButton buttonView2;

        public ProductViewHolder(@NonNull View itemView, RecyclerViewInterface recyclerViewInterface) {
            super(itemView);

            productImage1 = itemView.findViewById(R.id.imageView9);
            productName1 = itemView.findViewById(R.id.textViewproName);
            productCategory1 = itemView.findViewById(R.id.textView26);
            productPrice1 = itemView.findViewById(R.id.textView27);
            buttonView1 =itemView.findViewById(R.id.imageButton2);

            productImage2 = itemView.findViewById(R.id.imageView12);
            productName2 = itemView.findViewById(R.id.textViewproName2);
            productCategory2 = itemView.findViewById(R.id.textView28);
            productPrice2 = itemView.findViewById(R.id.textView29);
            buttonView2 =itemView.findViewById(R.id.imageButton3);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (recyclerViewInterface != null){
                        int pos = getAdapterPosition();

                        if (pos != RecyclerView.NO_POSITION){
                            recyclerViewInterface.onItemClick(pos);
                        }
                    }
                }
            });
        }
    }
}

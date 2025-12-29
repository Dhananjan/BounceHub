package lk.javainstitute.bouncehub.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.appcheck.internal.RetryManager;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

import lk.javainstitute.bouncehub.R;
import lk.javainstitute.bouncehub.model.Cart;
import lk.javainstitute.bouncehub.model.CartManager;
import lk.javainstitute.bouncehub.model.Product;
import lk.javainstitute.bouncehub.model.Return;

public class ReturnAdapter extends RecyclerView.Adapter<ReturnAdapter.ReturnViewHolder>{
    ArrayList<Return> returnArrayList;
    Context context;

    public ReturnAdapter(ArrayList<Return> returnArrayList, Context context) {
        this.returnArrayList = returnArrayList;
        this.context = context;
    }

    @NonNull
    @Override
    public ReturnViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View inflatedView = inflater.inflate(R.layout.return_item, parent,false);
        ReturnAdapter.ReturnViewHolder returnViewHolder = new ReturnAdapter.ReturnViewHolder(inflatedView);
        return returnViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ReturnViewHolder holder, int position) {
        Return returnProduct = returnArrayList.get(position);

        // Set the product name and price
        holder.textView1.setText(returnProduct.getName());
        holder.textView2.setText(String.valueOf(returnProduct.getQty()));
//
//        holder.textViewTotal.setText("LKR" + addToCart.getPrice());


        // Load the product image using Glide
        Glide.with(holder.imageView1.getContext())
                .load(returnProduct.getImageUrl())
                .into(holder.imageView1);

        holder.deleteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = holder.getAdapterPosition();  // Get the current position dynamically

                if (currentPosition != RecyclerView.NO_POSITION) {
                    Return returnProduct = returnArrayList.get(currentPosition);

                    if (returnProduct != null) {
                        // Remove from local list
                        returnArrayList.remove(currentPosition);

                        // Notify adapter & update RecyclerView
                        notifyItemRemoved(currentPosition);
                        notifyItemRangeChanged(currentPosition, returnArrayList.size()); // Shift item positions

                        deleteItemFromFirestore(returnProduct, currentPosition);

                    }
                }
            }
        });


    }

    @Override
    public int getItemCount() {
        return returnArrayList.size();
    }
    private void deleteItemFromFirestore(Return item, int position) {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        // Firestore: Find & delete item
        firestore.collection("return")
                .whereEqualTo("name", item.getName()) // Ensure correct document selection
                .whereEqualTo("qty", item.getQty())   // Matching by quantity
                .whereEqualTo("imageUrl", item.getImageUrl()) // Matching by image URL
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (DocumentSnapshot document : queryDocumentSnapshots) {
                            firestore.collection("return").document(document.getId())
                                    .delete()
                                    .addOnSuccessListener(aVoid -> {
                                        // Remove from local list & update RecyclerView
                                        returnArrayList.remove(position);
                                        notifyItemRemoved(position);
                                        notifyItemRangeChanged(position, returnArrayList.size());
                                        Log.i("ReturnAdapter", "Item deleted successfully");
                                    })
                                    .addOnFailureListener(e ->
                                            Log.e("ReturnAdapter", "Error deleting item", e)
                                    );
                        }
                    }
                })
                .addOnFailureListener(e ->
                        Log.e("ReturnAdapter", "Error finding document", e)
                );
    }


    static class ReturnViewHolder extends RecyclerView.ViewHolder{

        ImageView imageView1;
        TextView textView1;
        TextView textView2;
        ImageButton deleteBtn;

        public ReturnViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView1 = itemView.findViewById(R.id.imageView22);
            textView1 = itemView.findViewById(R.id.textView45);
            textView2 = itemView.findViewById(R.id.textView73);
            deleteBtn = itemView.findViewById(R.id.imageButtonReturn);

        }
    }
}

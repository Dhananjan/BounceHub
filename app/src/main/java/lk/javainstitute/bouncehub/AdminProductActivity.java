package lk.javainstitute.bouncehub;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;

import lk.javainstitute.bouncehub.adapter.AdminProductAdapter;
import lk.javainstitute.bouncehub.model.AdminProduct;

public class AdminProductActivity extends AppCompatActivity {
    FirebaseFirestore firestore = FirebaseFirestore.getInstance();
    ArrayList<AdminProduct> adminProducts;
    AdminProductAdapter adminProductAdapter;
    RecyclerView recyclerView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_product);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Recycler View
        recyclerView = findViewById(R.id.recyclerViewProductAdmin);


        adminProducts = new ArrayList<>();

        adminProductAdapter = new AdminProductAdapter(adminProducts,this);

        firestore.collection("product").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            QuerySnapshot documentSnapshots = task.getResult();
                            for (DocumentSnapshot document : documentSnapshots) {
                                // Fetch product name, price, and image URL
                                String productName = String.valueOf(document.get("name"));
                                String productPrice = String.valueOf(document.get("price"));
                                String productImageUrl = String.valueOf(document.get("image_url"));

                                // Add the product to the list
                                adminProducts.add(new AdminProduct(productName, productPrice, productImageUrl));
                            }
                            // Notify adapter to refresh the data
                            adminProductAdapter.notifyDataSetChanged();
                        }
                        Log.i("App-bouncehub", "Product recyclerview is Done");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.i("App-bouncehub", "Product recyclerview went wrong");
                    }
                });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adminProductAdapter);


        Button buttonToDashboard = findViewById(R.id.button11);
        buttonToDashboard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminProductActivity.this, AdminHomeActivity.class);
                startActivity(intent);
                finish();
            }
        });
        Button buttonToUser = findViewById(R.id.button230);
        buttonToUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminProductActivity.this, ContactSupportActivity.class);
                startActivity(intent);
                finish();
            }
        });

        Button buttonToProduct= findViewById(R.id.buttonRegisterProduct);
        buttonToProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminProductActivity.this, ProductRegisterActivity.class);
                startActivity(intent);
                finish();
            }
        });

        //Delete swiper
//        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.Callback() {
//            @Override
//            public int getMovementFlags(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
//                return makeMovementFlags(0,ItemTouchHelper.LEFT);
//
//            }
//
//            @Override
//            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
//                return false;
//
//            }
//
//            @Override
//            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
//                //Delete Admin Product
//                String productId = viewHolder.itemView.getTag().toString();
//                firestore.collection("product").document(productId).delete()
//                        .addOnSuccessListener(new OnSuccessListener<Void>() {
//                            @Override
//                            public void onSuccess(Void unused) {
//                                Toast.makeText(AdminProductActivity.this, "This Product is Deleted",Toast.LENGTH_SHORT).show();
//                            }
//                        })
//                        .addOnFailureListener(new OnFailureListener() {
//                            @Override
//                            public void onFailure(@NonNull Exception e) {
//                                Toast.makeText(AdminProductActivity.this, "This Product can not delete.",Toast.LENGTH_SHORT).show();
//                            }
//                        });
//                new AlertDialog.Builder(AdminProductActivity.this)
//                        .setTitle("Bounce Hub")
//                        .setMessage("Product has been deleted.")
//                        .setIcon(R.drawable.check)
//                        .setOnDismissListener(new DialogInterface.OnDismissListener() {
//                            @Override
//                            public void onDismiss(DialogInterface dialog) {
//                            }
//                        })
//                        .show();
//
//            }
//        });
//        itemTouchHelper.attachToRecyclerView(recyclerView);
        enableSwipeToDelete();


    }

    private void enableSwipeToDelete() {
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                AdminProduct product = adminProducts.get(position);
                String productName = product.getProductName();

                // Show confirmation dialog
                new AlertDialog.Builder(AdminProductActivity.this)
                        .setTitle("Delete Product")
                        .setMessage("Are you sure you want to delete this product?")
                        .setIcon(R.drawable.mark)
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                deleteProduct(productName, position);
                            }
                        })
                        .setNegativeButton("No", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                adminProductAdapter.notifyItemChanged(position); // Restore item if cancelled
                            }
                        })
                        .show();
            }
        });
        itemTouchHelper.attachToRecyclerView(recyclerView);
    }

    private void deleteProduct(String productId, int position) {
        firestore.collection("product").document(productId).delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        adminProducts.remove(position); // Remove from list
                        adminProductAdapter.notifyItemRemoved(position); // Update RecyclerView
                        Toast.makeText(AdminProductActivity.this, "Product deleted successfully", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(AdminProductActivity.this, "Failed to delete product", Toast.LENGTH_SHORT).show();
                        adminProductAdapter.notifyItemChanged(position); // Restore item if delete fails
                    }
                });
    }
}
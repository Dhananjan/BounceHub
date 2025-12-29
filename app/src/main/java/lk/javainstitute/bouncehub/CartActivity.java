package lk.javainstitute.bouncehub;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Filter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.HashMap;

import lk.javainstitute.bouncehub.adapter.CartAdapter;
import lk.javainstitute.bouncehub.adapter.CategoryAdapter;
import lk.javainstitute.bouncehub.model.Cart;
import lk.javainstitute.bouncehub.model.CartManager;
import lk.javainstitute.bouncehub.model.Category;
import lk.javainstitute.bouncehub.model.Product;

public class CartActivity extends AppCompatActivity  {
    DrawerLayout drawerLayout;
    ImageView menu;
    LinearLayout home, shop, cart, profile, location;
    Button btnCheckout;
    ArrayList<Product> cartProducts;
    CartAdapter cartAdapter;
     TextView textViewTotalPrice;
    TextView textView;
//    TextView textViewCheckOut;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cart);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
        drawerLayout = findViewById(R.id.drawerLayout);
        menu = findViewById(R.id.menu);
        home = findViewById(R.id.home);
        shop = findViewById(R.id.shop);
        cart = findViewById(R.id.cart);
        profile = findViewById(R.id.profile);
        location = findViewById(R.id.location);

        menu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openDrawer(drawerLayout);
            }
        });
        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(CartActivity.this, NavDrawerActivity.class);
            }
        });
        shop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(CartActivity.this, ShopActivity.class);
            }
        });
        cart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                recreate();
            }
        });
        profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(CartActivity.this, ProfileActivity.class);
            }
        });
        location.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(CartActivity.this, LocationActivity.class);
            }
        });

        SharedPreferences sharedPreferences = getSharedPreferences("UserData", MODE_PRIVATE);
        String name = sharedPreferences.getString("name", "Default Name");
        String mobile = sharedPreferences.getString("mobile", "Default Mobile");
        String city = sharedPreferences.getString("city", "Default City");
        String email = sharedPreferences.getString("email", "Default Email");
        String username = sharedPreferences.getString("username", "Default Username");
        String password = sharedPreferences.getString("password", "Default Password");

        // Find the UI components to display the data
        TextView nameTextView = findViewById(R.id.textView9);
//        TextView mobileTextView = findViewById(R.id.textView21);
//        TextView cityTextView = findViewById(R.id.cityTextView);
        TextView emailTextView = findViewById(R.id.textView11);
//        TextView usernameTextView = findViewById(R.id.usernameTextView);

        // Set the user data to the TextViews
        nameTextView.setText(name);
//        mobileTextView.setText(mobile);
//        cityTextView.setText(city);
        emailTextView.setText(email);
//        usernameTextView.setText(username);



        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        TextView textViewDeliveryFee = findViewById(R.id.textView62);

        //Image button
        ImageButton button = findViewById(R.id.imageButtonShop);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CartActivity.this, ShopActivity.class);
                startActivity(intent);
                finish();
            }
        });



        //recycler view
        RecyclerView recyclerView = findViewById(R.id.recyclerViewCart);

        textViewTotalPrice = findViewById(R.id.textView54);
        textView = findViewById(R.id.textView66);
//        textViewCheckOut = findViewById(R.id.textView69);

        // Load cart from preferences
        CartManager.getInstance().loadCartFromPreferences(this);
        cartProducts = CartManager.getInstance().getCartProducts();

        cartAdapter = new CartAdapter(this, cartProducts,this);
        cartAdapter.notifyDataSetChanged();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new CartAdapter(this, CartManager.getInstance().getCartProducts(),this
        ));


        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(cartAdapter);
        cartAdapter.notifyDataSetChanged();
        updateTotalPrice();




        firestore.collection("user")
                .where(Filter.and(
                        Filter.and(
                                Filter.equalTo("city", "Biyagama")
                        )
                )).get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()){
                            textViewDeliveryFee.setText("Rs 00.00");
                        }else {
                            textViewDeliveryFee.setText("Rs 200.00");
                        }
                    }
                });

        //button checkout
        Button btnCheckout = findViewById(R.id.button16);
        btnCheckout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get total price from TextView
                String totalAmount = textViewTotalPrice.getText().toString().trim();

                // Debugging: Print to log
                Log.d("CartActivity", "Total Amount Passed: " + totalAmount);

                // Create an intent and pass total price as extra
                Intent intent = new Intent(CartActivity.this, PaymentAddressActivity.class);
                intent.putExtra("TOTAL_AMOUNT", totalAmount);

                startActivity(intent);

            }
        });
    }
    public void updateTotalPrice() {
        double total = CartManager.getInstance().getTotalPrice();
        textViewTotalPrice.setText("Total: LKR " + String.format("%.2f", total));
        textView.setText("Total: LKR " + String.format("%.2f", total));
//        textViewCheckOut.setText("Total: LKR " + String.format("%.2f", total));
    }
    public static  void openDrawer(DrawerLayout drawerLayout){
        drawerLayout.openDrawer(GravityCompat.START);
    }

    public static void closeDrawer(DrawerLayout drawerLayout){
        if (drawerLayout.isDrawerOpen(GravityCompat.START)){
            drawerLayout.closeDrawer(GravityCompat.START);
        }
    }
    public static void redirectActivity(Activity activity, Class secondActivity){
        Intent intent = new Intent(activity, secondActivity);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(intent);
        activity.finish();
    }

    @Override
    protected void onPause() {
        super.onPause();
        closeDrawer(drawerLayout);
    }
}
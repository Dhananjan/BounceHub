package lk.javainstitute.bouncehub;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Filter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import lk.javainstitute.bouncehub.adapter.CategoryAdapter;
import lk.javainstitute.bouncehub.adapter.ProductAdapter;
import lk.javainstitute.bouncehub.model.Category;
import lk.javainstitute.bouncehub.model.Product;

public class ShopActivity extends AppCompatActivity implements RecyclerViewInterface {

    DrawerLayout drawerLayout;
    ImageView menu;
    LinearLayout home, shop, cart, profile, location;
    ArrayList<Product> productArrayList;
    ProductAdapter productAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_shop);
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
                redirectActivity(ShopActivity.this, NavDrawerActivity.class);
            }
        });
        shop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                recreate();
            }
        });
        cart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(ShopActivity.this, CartActivity.class);
            }
        });
        profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(ShopActivity.this, ProfileActivity.class);
            }
        });
        location.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(ShopActivity.this, LocationActivity.class);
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

        //category
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        //Recycler View
        RecyclerView recyclerView = findViewById(R.id.recyclerViewShop);

        productArrayList = new ArrayList<>();
        productAdapter = new ProductAdapter(productArrayList, this,this);

        firestore.collection("product").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()){
                            QuerySnapshot documentSnapshots = task.getResult();
                            for (DocumentSnapshot document: documentSnapshots){
                                productArrayList.add(
                                        new Product(
                                                String.valueOf(document.get("name")),
                                                String.valueOf(document.get("description")),
                                                String.valueOf(document.get("category")),
                                                String.valueOf(document.get("price")),
                                                String.valueOf(document.get("image_url"))
                                        )
                                );
                            }
                            productAdapter.notifyDataSetChanged();
                        }
                    }
                });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(productAdapter);



        //Search button
        Button buttonSearch = findViewById(R.id.button6);
        buttonSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                TextInputLayout textInputLayout = findViewById(R.id.textInputLayoutShop);
                EditText editText = findViewById(R.id.editTextShop);

                String product = String.valueOf(editText.getText());
                firestore.collection("product")
                        .where(
                                Filter.and(
                                        Filter.equalTo("name", product)
                                )
                        ).get()
                        .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                            @Override
                            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                                searchList(product);
                            }
                        });
            }
        });


        //Add to cart

    }

    public void searchList(String text){
        ArrayList<Product> searchList = new ArrayList<>();
        for (Product product: productArrayList){
            if (product.getName().toLowerCase().contains(text.toLowerCase())){
                searchList.add(product);
            }
        }
        productAdapter.searchDataList(searchList);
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

    @Override
    public void onItemClick(int position) {
        Intent intent = new Intent(ShopActivity.this, SingleProductActivity.class);

        intent.putExtra("name", productArrayList.get(position).getName());
        intent.putExtra("category", productArrayList.get(position).getCategory());
        intent.putExtra("price", productArrayList.get(position).getPrice());
        intent.putExtra("description", productArrayList.get(position).getDescription());
        intent.putExtra("image_url", productArrayList.get(position).getImageUrl());

        startActivity(intent);
    }
}
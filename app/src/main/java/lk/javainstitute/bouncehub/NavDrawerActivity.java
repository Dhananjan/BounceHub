package lk.javainstitute.bouncehub;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.common.wrappers.Wrappers;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Filter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;

import lk.javainstitute.bouncehub.adapter.CategoryAdapter;
import lk.javainstitute.bouncehub.model.Category;

public class NavDrawerActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    ImageView menu;
    LinearLayout home, shop, cart, profile, location, setting;
    ImageButton contact;
    CategoryAdapter categoryAdapter;
    ArrayList<Category> categoryArrayList;
    private static final int REQUEST_CALL_PERMISSION = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_nav_drawer);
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
        setting = findViewById(R.id.setting);


        menu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openDrawer(drawerLayout);
            }
        });
        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                recreate();
            }
        });
        shop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(NavDrawerActivity.this, ShopActivity.class);
            }
        });
        cart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(NavDrawerActivity.this, CartActivity.class);
            }
        });
        profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(NavDrawerActivity.this, ProfileActivity.class);
            }
        });
        location.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(NavDrawerActivity.this, LocationActivity.class);
            }
        });
        setting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(NavDrawerActivity.this, SettingActivity.class);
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

        //Firebase console
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();



        //Recycler View
        RecyclerView recyclerView = findViewById(R.id.recyclerViewHome);

        categoryArrayList = new ArrayList<>();

        categoryAdapter = new CategoryAdapter(categoryArrayList, this);
        firestore.collection("category").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if(task.isSuccessful()){
                            QuerySnapshot documentSnapshots = task.getResult();
                            for (DocumentSnapshot document: documentSnapshots){
                                categoryArrayList.add(
                                        new Category(
                                                String.valueOf(document.get("name")),
                                                String.valueOf(document.get("text"))
                                        )
                                );
                            }
                            categoryAdapter.notifyDataSetChanged();
                        }
                        Log.i("App-bouncehub","Category recyclerview is Done");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.i("App-bounce-app","Category recyclerview went wrong");
                    }
                });



        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(categoryAdapter);

        //search category
        ImageButton searchImageButton = findViewById(R.id.imageButtonHome);
        searchImageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                TextInputLayout textInputLayout = findViewById(R.id.textInputLayoutHome);
                EditText editText = findViewById(R.id.editTexthome);

                String category = String.valueOf(editText.getText());

                firestore.collection("category")
                        .where(
                                Filter.and(
                                        Filter.equalTo("name",category)
                                )
                        ).get()
                        .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                            @Override
                            public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                                searchList(category);
                            }
                        });
            }
        });

        FloatingActionButton btnContact = findViewById(R.id.floatingActionButton);
        btnContact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkSelfPermission(Manifest.permission.CALL_PHONE)
                        == PackageManager.PERMISSION_GRANTED) {
                    Log.i("app","Permission Granted");
                    makePhoneCall();
                }else {
                    Log.i("app","Permission Denied");
                    String permissionArray[] = new String[1];
                    permissionArray[0] = Manifest.permission.CALL_PHONE;
                    requestPermissions(permissionArray,100);
                }
            }
        });
        // Make a phone call


    }
    // Make the phone call
    private void makePhoneCall() {
        String phoneNumber = "tel:" + "1234567890"; // Replace with the phone number you want to call
        Intent callIntent = new Intent(Intent.ACTION_CALL, Uri.parse(phoneNumber));
        startActivity(callIntent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults, int deviceId) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults, deviceId);
        if (requestCode == 100){
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED){
                makePhoneCall();
            }else {

            }
        }
    }

    public void searchList(String text){
        ArrayList<Category> searchList = new ArrayList<>();
        for (Category category: categoryArrayList){
            if (category.getName().toLowerCase().contains(text.toLowerCase())){
                searchList.add(category);
            }
        }
        categoryAdapter.searchDataList(searchList );
    }

    public static void openDrawer(DrawerLayout drawerLayout) {
        drawerLayout.openDrawer(GravityCompat.START);
    }

    public static void closeDrawer(DrawerLayout drawerLayout) {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        }
    }

    public static void redirectActivity(Activity activity, Class secondActivity) {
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
package lk.javainstitute.bouncehub;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextPaint;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Filter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    ImageView menu;
    LinearLayout home, shop, cart, profile, location;
    SharedPreferences sharedPreferences;

    private FirebaseFirestore firestore;
    private EditText editTextName, editTextEmail, editTextMobile, editTextUsername, editTextCurrentPass, editTextNewPass;
    private Spinner spinnerCity;
    private TextView textViewName, textViewMobile, textViewEmail;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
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
                redirectActivity(ProfileActivity.this, NavDrawerActivity.class);
            }
        });
        shop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(ProfileActivity.this, ShopActivity.class);
            }
        });
        cart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(ProfileActivity.this, CartActivity.class);
            }
        });
        profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                recreate();
            }
        });
        location.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(ProfileActivity.this, LocationActivity.class);
            }
        });
        // Retrieve user ID from SharedPreferences
        sharedPreferences = getSharedPreferences("UserData", MODE_PRIVATE);
        userId = sharedPreferences.getString("userId", "");

        // Find views
        textViewName = findViewById(R.id.textViewName);
        textViewMobile = findViewById(R.id.textView21);
        textViewEmail = findViewById(R.id.textView20);

        editTextName = findViewById(R.id.editTextText7);
        editTextEmail = findViewById(R.id.editTextText8);
        editTextMobile = findViewById(R.id.editTextText9);
        editTextUsername = findViewById(R.id.editTextText10);
        editTextCurrentPass = findViewById(R.id.editTextText11);
        editTextNewPass = findViewById(R.id.editTextText13);
        spinnerCity = findViewById(R.id.spinnerCity);

        // Load user details
        loadUserDetails();


        //Spinner
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        Spinner spinner1 = findViewById(R.id.spinnerprofile);


        List<String> cityList = new ArrayList<>();
        cityList.add("Select your city");

        firestore.collection("city").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()){
                            for (QueryDocumentSnapshot document: task.getResult()){
                                cityList.add(document.getString("name"));
                            }
                        }
                    }
                });

        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(
                ProfileActivity.this,
                R.layout.custom_city_item,
                cityList
        );
        spinner1.setAdapter(cityAdapter);


        //upadate button
        Button buttonUpdate = findViewById(R.id.button3);
        buttonUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                searchAndUpdateUser();
            }
        });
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
    private void loadUserDetails() {
        String name = sharedPreferences.getString("name", "");
        String email = sharedPreferences.getString("email", "");
        String mobile = sharedPreferences.getString("mobile", "");

        textViewName.setText(name);
        textViewEmail.setText(email);
        textViewMobile.setText(mobile);

        editTextEmail.setText(email);
        editTextUsername.setText(sharedPreferences.getString("username", ""));
        editTextCurrentPass.setText(sharedPreferences.getString("password", ""));
    }

    private void updateUserDetails(String userId) {
        String newName = editTextName.getText().toString().trim();
        String newUsername = editTextUsername.getText().toString().trim();
        String newPassword = editTextCurrentPass.getText().toString().trim(); // Consider hashing passwords for security

        if (newName.isEmpty() || newUsername.isEmpty() || newPassword.isEmpty()) {
            Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update Firestore document
        DocumentReference userRef = firestore.collection("user").document(userId);
        userRef.update("email", newName, "username", newUsername, "password", newPassword)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(ProfileActivity.this, "User details updated successfully!", Toast.LENGTH_SHORT).show();

                    // Save updated details in SharedPreferences
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("email", newName);
                    editor.putString("username", newUsername);
                    editor.putString("password", newPassword);
                    editor.apply();

                    // Refresh UI
                    loadUserDetails();
                })
                .addOnFailureListener(e -> Toast.makeText(ProfileActivity.this, "Update failed!", Toast.LENGTH_SHORT).show());
    }
    private void searchAndUpdateUser() {
        String email = sharedPreferences.getString("email", "");
        String name = sharedPreferences.getString("name", "");

        if (email.isEmpty() || name.isEmpty()) {
            Toast.makeText(this, "User email or name is missing.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Search for user in Firestore
        firestore.collection("users")
                .whereEqualTo("email", email)
                .whereEqualTo("name", name)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful() && !task.getResult().isEmpty()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                userId = document.getId(); // Get Firestore Document ID
                                updateUserDetails(userId);
                                break; // Exit loop after first match
                            }
                        } else {
                            Toast.makeText(ProfileActivity.this, "User not found.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}

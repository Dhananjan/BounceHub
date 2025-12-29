package lk.javainstitute.bouncehub;

import static android.app.PendingIntent.getActivity;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;
import androidx.fragment.app.DialogFragment;

import com.google.firebase.firestore.FirebaseFirestore;

public class SettingActivity extends AppCompatActivity {
    DrawerLayout drawerLayout;
    ImageView menu;
    LinearLayout home, shop, cart, profile, location, setting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_setting);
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
                redirectActivity(SettingActivity.this, NavDrawerActivity.class);
            }
        });
        shop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(SettingActivity.this, ShopActivity.class);
            }
        });
        cart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(SettingActivity.this, CartActivity.class);
            }
        });
        profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(SettingActivity.this, ProfileActivity.class);
            }
        });
        location.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                redirectActivity(SettingActivity.this, LocationActivity.class);
            }
        });
        setting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                recreate();
            }
        });
        SharedPreferences sharedPreferences = getSharedPreferences("UserData", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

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
        //image

        ImageView imageView = findViewById(R.id.imageView13);
        SpringAnimation springAnimation = new SpringAnimation(imageView, DynamicAnimation.TRANSLATION_Y);
        SpringForce springForce = new SpringForce();
        springForce.setStiffness(SpringForce.STIFFNESS_LOW);
        springForce.setDampingRatio(SpringForce.DAMPING_RATIO_HIGH_BOUNCY);
        springForce.setFinalPosition(300f);

        springAnimation.setSpring(springForce);
        springAnimation.start();

        //Admin Button
        Button buttonToAdmin = findViewById(R.id.buttonAdmin);
        buttonToAdmin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                new AlertDialog.Builder(SettingActivity.this)
                        .setTitle("Bounce Hub")
                        .setMessage(R.string.message)
                        .setPositiveButton(R.string.message_btn1, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                                Intent intent = new Intent(SettingActivity.this,AdminSignUpActivity.class);
                                startActivity(intent);
                                finish();
                            }
                        })
                        .show();
            }
        });

        //Logout
        Button buttonLogout = findViewById(R.id.button9);
        buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new AlertDialog.Builder(SettingActivity.this)
                        .setTitle("Bounce Hub")
                        .setMessage("Are you sure you want to log out? Any unsaved changes will be lost.")
                        .setPositiveButton(R.string.message_btn3, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // Clear all stored data
                                editor.clear(); // Use editor.remove("key") if you only want to remove specific keys
                                editor.apply(); // or editor.commit();

                                // Redirect user to Login Activity
                                Intent intent = new Intent(SettingActivity.this, MainActivity2.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Clear activity stack
                                startActivity(intent);
                                finish(); // Finish current activity
//
//
//                                Intent loginIntent = new Intent(SettingActivity.this, MainActivity2.class);
//                                startActivity(loginIntent);
//                                finish();
                            }
                        })
                        .show();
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

}

// ...

//
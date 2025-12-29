package lk.javainstitute.bouncehub;

import android.app.AlertDialog;
import android.app.NotificationManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Filter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.auth.User;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        Button button1 = findViewById(R.id.buttongotosignup);
        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Animation animation = AnimationUtils.loadAnimation(MainActivity.this, R.anim.anim);
                button1.startAnimation(animation);
                Intent intent = new Intent(MainActivity.this, MainActivity2.class);
                startActivity(intent);
                finish();

            }

        });
        Button button2 = findViewById(R.id.buttonsignin);
        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Animation animation = AnimationUtils.loadAnimation(MainActivity.this, R.anim.anim);
                button2.startAnimation(animation);


                EditText editText1 = findViewById(R.id.editTextText2);
                EditText editText2 = findViewById(R.id.editTextText4);

                String email =String.valueOf(editText1.getText());
                String password = String.valueOf(editText2.getText());

                if(email.isEmpty()){
                    Toast.makeText(MainActivity.this, "Please Enter the Email.",Toast.LENGTH_SHORT).show();
                } else if (password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please Enter the Password.",Toast.LENGTH_SHORT).show();
                } else {

                    firestore.collection("user")
                            .where(
                                    Filter.and(
                                            Filter.equalTo("email", email),
                                            Filter.equalTo("password", password)
                                    )
                            )
                            .get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                    if (task.isSuccessful()){
                                        QuerySnapshot documentSnapshots = task.getResult();
                                        if(documentSnapshots.size() == 1){


                                            // If login is successful, fetch user data
                                            DocumentSnapshot documentSnapshot = documentSnapshots.getDocuments().get(0);
                                            String name = documentSnapshot.getString("name");
                                            String mobile = documentSnapshot.getString("mobile");
                                            String city = documentSnapshot.getString("city");
                                            String email = documentSnapshot.getString("email");
                                            String username = documentSnapshot.getString("username");
                                            String password = documentSnapshot.getString("password");
                                            String userId = documentSnapshot.getId();


// Get SharedPreferences editor
                                            SharedPreferences sharedPreferences = getSharedPreferences("UserData", MODE_PRIVATE);
                                            SharedPreferences.Editor editor = sharedPreferences.edit();

// Store data
                                            editor.putString("userId", userId); // Store user ID
                                            editor.putString("name", name);
                                            editor.putString("mobile", mobile);
                                            editor.putString("city", city);
                                            editor.putString("email", email);
                                            editor.putString("username", username);
                                            editor.putString("password", password);
                                            editor.putBoolean("isLoggedIn", true); // Indicate that the user is logged in
                                            editor.apply();

                                            new AlertDialog.Builder(MainActivity.this)
                                                    .setTitle("Bounce Hub")
                                                    .setMessage("Logging Successfully.")
                                                    .setIcon(R.drawable.check)
                                                    .setOnDismissListener(new DialogInterface.OnDismissListener() {
                                                        @Override
                                                        public void onDismiss(DialogInterface dialog) {
                                                            Intent profileIntent = new Intent(MainActivity.this,  ProfileActivity.class);
                                                            startActivity(profileIntent);
                                                            Intent SettingIntent = new Intent(MainActivity.this, SettingActivity.class);
                                                            startActivity(SettingIntent);
                                                            Intent shopIntent = new Intent(MainActivity.this, ShopActivity.class);
                                                            startActivity(shopIntent);
                                                            Intent cartIntent = new Intent(MainActivity.this, CartActivity.class);
                                                            startActivity(cartIntent);
                                                            Intent locationIntent = new Intent(MainActivity.this, LocationActivity.class);
                                                            startActivity(locationIntent);

                                                            Intent homeIntent = new Intent(MainActivity.this,NavDrawerActivity.class);
                                                            startActivity(homeIntent);

                                                            finish();
                                                        }
                                                    })
                                                    .show();
                                        }
                                    }else {
                                        new AlertDialog.Builder(MainActivity.this)
                                                .setTitle("Bounce Hub")
                                                .setMessage("Logging Went Wrong.")
                                                .setIcon(R.drawable.mark)
                                                .setOnDismissListener(new DialogInterface.OnDismissListener() {
                                                    @Override
                                                    public void onDismiss(DialogInterface dialog) {
                                                    }
                                                })
                                                .show();
                                    }
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    new AlertDialog.Builder(MainActivity.this)
                                            .setTitle("Bounce Hub")
                                            .setMessage("Logging Went Wrong.")
                                            .setIcon(R.drawable.mark)
                                            .setOnDismissListener(new DialogInterface.OnDismissListener() {
                                                @Override
                                                public void onDismiss(DialogInterface dialog) {
                                                }
                                            })
                                            .show();
                                }
                            });
                }

            }

        });

    }
}
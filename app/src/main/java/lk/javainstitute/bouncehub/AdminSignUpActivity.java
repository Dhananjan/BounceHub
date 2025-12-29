package lk.javainstitute.bouncehub;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Filter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class AdminSignUpActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_sign_up);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        ImageButton buttonImage = findViewById(R.id.imageButton5);
        buttonImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminSignUpActivity.this, SettingActivity.class);
                startActivity(intent);
                finish();
            }
        });


        Button button = findViewById(R.id.button10);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminSignUpActivity.this, AdminSignInActivity.class);
                startActivity(intent);
                finish();
            }
        });


        Button button1 = findViewById(R.id.button7);
        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                EditText editText1 = findViewById(R.id.editTextText16);
                EditText editText2 = findViewById(R.id.editTextText17);

                String email = String.valueOf(editText1.getText());
                String nic = String.valueOf(editText2.getText());

                if (email.isEmpty()) {
                    Toast.makeText(AdminSignUpActivity.this, "Please Enter the Email.", Toast.LENGTH_SHORT).show();
                } else if (nic.isEmpty()) {
                    Toast.makeText(AdminSignUpActivity.this, "Please Enter the Password.", Toast.LENGTH_SHORT).show();
                } else {
                    firestore.collection("admin")
                            .where(
                                    Filter.and(
                                            Filter.equalTo("emailAdmin", email),
                                            Filter.equalTo("nic", nic)
                                    )
                            )
                            .get()
                            .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                    if (task.isSuccessful()){
                                        QuerySnapshot documentSnapshots = task.getResult();
                                        if(documentSnapshots.size() == 1){


                                            // If login is successful, fetch user data
                                            DocumentSnapshot documentSnapshot = documentSnapshots.getDocuments().get(0);
                                            String email = documentSnapshot.getString("email");
                                            String nic = documentSnapshot.getString("nic");
                                            String mobile = documentSnapshot.getString("mobile");
                                            String address = documentSnapshot.getString("address");
                                            String password = documentSnapshot.getString("password");
                                            String AdminId = documentSnapshot.getId();


// Get SharedPreferences editor
                                            SharedPreferences sharedPreferences = getSharedPreferences("AdminData", MODE_PRIVATE);
                                            SharedPreferences.Editor editor = sharedPreferences.edit();

// Store data
                                            editor.putString("email", email);
                                            editor.putString("nic", nic);
                                            editor.putString("address", address);
                                            editor.putString("mobile", mobile);
                                            editor.putString("password", password);
                                            editor.putBoolean("isLoggedIn", true); // Indicate that the user is logged in
                                            editor.apply();

                                            new AlertDialog.Builder(AdminSignUpActivity.this)
                                                    .setTitle("Bounce Hub")
                                                    .setMessage("Admin Logging Successfully.")
                                                    .setIcon(R.drawable.check)
                                                    .setOnDismissListener(new DialogInterface.OnDismissListener() {
                                                        @Override
                                                        public void onDismiss(DialogInterface dialog) {


                                                            Intent homeIntent = new Intent(AdminSignUpActivity.this, AdminHomeActivity.class);
                                                            startActivity(homeIntent);

                                                            finish();
                                                        }
                                                    })
                                                    .show();
                                        }
                                    }
                                }
                            });
                }
            }
        });



    }
}
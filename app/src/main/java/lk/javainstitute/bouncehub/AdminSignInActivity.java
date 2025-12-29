package lk.javainstitute.bouncehub;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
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
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.Filter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;

public class AdminSignInActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_sign_in);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        Button button = findViewById(R.id.button14);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminSignInActivity.this, AdminSignUpActivity.class);
                startActivity(intent);
                finish();
            }
        });

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        Button button1 =findViewById(R.id.button13);
        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //SignUp

                EditText editText1 = findViewById(R.id.editTextText18);
                EditText editText2 = findViewById(R.id.editTextText19);
                EditText editText3 = findViewById(R.id.editTextText20);
                EditText editText4 = findViewById(R.id.editTextText21);
                EditText editText5 = findViewById(R.id.editTextText22);

                String email = String.valueOf(editText1.getText());
                String surname = String.valueOf(editText2.getText());
                String nic = String.valueOf(editText3.getText());
                String address = String.valueOf(editText4.getText());
                String mobile = String.valueOf(editText5.getText());

                if (email.isEmpty()) {
                    Toast.makeText(AdminSignInActivity.this,"Please Enter your Email", Toast.LENGTH_SHORT).show();
                } else if (surname.isEmpty()) {
                    Toast.makeText(AdminSignInActivity.this,"Please Enter your Surname", Toast.LENGTH_SHORT).show();
                }else if (nic.isEmpty()) {
                    Toast.makeText(AdminSignInActivity.this,"Please Enter your nic ", Toast.LENGTH_SHORT).show();
                } else if (address.isEmpty()) {
                    Toast.makeText(AdminSignInActivity.this,"Please Select the City", Toast.LENGTH_SHORT).show();
                } else if (mobile.isEmpty()) {
                    Toast.makeText(AdminSignInActivity.this,"Please Enter Mobile number", Toast.LENGTH_SHORT).show();
                } else {

                    HashMap<String, Object> admin = new HashMap<>();
                    admin.put("email",email);
                    admin.put("surname",surname);
                    admin.put("nic",nic);
                    admin.put("address",address);
                    admin.put("mobile",mobile);


                    firestore.collection("admin").add(admin)
                            .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                @Override
                                public void onSuccess(DocumentReference documentReference) {
//                                    Toast.makeText(MainActivity2.this,"Register Successfull", Toast.LENGTH_SHORT).show();
                                    Log.i("app-bounce","Admin successfull");

                                    new AlertDialog.Builder(AdminSignInActivity.this)
                                            .setTitle("Bounce Hub")
                                            .setMessage("Admin SignUp Successfully.")
                                            .setIcon(R.drawable.check)
                                            .setOnDismissListener(new DialogInterface.OnDismissListener() {
                                                @Override
                                                public void onDismiss(DialogInterface dialog) {


                                                    Intent intent001 = new Intent(AdminSignInActivity.this, AdminSignUpActivity.class);
                                                    startActivity(intent001);
                                                    finish();
                                                }
                                            })
                                            .show();




                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
//                                    Toast.makeText(MainActivity2.this,"Something Wrong", Toast.LENGTH_SHORT).show();
                                    Log.i("app-bounce","user Error");
                                    new AlertDialog.Builder(AdminSignInActivity.this)
                                            .setTitle("Bounce Hub").setMessage("Something Went Wrong.").setIcon(R.drawable.mark)
                                            .setOnCancelListener(new DialogInterface.OnCancelListener() {
                                                @Override
                                                public void onCancel(DialogInterface dialog) {
                                                }
                                            })
                                            .show();

                                }
                            });

                }
                editText1.setText("");
                editText2.setText("");
                editText3.setText("");
                editText4.setText("");
                editText5.setText("");
            }
        });

    }
}
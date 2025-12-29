package lk.javainstitute.bouncehub;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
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
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MainActivity2 extends AppCompatActivity {
    private boolean isFlip = false;

    private SensorManager sensorManager;
    private SensorEventListener sensorEventListener;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //spinner
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        Spinner spinner1 = findViewById(R.id.spinnerCity);


        List<String> city = new ArrayList<>();
        city.add("Select your city");

        firestore.collection("city").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()){
                            for (QueryDocumentSnapshot document: task.getResult()){
                                city.add(document.getString("name"));
                            }
                        }
                    }
                });

        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(
                MainActivity2.this,
                R.layout.custom_city_item,
                city
        );
        spinner1.setAdapter(cityAdapter);



        Button button1 =findViewById(R.id.button);
        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Animation animation = AnimationUtils.loadAnimation(MainActivity2.this, R.anim.anim);
                button1.startAnimation(animation);

                //SignUp

                EditText editText1 = findViewById(R.id.editTextText);
                EditText editText2 = findViewById(R.id.editTextText3);
                EditText editText3 = findViewById(R.id.editTextText5);
                EditText editText4 = findViewById(R.id.editTextText12);
                EditText editText5 = findViewById(R.id.editTextText6);

                String name = String.valueOf(editText1.getText());
                String mobile = String.valueOf(editText2.getText());
                String city = String.valueOf(spinner1.getSelectedItem());
                String email = String.valueOf(editText3.getText());
                String username = String.valueOf(editText4.getText());
                String password = String.valueOf(editText5.getText());

                if (name.isEmpty()) {
                    Toast.makeText(MainActivity2.this,"Please Enter the Full name", Toast.LENGTH_SHORT).show();
                } else if (mobile.isEmpty()) {
                    Toast.makeText(MainActivity2.this,"Please Enter the Mobile number", Toast.LENGTH_SHORT).show();
                } else if (city.equals("Select your city")) {
                    Toast.makeText(MainActivity2.this,"Please Select the City", Toast.LENGTH_SHORT).show();
                } else if (email.isEmpty()) {
                    Toast.makeText(MainActivity2.this,"Please Enter the Email", Toast.LENGTH_SHORT).show();
                }else if (username.isEmpty()) {
                    Toast.makeText(MainActivity2.this,"Please Enter the username", Toast.LENGTH_SHORT).show();
                }else if (password.isEmpty()) {
                    Toast.makeText(MainActivity2.this,"Please Enter the Password", Toast.LENGTH_SHORT).show();
                } else {
                    flipScreen();

                    if(!isFlip) {
                        new AlertDialog.Builder(MainActivity2.this)
                                .setTitle("Bounce Hub")
                                .setMessage("Bot Verification - Please verify You are Human.")
                                .setIcon(R.drawable.check)
                                .setOnDismissListener(new DialogInterface.OnDismissListener() {
                                    @Override
                                    public void onDismiss(DialogInterface dialog) {
                                    }
                                })
                                .show();

                    } else if (isFlip) {


                        HashMap<String, Object> user = new HashMap<>();
                        user.put("name",name);
                        user.put("mobile",mobile);
                        user.put("city",city);
                        user.put("email",email);
                        user.put("username",username);
                        user.put("password",password);

                        Log.i("app-bounce","name, mobile, city, email");

                        firestore.collection("user").add(user)
                                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                    @Override
                                    public void onSuccess(DocumentReference documentReference) {
//                                    Toast.makeText(MainActivity2.this,"Register Successfull", Toast.LENGTH_SHORT).show();
                                        Log.i("app-bounce","user successfull");
                                        new AlertDialog.Builder(MainActivity2.this)
                                                .setTitle("Bounce Hub").setMessage("registered Successfull.").setIcon(R.drawable.check)
                                                .setOnCancelListener(new DialogInterface.OnCancelListener() {
                                                    @Override
                                                    public void onCancel(DialogInterface dialog) {
                                                        Intent intent = new Intent(MainActivity2.this, MainActivity4.class);
                                                        startActivity(intent);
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
                                        new AlertDialog.Builder(MainActivity2.this)
                                                .setTitle("Bounce Hub").setMessage("Something Went Wrong.").setIcon(R.drawable.mark)
                                                .setOnCancelListener(new DialogInterface.OnCancelListener() {
                                                    @Override
                                                    public void onCancel(DialogInterface dialog) {
                                                    }
                                                })
                                                .show();

                                    }
                                });
                        editText1.setText("");
                        editText2.setText("");
                        editText3.setText("");
                        editText4.setText("");
                        editText5.setText("");
                        spinner1.getSelectedItem();
                    }
                }
            }
        });


        Button button2 = findViewById(R.id.button2);
        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Animation animation = AnimationUtils.loadAnimation(MainActivity2.this, R.anim.anim);
                button2.startAnimation(animation);
                Intent intent = new Intent(MainActivity2.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });


    }
    private void flipScreen(){
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        Sensor sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ALL);

        sensorEventListener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent sensorEvent) {
                float values[] = sensorEvent.values;
                float z = values[2];

                if(z < -9 && !isFlip){
                    isFlip = true;
                    Log.d("sensor","Flip");
                }

            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) {

            }
        };
        sensorManager.registerListener(sensorEventListener,sensor,SensorManager.SENSOR_DELAY_NORMAL);

    }

}

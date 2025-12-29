package lk.javainstitute.bouncehub;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ReturnRegisterActivity extends AppCompatActivity {
    FirebaseFirestore firestore = FirebaseFirestore.getInstance();
    FirebaseStorage storage = FirebaseStorage.getInstance();
    StorageReference storageRef = storage.getReference();

    Bitmap bitmap;
    ActivityResultLauncher<PickVisualMediaRequest> pickVisualMedia =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri->
                    {
                        if (uri != null){
                            ContentResolver CR = this.getContentResolver();
                            String type = CR.getType(uri);
                            if (type.contains("image")){
                                ImageView imageProduct = findViewById(R.id.imageView20);
                                imageProduct.setImageURI(uri);
                                try {
                                    bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(),uri);
                                } catch (IOException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                        }
                        else {
                            Toast.makeText(this, "Please Select an Image", Toast.LENGTH_SHORT).show();
                        }

                    }
            );


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_return_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton buttonImage = findViewById(R.id.imageButton123);
        buttonImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                pickVisualMedia.launch(new PickVisualMediaRequest
                        .Builder().setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build());


            }
        });




        Button buttonAddProduct = findViewById(R.id.button25);
        buttonAddProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                EditText editText1 = findViewById(R.id.editTextText25);
                EditText editText2 = findViewById(R.id.editTextText26);
                EditText editText3 = findViewById(R.id.editTextText27);
                EditText editText4 = findViewById(R.id.editTextTextMultiLineReturn);

                String productName = String.valueOf(editText1.getText());
                String productPrice = String.valueOf(editText2.getText());
                String productQty = String.valueOf(editText3.getText());
                String productDescription = String.valueOf(editText4.getText());

                if(productName.isEmpty()){
                    Toast.makeText(ReturnRegisterActivity.this, "Please Enter product Name.",Toast.LENGTH_SHORT).show();
                } else if (productQty.isEmpty()) {
                    Toast.makeText(ReturnRegisterActivity.this, "Please Enter product Category.",Toast.LENGTH_SHORT).show();
                } else if (productPrice.isEmpty()) {
                    Toast.makeText(ReturnRegisterActivity.this, "Please Enter product Price.",Toast.LENGTH_SHORT).show();
                } else if (productDescription.isEmpty()) {
                    Toast.makeText(ReturnRegisterActivity.this, "Please Enter product Description.",Toast.LENGTH_SHORT).show();
                }else {

                    Map<String, Object> productData = new HashMap<>();
                    productData.put("name", productName);
                    productData.put("price", productPrice);
                    productData.put("qty", productQty);
                    productData.put("description", productDescription);
                    productData.put("image_url", "https://firebasestorage.googleapis.com/v0/b/fir-app-23125.firebasestorage.app/o/image4?alt=media&token=b59b8018-e039-41dc-aefc-6155cbd8d28f");
                    firestore.collection("return")
                            .add(productData)
                            .addOnSuccessListener(documentReference -> {
                                Log.d("Firestore", "Product added successfully: " + documentReference.getId());

                                new AlertDialog.Builder(ReturnRegisterActivity.this)
                                        .setTitle("Bounce Hub")
                                        .setMessage("Product Registered Successfully.")
                                        .setIcon(R.drawable.check)
                                        .setOnDismissListener(new DialogInterface.OnDismissListener() {
                                            @Override
                                            public void onDismiss(DialogInterface dialog) {
                                                Intent intentAdmin = new Intent(ReturnRegisterActivity.this, AccountSettingActivity5.class);
                                                startActivity(intentAdmin);
                                                finish();
                                            }
                                        })
                                        .show();
                            })
                            .addOnFailureListener(e -> {
                                Log.w("Firestore", "Error adding product", e);
                            });

                }
            }
        });

    }
}
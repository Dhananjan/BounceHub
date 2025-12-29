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
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lk.javainstitute.bouncehub.adapter.AdminProductAdapter;
import lk.javainstitute.bouncehub.model.AdminProduct;

public class ProductRegisterActivity extends AppCompatActivity {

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
                        ImageView imageProduct = findViewById(R.id.imageView11);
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
        setContentView(R.layout.activity_product_register);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button buttonImage = findViewById(R.id.button17);
        buttonImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                pickVisualMedia.launch(new PickVisualMediaRequest
                            .Builder().setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                            .build());


            }
        });

        //category

        Spinner spinner1 = findViewById(R.id.SpinnerRegister);


        List<String> category = new ArrayList<>();
        category.add("Select category");

        firestore.collection("category").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()){
                            for (QueryDocumentSnapshot document: task.getResult()){
                                category.add(document.getString("name"));
                            }
                        }
                    }
                });

        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(
                ProductRegisterActivity.this,
                R.layout.custom_city_item,
                category
        );
        spinner1.setAdapter(cityAdapter);

        Button buttonToAdminHome = findViewById(R.id.cancelAdminButton);
        buttonToAdminHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(ProductRegisterActivity.this)
                        .setTitle("Bounce Hub")
                        .setMessage("Are you sure you want to Cancel the product Registration? ")
                        .setPositiveButton(R.string.message_btn3, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {


                                Intent loginIntent = new Intent(ProductRegisterActivity.this, AdminHomeActivity.class);
                                startActivity(loginIntent);
                                finish();
                            }
                        })
                        .show();
            }
        });

        Button buttonAddProduct = findViewById(R.id.registerProductButton);
        buttonAddProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                EditText editText1 = findViewById(R.id.editTextText14);
                EditText editText2 = findViewById(R.id.editTextText15);
                EditText editText3 = findViewById(R.id.multiAutoCompleteTextView);

                String productName = String.valueOf(editText1.getText());
                String productCategory = String.valueOf(spinner1.getSelectedItem());
                String productPrice = String.valueOf(editText2.getText());
                String productDescription = String.valueOf(editText3.getText());

                if(productName.isEmpty()){
                    Toast.makeText(ProductRegisterActivity.this, "Please Enter product Name.",Toast.LENGTH_SHORT).show();
                } else if (productCategory.isEmpty()) {
                    Toast.makeText(ProductRegisterActivity.this, "Please Enter product Category.",Toast.LENGTH_SHORT).show();
                } else if (productPrice.isEmpty()) {
                    Toast.makeText(ProductRegisterActivity.this, "Please Enter product Price.",Toast.LENGTH_SHORT).show();
                } else if (productDescription.isEmpty()) {
                    Toast.makeText(ProductRegisterActivity.this, "Please Enter product Description.",Toast.LENGTH_SHORT).show();
                }else {

                    Map<String, Object> productData = new HashMap<>();
                    productData.put("name", productName);
                    productData.put("price", productPrice);
                    productData.put("category", productCategory);
                    productData.put("description", productDescription);
                    productData.put("image_url", "https://firebasestorage.googleapis.com/v0/b/fir-app-23125.firebasestorage.app/o/imageTenis?alt=media&token=0df0cc07-fb14-4ca5-9680-2e4804b5af36");
                    firestore.collection("product")
                            .add(productData)
                            .addOnSuccessListener(documentReference -> {
                                Log.d("Firestore", "Product added successfully: " + documentReference.getId());

                                new AlertDialog.Builder(ProductRegisterActivity.this)
                                        .setTitle("Bounce Hub")
                                        .setMessage("Product Registered Successfully.")
                                        .setIcon(R.drawable.check)
                                        .setOnDismissListener(new DialogInterface.OnDismissListener() {
                                            @Override
                                            public void onDismiss(DialogInterface dialog) {
                                                Intent intentAdmin = new Intent(ProductRegisterActivity.this, AdminProductActivity.class);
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

        productShowing();

    }
    private void productShowing(){

        EditText editText1 = findViewById(R.id.editTextText14);
        EditText editText2 = findViewById(R.id.editTextText15);
        ImageView imageProduct = findViewById(R.id.imageView11);


        // Handle Product Update from AdminProductAdapter
        Intent intent = getIntent();
        if (intent.hasExtra("productName") && intent.hasExtra("productPrice") && intent.hasExtra("productImageUrl")) {
            String productName = intent.getStringExtra("productName");
            String productPrice = intent.getStringExtra("productPrice");
            String productImageUrl = intent.getStringExtra("productImageUrl");

            editText1.setText(productName);
            editText2.setText(productPrice);

            // Load image using Glide
            Glide.with(this).load(productImageUrl).into(imageProduct);
        }
    }

}
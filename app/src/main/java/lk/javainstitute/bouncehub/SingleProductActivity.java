package lk.javainstitute.bouncehub;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;

public class SingleProductActivity extends AppCompatActivity {
    TextView productName, productCategory, productDescription, productPrice;
    ImageView productImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_single_product);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

       String name = getIntent().getStringExtra("name");
        String category = getIntent().getStringExtra("category");
        String price = getIntent().getStringExtra("price");
        String description = getIntent().getStringExtra("description");
        String imageProduct = getIntent().getStringExtra("image_url");

        productName = findViewById(R.id.textView56);
        productCategory = findViewById(R.id.textView58);
        productDescription = findViewById(R.id.textView57);
        productPrice = findViewById(R.id.textView59);
        productImage = findViewById(R.id.imageView17);

        productName.setText(name);
        productCategory.setText(category);
        productDescription.setText(description);
        productPrice.setText("Rs " + price);

        Glide.with(this)
                .load(imageProduct)  // Load the image URL
                .into(productImage);


        Button buttonback = findViewById(R.id.button18);
        buttonback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SingleProductActivity.this, ShopActivity.class);
                startActivity(intent);
            }
        });
    }
}
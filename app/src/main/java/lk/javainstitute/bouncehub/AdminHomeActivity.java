package lk.javainstitute.bouncehub;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;

public class AdminHomeActivity extends AppCompatActivity {

    FirebaseFirestore firestore = FirebaseFirestore.getInstance();

    TextView userCountTextView;
    TextView productTextView;
    TextView productCountTextView;
    TextView returnCountTextView;
    PieChart pieChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SharedPreferences sharedPreferences = getSharedPreferences("AdminData", MODE_PRIVATE);
        String email = sharedPreferences.getString("email", "Default Email");
        String nic = sharedPreferences.getString("nic", "Default Nic");
        String address = sharedPreferences.getString("address", "Default Address");
        String mobile = sharedPreferences.getString("mobile", "Default Mobile");
        String password = sharedPreferences.getString("password", "Default Password");

        // Find the UI components to display the data
        TextView nameTextView = findViewById(R.id.textView17);

        // Set the user data to the TextViews
        nameTextView.setText(email);

        userCountTextView = findViewById(R.id.textView41);
        firestore.collection("user").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot documents = task.getResult();
                        if (documents != null) {
                            int count = documents.size();
                            userCountTextView.setText(String.valueOf(count));  // ✅ Fixed: Convert int to String
                        }
                    } else {
                        userCountTextView.setText("Error fetching count");
                    }
                });

        productCountTextView = findViewById(R.id.textView35);
        firestore.collection("product").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot documents = task.getResult();
                        if (documents != null) {
                            int count = documents.size();
                            productCountTextView.setText(String.valueOf(count));  // ✅ Fixed: Convert int to String
                        }
                    } else {
                        productCountTextView.setText("Error fetching count");
                    }
                });

        returnCountTextView = findViewById(R.id.textView40);
        firestore.collection("return").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot documents = task.getResult();
                        if (documents != null) {
                            int count = documents.size();
                            returnCountTextView.setText(String.valueOf(count));  // ✅ Fixed: Convert int to String
                        }
                    } else {
                        returnCountTextView.setText("Error fetching count");
                    }
                });
        returnCountTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminHomeActivity.this, AccountSettingActivity5.class);
                startActivity(intent);
                finish();
            }
        });


        productTextView = findViewById(R.id.textView42);
        firestore.collection("product")
                .whereLessThan("qty", 5)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        StringBuilder productList = new StringBuilder("Football");
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String productName = document.getString("name");
                            productList.append(productName).append("\n");
                        }
                        productTextView.setText(productList.toString());
                    } else {
                        productTextView.setText("Error");
                        Log.e("FirestoreError", "Error getting documents: ", task.getException());
                    }
                });

        pieChart = findViewById(R.id.pieChart);
        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(40f, "Product"));
        entries.add(new PieEntry(25f, "Users"));
        entries.add(new PieEntry(2f, "Returns"));
        entries.add(new PieEntry(42f, "Item Count"));

        // Create dataset and apply styling
        PieDataSet dataSet = new PieDataSet(entries, "Market Share");
        dataSet.setColors(Color.BLUE, Color.GREEN, Color.RED, Color.YELLOW);
        dataSet.setValueTextSize(14f);
        dataSet.setValueTextColor(Color.WHITE);

        // Create PieData and set it to PieChart
        PieData pieData = new PieData(dataSet);
        pieChart.setData(pieData);

        // Customize PieChart appearance
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setTransparentCircleRadius(50f);
        pieChart.setEntryLabelColor(Color.BLACK);
        pieChart.setEntryLabelTextSize(12f);

        // Customize legend
        Legend legend = pieChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setTextSize(14f);

        // Refresh the chart
        pieChart.invalidate();


        Button buttonToProduct = findViewById(R.id.button12);
        buttonToProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminHomeActivity.this, AdminProductActivity.class);
                startActivity(intent);
                finish();
            }
        });

        Button buttonToUser = findViewById(R.id.button230);
        buttonToUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminHomeActivity.this, ContactSupportActivity.class);
                startActivity(intent);
                finish();
            }
        });

    }




}
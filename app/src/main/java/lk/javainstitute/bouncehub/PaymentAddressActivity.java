package lk.javainstitute.bouncehub;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.Serializable;

import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.Item;
import lk.payhere.androidsdk.model.StatusResponse;

public class PaymentAddressActivity extends AppCompatActivity {
    private static final String TAG = "PayHereDemo";
    private TextView textView;

    private final ActivityResultLauncher<Intent> payHereLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    if (data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)) {
                        Serializable serializable = data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);
                        if (serializable instanceof PHResponse) {
                            PHResponse<StatusResponse> response = (PHResponse<StatusResponse>) serializable;
                            if (response.isSuccess()) {
                                String successMsg = "Payment Success: " + response.getData().toString();
                                Log.d(TAG, successMsg);
                                textView.setText(successMsg);
                            } else {
                                String failureMsg = "Payment Failed: " + response.getData().getMessage();
                                Log.e(TAG, failureMsg);
                                textView.setText(failureMsg);
                            }
                        }
                    }
                } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
                    Log.e(TAG, "Payment canceled by user.");
                    textView.setText("User canceled the request");
                } else {
                    Log.e(TAG, "Unknown result code: " + result.getResultCode());
                }
            }
    );
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_payment_address);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // Find the TextView
        TextView totalTextView = findViewById(R.id.textView69);

        // Retrieve total amount from intent
        String totalAmount = getIntent().getStringExtra("TOTAL_AMOUNT");
        // Debugging: Print to log
        Log.d("PaymentAddressActivity", "Received Total Amount: " + totalAmount);
        totalTextView.setText(totalAmount);
        // Ensure it's not null before setting the value
        if (totalAmount != null && !totalAmount.isEmpty()) {
            totalTextView.setText(totalAmount);
        } else {
            totalTextView.setText("LKR 0.00");  // Fallback if no value received
        }

        //Button Cash On Delivery
        Button buttonCashDelivery = findViewById(R.id.payButton2);
        buttonCashDelivery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                EditText editText1 = findViewById(R.id.editTextText23);
                EditText editText2 = findViewById(R.id.editTextText29);
                EditText editText3 = findViewById(R.id.editTextText24);

                String name = String.valueOf(editText1.getText());
                String address  = String.valueOf(editText2.getText());
                String mobile  = String.valueOf(editText3.getText());

                if(name.isEmpty()){
                    Toast.makeText(PaymentAddressActivity.this, "Please Enter Your Name", Toast.LENGTH_SHORT).show();
                } else if (address.isEmpty()) {
                    Toast.makeText(PaymentAddressActivity.this, "Please Enter Your Address", Toast.LENGTH_SHORT).show();
                } else if (mobile.isEmpty()) {
                    Toast.makeText(PaymentAddressActivity.this, "Please Enter Your Mobile", Toast.LENGTH_SHORT).show();
                }else {

                    LayoutInflater inflater = LayoutInflater.from(PaymentAddressActivity.this);
                    View view2 = inflater.inflate(R.layout.shipping_msg_view, null, false);

                    TextView textView1 = view2.findViewById(R.id.textView81);
                    textView1.setText(name);
                    TextView textView2 = view2.findViewById(R.id.textView84);
                    textView2.setText(address);
                    TextView textView3 = view2.findViewById(R.id.textView86);
                    textView3.setText(mobile);

                    new AlertDialog.Builder(PaymentAddressActivity.this).setView(view2).show();

                }
            }
        });

        //button Payment
        Button button = findViewById(R.id.payButton);
        textView = findViewById(R.id.textView70);

        button.setOnClickListener(view -> initiatePayment());
    }
    private void initiatePayment() {
        InitRequest req = new InitRequest();
        req.setMerchantId("1229256"); // Your PayHere Merchant ID
        req.setCurrency("LKR"); // Currency code
        req.setAmount(1000); // Final Amount
        req.setOrderId("230000123"); // Unique Order ID
        req.setItemsDescription("Bounce Hub"); // Description

        req.getCustomer().setFirstName("Saman");
        req.getCustomer().setLastName("Perera");
        req.getCustomer().setEmail("samanp@gmail.com");
        req.getCustomer().setPhone("+94771234567");
        req.getCustomer().getAddress().setAddress("No.1, Galle Road");
        req.getCustomer().getAddress().setCity("Colombo");
        req.getCustomer().getAddress().setCountry("Sri Lanka");

        req.getCustomer().getDeliveryAddress().setAddress("No.2, Kandy Road");
        req.getCustomer().getDeliveryAddress().setCity("Kadawatha");
        req.getCustomer().getDeliveryAddress().setCountry("Sri Lanka");

        req.getItems().add(new Item(null, "Door bell wireless", 1, 1000.0));
        req.setNotifyUrl("https://your-callback-url.com");

        // Start PayHere Payment Activity
        Intent intent = new Intent(PaymentAddressActivity.this, PHMainActivity.class);
        intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);

        // Enable PayHere sandbox mode for testing
        PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);

        payHereLauncher.launch(intent);
    }
}
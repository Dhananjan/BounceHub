package lk.javainstitute.bouncehub;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.JointType;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.maps.model.RoundCap;

import java.util.ArrayList;

public class LocationActivity extends AppCompatActivity {
    DrawerLayout drawerLayout;
    ImageView menu;
    LinearLayout home, shop, cart, profile, location;
    GoogleMap googleMap;
    ArrayList<LatLng> lines;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_location);

        drawerLayout = findViewById(R.id.drawerLayout);
        menu = findViewById(R.id.menu);
        home = findViewById(R.id.home);
        shop = findViewById(R.id.shop);
        cart = findViewById(R.id.cart);
        profile = findViewById(R.id.profile);
        location = findViewById(R.id.location);

        menu.setOnClickListener(view -> openDrawer(drawerLayout));
        home.setOnClickListener(view -> redirectActivity(LocationActivity.this, NavDrawerActivity.class));
        shop.setOnClickListener(view -> redirectActivity(LocationActivity.this, ShopActivity.class));
        cart.setOnClickListener(view -> redirectActivity(LocationActivity.this, CartActivity.class));
        profile.setOnClickListener(view -> redirectActivity(LocationActivity.this, ProfileActivity.class));
        location.setOnClickListener(view -> recreate());

        SharedPreferences sharedPreferences = getSharedPreferences("UserData", MODE_PRIVATE);
        String name = sharedPreferences.getString("name", "Default Name");
        String email = sharedPreferences.getString("email", "Default Email");

        // Set user details
        TextView nameTextView = findViewById(R.id.textView9);
        TextView emailTextView = findViewById(R.id.textView11);
        nameTextView.setText(name);
        emailTextView.setText(email);

        // Initialize Google Map
        SupportMapFragment supportMapFragment = new SupportMapFragment();
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.add(R.id.fragmentLocation, supportMapFragment);
        fragmentTransaction.commit();

        supportMapFragment.getMapAsync(new OnMapReadyCallback() {
            @Override
            public void onMapReady(@NonNull GoogleMap gMap) {
                Log.i("App-bounce-hub", "Google Map is ready.");
                googleMap = gMap;

                // Default locations
                LatLng shopLocation = new LatLng(6.961170822741236, 79.99504166913505); // Bounce Hub Shop
                LatLng defaultLocation = new LatLng(6.917728787199625, 79.85309664390908); // Default starting location

                lines = new ArrayList<>();
                lines.add(new LatLng(6.952928185253965, 79.99257393176022));//Home
                lines.add(new LatLng(6.953151833842921, 79.9926704912761));
                lines.add(new LatLng(6.952842985763502, 79.99402232449849));
                lines.add(new LatLng(6.954302024904316, 79.99390430731239));
                lines.add(new LatLng(6.95501556794358, 79.99374337478594));
                lines.add(new LatLng(6.956655647892542, 79.99446220684902));
                lines.add(new LatLng(6.959776043852487, 79.99526686951987));
                lines.add(new LatLng(6.961490655343484, 79.99608226106616));
                lines.add(new LatLng(6.961539244793888, 79.99565713101079));
                lines.add(new LatLng(6.961170822741236, 79.99504166913505));


                googleMap.animateCamera(
                        CameraUpdateFactory.newCameraPosition(
                                new CameraPosition.Builder()
                                        .target(defaultLocation)
                                        .zoom(17)
                                        .build()
                        )
                );

                // Shop Location Button
                Button buttonShopLocation = findViewById(R.id.button4);
                buttonShopLocation.setOnClickListener(v -> {
                    googleMap.addMarker(
                            new MarkerOptions()
                                    .position(shopLocation)
                                    .title("Bounce Hub Shop")
                                    .icon(BitmapDescriptorFactory.fromResource(R.drawable.shop_map))
                    );
                    googleMap.animateCamera(
                            CameraUpdateFactory.newCameraPosition(
                                    new CameraPosition.Builder()
                                            .target(shopLocation)
                                            .zoom(17)
                                            .build()
                            )
                    );
                });

                // Current Location Button
                Button button = findViewById(R.id.button5);
                button.setOnClickListener(v ->
                        requestLocationPermission()
                );

                //Image Button
                ImageButton imageButton = findViewById(R.id.imageButton4);
                imageButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        googleMap.addPolyline(
                                new PolylineOptions()
                                        .addAll(lines)
                                        .width(15)
                                        .color(getColor(R.color.background1))
                                        .startCap(new RoundCap())
                                        .jointType(JointType.ROUND)
                        );

                    }
                });
            }

        });
    }


    private void requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(LocationActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(LocationActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(LocationActivity.this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            }, 101);
        } else {
            enableUserLocation();
        }
    }

    private void enableUserLocation() {
        if (googleMap != null && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            googleMap.setMyLocationEnabled(true);
            googleMap.getUiSettings().setCompassEnabled(true);
            googleMap.getUiSettings().setZoomControlsEnabled(true);

            // Move camera to user's location
            LatLng userLocation = new LatLng(6.952928185253965, 79.99257393176022); // Simulated user location
            googleMap.animateCamera(
                    CameraUpdateFactory.newCameraPosition(
                            new CameraPosition.Builder()
                                    .target(userLocation)
                                    .zoom(17)
                                    .build()
                    )
            );

            // Add marker for current location
            googleMap.addMarker(
                    new MarkerOptions()
                            .position(userLocation)
                            .title("Your Location")
                            .icon(BitmapDescriptorFactory.fromResource(R.drawable.curren_location))
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableUserLocation();
            } else {
                Log.i("app", "Permission Denied");
                Toast.makeText(this, "Permission denied. Cannot access location.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public static void openDrawer(DrawerLayout drawerLayout) {
        drawerLayout.openDrawer(GravityCompat.START);
    }

    public static void closeDrawer(DrawerLayout drawerLayout) {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        }
    }

    public static void redirectActivity(Activity activity, Class secondActivity) {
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

package lk.javainstitute.bouncehub;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;

import lk.javainstitute.bouncehub.adapter.ReturnAdapter;
import lk.javainstitute.bouncehub.adapter.UserAdapter;
import lk.javainstitute.bouncehub.model.Return;
import lk.javainstitute.bouncehub.model.User;

public class ContactSupportActivity extends AppCompatActivity {
    RecyclerView activeRecyclerView, blockedRecyclerView;
    ArrayList<User> userArrayList, blockedUsers;
    UserAdapter userAdapter, blockedAdapter;
    Button buttonUser;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_contact_support);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        Button buttonToLogin = findViewById(R.id.button23);
        buttonToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ContactSupportActivity.this, MainActivity2.class);
                startActivity(intent);
                finish();
            }
        });
        Button buttonToUser = findViewById(R.id.button12);
        buttonToUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ContactSupportActivity.this, AdminProductActivity.class);
                startActivity(intent);
                finish();
            }
        });
        Button buttonToDashboard = findViewById(R.id.button11);
        buttonToDashboard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ContactSupportActivity.this, AdminHomeActivity.class);
                startActivity(intent);
                finish();
            }
        });

        //Recycler View
        activeRecyclerView = findViewById(R.id.recyclerViewUserList);
        blockedRecyclerView = findViewById(R.id.recyclerViewBlockedUsers);

        userArrayList = new ArrayList<>();
        blockedUsers = new ArrayList<>();

        userAdapter = new UserAdapter(userArrayList, this, new UserAdapter.OnUserBlockListener() {
            @Override
            public void onUserBlocked(User user, int position) {
                // Move user to blocked list
                blockedUsers.add(user);
                userArrayList.remove(position);

                // Notify both adapters
                userAdapter.notifyItemRemoved(position);
                blockedAdapter.notifyItemInserted(blockedUsers.size() - 1);
            }
        });

        blockedAdapter = new UserAdapter(blockedUsers, this, null); // No block feature for blocked users

        activeRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        activeRecyclerView.setAdapter(userAdapter);

        blockedRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        blockedRecyclerView.setAdapter(blockedAdapter);

        firestore.collection("user").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        for (DocumentSnapshot document : task.getResult()) {
                            User user = document.toObject(User.class);
                            if (user != null) {
                                userArrayList.add(user);
                            }
                        }
                        // Notify adapter on the main thread
                        runOnUiThread(() -> userAdapter.notifyDataSetChanged());

                        Log.i("App-bouncehub", "User RecyclerView populated");
                    }
                })
                .addOnFailureListener(e ->
                        Log.e("App-bouncehub", "Error fetching users", e)
                );
    }
}
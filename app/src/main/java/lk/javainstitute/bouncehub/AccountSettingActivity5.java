package lk.javainstitute.bouncehub;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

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
import lk.javainstitute.bouncehub.model.Return;

public class AccountSettingActivity5 extends AppCompatActivity {
//    CategoryAdapter categoryAdapter;
    ArrayList<Return> returnArrayList;
    ReturnAdapter returnAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_account_setting5);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton button = findViewById(R.id.imageButtonBa);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AccountSettingActivity5.this, AdminHomeActivity.class);
                startActivity(intent);
                finish();
            }
        });
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        //Recycler View
        RecyclerView recyclerView = findViewById(R.id.recyclerViewRe);

        returnArrayList = new ArrayList<>();

        returnAdapter= new ReturnAdapter(returnArrayList, this);
        firestore.collection("return").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if(task.isSuccessful()){
                            QuerySnapshot documentSnapshots = task.getResult();
                            for (DocumentSnapshot document: documentSnapshots){
                                String name = document.getString("name");
                                String imageUrl = document.getString("imageUrl");
                                int qty = document.getLong("qty") != null ? document.getLong("qty").intValue() : 0;

                                returnArrayList.add(new Return(name, qty, imageUrl));
                            }
                            returnAdapter.notifyDataSetChanged();
                        }
                        Log.i("App-bouncehub","Category recyclerview is Done");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.i("App-bounce-app","Category recyclerview went wrong");
                    }
                });



        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(returnAdapter);


        Button button1 = findViewById(R.id.button22);
        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        Button button2 = findViewById(R.id.button22);
        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AccountSettingActivity5.this, ReturnRegisterActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}
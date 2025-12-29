package lk.javainstitute.bouncehub.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import lk.javainstitute.bouncehub.R;
import lk.javainstitute.bouncehub.SettingActivity;
import lk.javainstitute.bouncehub.model.Return;
import lk.javainstitute.bouncehub.model.User;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder>{

    ArrayList<User> userArrayList;
    Context context;
    OnUserBlockListener blockListener;


    public UserAdapter(ArrayList<User> userArrayList, Context context, OnUserBlockListener blockListener) {
        this.userArrayList = userArrayList;
        this.context = context;
        this.blockListener = blockListener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View inflatedView = inflater.inflate(R.layout.user_list_item, parent,false);
        UserAdapter.UserViewHolder userViewHolder = new UserAdapter.UserViewHolder(inflatedView);

        return userViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User userAdmin = userArrayList.get(position);

        // Set the product name and price
        holder.textView1.setText(userAdmin.getName());
        holder.textView2.setText(userAdmin.getEmail());
        holder.textView3.setText(userAdmin.getMobile());

        // Handle Block Button Click
        holder.blockBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Bounce Hub")
                    .setMessage("Are you sure you want to Block this user.")
                    .setPositiveButton(R.string.message_btn3, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            int currentPosition = holder.getAdapterPosition();
                            if (currentPosition != RecyclerView.NO_POSITION && blockListener != null) {
                                blockListener.onUserBlocked(userArrayList.get(currentPosition), currentPosition);
                            }
                        }
                    })
                    .show();
        });


    }

    @Override
    public int getItemCount() {
        return userArrayList.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {

        TextView textView1;
        TextView textView2;
        TextView textView3;
        Button blockBtn;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            textView1 = itemView.findViewById(R.id.textView77);
            textView2 = itemView.findViewById(R.id.textView78);
            textView3 = itemView.findViewById(R.id.textView79);
            blockBtn = itemView.findViewById(R.id.button24);

        }
    }
    // Interface to handle block event
    public interface OnUserBlockListener {
        void onUserBlocked(User user, int position);
    }
}

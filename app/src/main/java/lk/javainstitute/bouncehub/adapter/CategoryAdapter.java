package lk.javainstitute.bouncehub.adapter;

import static lk.javainstitute.bouncehub.R.drawable.tenisball;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import lk.javainstitute.bouncehub.R;
import lk.javainstitute.bouncehub.ShopActivity;
import lk.javainstitute.bouncehub.model.Category;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>{

    ArrayList<Category> categoryArrayList;
    Context context; // Context for starting new Activity

    public CategoryAdapter(ArrayList<Category> categoryArrayList, Context context) {
        this.categoryArrayList = categoryArrayList;
        this.context = context;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View inflatedView = inflater.inflate(R.layout.category_item, parent,false);

        CategoryViewHolder categoryViewHolder = new CategoryViewHolder(inflatedView);

        return categoryViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {

        Category category = categoryArrayList.get(position);
        String categoryName = category.getName();

        holder.textView1.setText(categoryName);
        holder.textView2.setText(category.getText());

        if (categoryName.equals("Vollyball")){
            holder.imageView1.setImageResource(R.drawable.vollyball);
        } else if (categoryName.equals("Football")) {
            holder.imageView1.setImageResource(R.drawable.football);
        } else if (categoryName.equals("Tenisball")) {
            holder.imageView1.setImageResource(R.drawable.tenisball);
        }else if (categoryName.equals("White Leather")) {
            holder.imageView1.setImageResource(R.drawable.white_letherball);
        }else if (categoryName.equals("Red Leather")) {
            holder.imageView1.setImageResource(R.drawable.red_letherball);
        }

        holder.buttonMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, ShopActivity.class);
                intent.putExtra("category_name", categoryName); // Pass category name if needed
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categoryArrayList.size();
    }
    public void searchDataList(ArrayList<Category> searchList){
        categoryArrayList = searchList;
        notifyDataSetChanged();

    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder{

        ImageView imageView1;
        TextView textView1;
        TextView textView2;
        Button buttonMore;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView1 = itemView.findViewById(R.id.imageView10);
            textView1 = itemView.findViewById(R.id.textView7);
            textView2 = itemView.findViewById(R.id.textView10);
            buttonMore = itemView.findViewById(R.id.button8);

        }
    }
}

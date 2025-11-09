package com.tricosoft.replate;

import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;

public class SellerActivity extends AppCompatActivity {

    private EditText editText;
    private RecyclerView recyclerView;
    private ArrayList<HashMap<String, String>> arrayList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller);

        editText = findViewById(R.id.etSearch);
        recyclerView = findViewById(R.id.recyclerView);

        // সার্চ বারে ক্লিক করলে SearchActivity খোলে
        editText.setOnClickListener(v -> {
            startActivity(new Intent(SellerActivity.this, SearchActivity.class));
        });

        // সব পোস্ট লোড করো
        loadAllPosts();
    }

    private void loadAllPosts() {
        String url = "http://192.168.100.14/app/post/get_all_post.php";

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("key", Mymethods.mykey);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonObject,
                response -> {
                    try {
                        String status = response.getString("status");
                        if (status.equals("success")) {
                            JSONArray jsonArray = response.getJSONArray("posts");
                            arrayList.clear();

                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject postObj = jsonArray.getJSONObject(i);
                                HashMap<String, String> map = new HashMap<>();
                                map.put("title", postObj.getString("title"));
                                map.put("description", postObj.getString("description"));
                                map.put("location", postObj.getString("location"));
                                map.put("price", postObj.getString("price"));
                                map.put("mobail", postObj.getString("mobail"));
                                map.put("image", postObj.getString("image_url"));
                                map.put("date", postObj.getString("date"));
                                arrayList.add(map);
                            }

                            recyclerView.setLayoutManager(new LinearLayoutManager(SellerActivity.this));
                            recyclerView.setAdapter(new MyAdapter());

                        } else {
                            Toast.makeText(SellerActivity.this, "No posts found", Toast.LENGTH_SHORT).show();
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(SellerActivity.this, "Data parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(SellerActivity.this, "Network error", Toast.LENGTH_SHORT).show()
        );

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

    // ================= Adapter =================
    private class MyAdapter extends RecyclerView.Adapter<MyAdapter.MyViewHolder> {

        class MyViewHolder extends RecyclerView.ViewHolder {
            ImageView imgPost;
            TextView tvTitle, tvDescription, tvDate;
            LinearLayout layout;

            MyViewHolder(@NonNull View itemView) {
                super(itemView);
                imgPost = itemView.findViewById(R.id.imgPost);
                tvTitle = itemView.findViewById(R.id.tvTitle);
                tvDescription = itemView.findViewById(R.id.tvDescription);
                tvDate = itemView.findViewById(R.id.tvDate);
                layout = itemView.findViewById(R.id.layout_post);
            }
        }

        @NonNull
        @Override
        public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.home_item_post, parent, false);
            return new MyViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
            HashMap<String, String> map = arrayList.get(position);

            String title = map.get("title");
            String description = map.get("description");
            String location = map.get("location");
            String price = map.get("price");
            String mobail = map.get("mobail");
            String image = map.get("image");
            String date = map.get("date");

            holder.tvTitle.setText(title);
            holder.tvDescription.setText(description);
            holder.tvDate.setText(date);

            if (image != null && !image.isEmpty()) {
                Picasso.get()
                        .load(image)
                        .placeholder(R.drawable.img)
                        .error(R.drawable.ic_launcher_background)
                        .into(holder.imgPost);
            }

            holder.layout.setOnClickListener(v -> {
                Intent intent = new Intent(SellerActivity.this, post_details.class);
                intent.putExtra("TITLE", title);
                intent.putExtra("DESCRIPTION", description);
                intent.putExtra("LOCATION", location);
                intent.putExtra("PRICE", price);
                intent.putExtra("MOBILE", mobail);
                intent.putExtra("DATE", date);
                intent.putExtra("IMAGE_URL", image);
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return arrayList.size();
        }
    }
}

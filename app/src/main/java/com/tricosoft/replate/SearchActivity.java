package com.tricosoft.replate;

import static java.security.AccessController.getContext;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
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

import java.util.ArrayList;
import java.util.HashMap;

public class SearchActivity extends AppCompatActivity {

    SearchView searchView;
    RecyclerView recyclerView;
    ArrayList<HashMap<String, String>> searchResults = new ArrayList<>();
    HashMap<String, String> hashMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        searchView = findViewById(R.id.searchView);
        recyclerView = findViewById(R.id.searchRecyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new SearchAdapter());

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (!query.isEmpty()) {
                    performSearch(query);
                }
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
    }

    private void performSearch(String query) {
        String url = "http://192.168.100.14/app/post/search_post.php"; // সার্ভার URL

        JSONObject obj = new JSONObject();
        try {
            obj.put("key", "sinha111");
            obj.put("search", query);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, obj,
                response -> {
                    try {
                        String status = response.getString("status");
                        if (status.equals("success")) {
                            searchResults.clear();
                            JSONArray array = response.getJSONArray("posts");
                            for (int i = 0; i < array.length(); i++) {
                                JSONObject post = array.getJSONObject(i);
                                hashMap = new HashMap<>();
                                hashMap.put("title", post.getString("title"));
                                hashMap.put("description", post.getString("description"));
                                hashMap.put("location", post.getString("location"));
                                hashMap.put("price", post.getString("price"));
                                hashMap.put("mobail", post.getString("mobail"));
                                hashMap.put("image", post.getString("image_url"));
                                hashMap.put("date", post.getString("date"));
                                searchResults.add(hashMap);
                            }
                            recyclerView.getAdapter().notifyDataSetChanged();
                        } else {
                            searchResults.clear();
                            recyclerView.getAdapter().notifyDataSetChanged();
                            Toast.makeText(this, "No posts found", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show());

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

    // ================== Adapter ==================
    public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.ViewHolder> {

        public class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imgPost;
            TextView tvTitle, tvDescription, tvDate;
            LinearLayout layout;

            public ViewHolder(@NonNull View itemView) {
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
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View myview = LayoutInflater.from(parent.getContext()).inflate(R.layout.home_item_post, parent, false);
            return new ViewHolder(myview);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            hashMap = searchResults.get(position);

            String title = hashMap.get("title");
            String description = hashMap.get("description");
            String image = hashMap.get("image");
            String date = hashMap.get("date");
            String location = hashMap.get("location");
            String price = hashMap.get("price");
            String mobail = hashMap.get("mobail");

            holder.tvTitle.setText(title);
            holder.tvDescription.setText(description);
            holder.tvDate.setText(date);

            if (image != null && !image.isEmpty()) {
                Picasso.get().load(image)
                        .placeholder(R.drawable.img)
                        .error(R.drawable.ic_launcher_background)
                        .into(holder.imgPost);
            }


            holder.layout.setOnClickListener(v -> {
                Intent intent = new Intent(SearchActivity.this, post_details.class);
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
            return searchResults.size();
        }
    }
}

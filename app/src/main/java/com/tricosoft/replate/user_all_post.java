package com.tricosoft.replate;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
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

public class user_all_post extends Fragment {

    private RecyclerView recyclerView;
    private ArrayList<HashMap<String, String>> arrayList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View myview = inflater.inflate(R.layout.fragment_user_all_post, container, false);

        recyclerView = myview.findViewById(R.id.recyclerView);

        // SharedPreferences থেকে user_id নেওয়া
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("Myapp", Context.MODE_PRIVATE);
        String user_id = sharedPreferences.getString("user_id", "0");

        // Fetch all posts
        fetchUserPosts(user_id);

        return myview;
    }

    private void fetchUserPosts(String user_id) {
        String url = "http://192.168.100.14/app/post/get_user_post.php";

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("key", Mymethods.mykey);
            jsonObject.put("user_id", user_id);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonObject,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {
                            JSONArray postsArray = response.getJSONArray("posts");
                            arrayList.clear();

                            for (int i = 0; i < postsArray.length(); i++) {
                                JSONObject obj = postsArray.getJSONObject(i);
                                HashMap<String, String> map = new HashMap<>();
                                map.put("title", obj.getString("title"));
                                map.put("description", obj.getString("description"));
                                map.put("location", obj.getString("location"));
                                map.put("price", obj.getString("price"));
                                map.put("mobail", obj.getString("mobail"));
                                map.put("image", obj.getString("image_url"));
                                map.put("date", obj.getString("date"));
                                arrayList.add(map);
                            }

                            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
                            recyclerView.setAdapter(new PostAdapter());

                        } else {
                            Toast.makeText(getContext(), "No posts found.", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Data parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(getContext(), "Server error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        );

        request.setRetryPolicy(new DefaultRetryPolicy(
                50000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);
    }

    // ================= Adapter =================
    private class PostAdapter extends RecyclerView.Adapter<PostAdapter.PostViewHolder> {

        class PostViewHolder extends RecyclerView.ViewHolder {
            ImageView imgPost;
            TextView tvTitle, tvDescription, tvDate;
            LinearLayout layout;

            PostViewHolder(@NonNull View itemView) {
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
        public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.home_item_post, parent, false);
            return new PostViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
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
                Intent intent = new Intent(getContext(), post_details.class);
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

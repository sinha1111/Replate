package com.tricosoft.replate;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.squareup.picasso.Picasso;
import com.tricosoft.replate.Mymethods;

import org.json.JSONException;
import org.json.JSONObject;

public class user_profile extends Fragment {

    ImageView profile_image;
    TextView user_name, user_email, user_category, user_mobail;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View myview = inflater.inflate(R.layout.fragment_user_profile, container, false);

        // 🔹 UI Elements
        profile_image = myview.findViewById(R.id.profile_image);
        user_name = myview.findViewById(R.id.user_name);
        user_email = myview.findViewById(R.id.user_email);
        user_category = myview.findViewById(R.id.user_category);
        user_mobail = myview.findViewById(R.id.user_mobail);

        // 🔹 SharedPreferences থেকে email নেওয়া
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("Myapp", Context.MODE_PRIVATE);
        String email = sharedPreferences.getString("email", "");

        if (email.isEmpty()) {
            Toast.makeText(getContext(), "User email not found!", Toast.LENGTH_SHORT).show();
            return myview;
        }

        // 🔹 Server URL
        String url = "http://192.168.100.14/app/profile/get_user_profile.php";

        // 🔹 Request JSON তৈরি করা
        JSONObject postData = new JSONObject();
        try {
            postData.put("key", Mymethods.mykey);
            postData.put("email", email);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // 🔹 Volley Request পাঠানো
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, postData,
                response -> {
                    try {
                        if (response.getString("status").equals("success")) {

                            JSONObject user = response.getJSONObject("user");

                            String name = user.getString("name");
                            String userEmail = user.getString("email");
                            String category = user.getString("category");
                            String mobail = user.getString("mobail");
                            String image = user.getString("image");

                            // 🔹 ডাটা UI তে বসানো
                            user_name.setText(name);
                            user_email.setText(userEmail);
                            user_category.setText(category);
                            user_mobail.setText(mobail);

                            if (image != null && !image.isEmpty()) {
                                Picasso.get().load(image).placeholder(R.drawable.img).into(profile_image);
                            }

                        } else {
                            Toast.makeText(getContext(), "User not found!", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(getContext(), "JSON Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(getContext(), "Network Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        );

        // 🔹 Queue তে Add করা
        RequestQueue queue = Volley.newRequestQueue(requireContext());
        queue.add(request);

        return myview;
    }
}

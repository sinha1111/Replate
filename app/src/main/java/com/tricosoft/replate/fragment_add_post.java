package com.tricosoft.replate;

import static android.content.Context.MODE_PRIVATE;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;

import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.github.dhaval2404.imagepicker.ImagePicker;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;


public class fragment_add_post extends Fragment {

    TextView post_location,post_description,post_price,post_mobail,post_title;
    Button submit_post;
    ImageView post_image,select_icon;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment]
        View myview=inflater.inflate(R.layout.fragment_add_post, container, false);


        post_title=myview.findViewById(R.id.post_title);
        post_description=myview.findViewById(R.id.post_description);
        post_location=myview.findViewById(R.id.post_location);
        post_price=myview.findViewById(R.id.post_price);
        post_mobail=myview.findViewById(R.id.post_mobile);
        post_image=myview.findViewById(R.id.post_image);
        select_icon=myview.findViewById(R.id.select_icon);



        submit_post.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String title = post_title.getText().toString();
                String description = post_description.getText().toString();
                String location = post_location.getText().toString();
                String price = post_price.getText().toString();
                String mobail = post_mobail.getText().toString();

                BitmapDrawable bitmapDrawable = (BitmapDrawable) post_image.getDrawable();
                Bitmap bitmap = bitmapDrawable.getBitmap();
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 50, byteArrayOutputStream);
                byte[] imagebyte = byteArrayOutputStream.toByteArray();
                String image = Base64.encodeToString(imagebyte, Base64.DEFAULT);

                // SharedPreferences থেকে user_id নিন
                SharedPreferences sharedPreferences = requireContext().getSharedPreferences("Myapp", MODE_PRIVATE);
                String userId = sharedPreferences.getString("user_id", "");


                // Volley POST request
                String url = "http://192.168.100.14/app/posts/add_post.php";

                StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                Toast.makeText(getContext(), "Post submitted successfully", Toast.LENGTH_SHORT).show();
                                // Optional: Activity clear বা reset
                            }
                        },
                        new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        }) {
                    @Override
                    protected Map<String, String> getParams() {
                        Map<String, String> params = new HashMap<>();

                        try {
                            params.put("mobail", Mymethods.encryptdata(post_mobail.getText().toString()));
                            params.put("user_id", userId);
                            params.put("title", title);
                            params.put("description", description);
                            params.put("location", location);
                            params.put("price", price);
                            params.put("image", image);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                        params.put("key",Mymethods.mykey);
                        return params;
                    }
                };

                // RequestQueue এ যোগ করা
                RequestQueue requestQueue = Volley.newRequestQueue(getContext());
                requestQueue.add(stringRequest);
            }
        });


        ActivityResultLauncher<Intent> launcher=registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                if(result.getResultCode()== Activity.RESULT_OK){

                    Intent intent=result.getData();
                    Uri uri=intent.getData();
                    try {
                        Bitmap bitmap= MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(),uri);
                        post_image.setImageBitmap(bitmap);

                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }

                }

            }
        });



        select_icon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                ImagePicker.with(fragment_add_post.this)
                        .crop()	    			//Crop image(Optional), Check Customization for more option
                        .compress(1024)			//Final image size will be less than 1 MB(Optional)
                        .maxResultSize(1080, 1080)	//Final image resolution will be less than ;;1080 x 1080(Optional)
                        .createIntent(new Function1<Intent, Unit>() {
                            @Override
                            public Unit invoke(Intent intent) {

                                launcher.launch(intent);
                                return null;
                            }
                        });



            }
        });





















        return myview;

















    }
}
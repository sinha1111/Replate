package com.tricosoft.replate;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.github.dhaval2404.imagepicker.ImagePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.tricosoft.replate.Login;
import com.tricosoft.replate.MainActivity;
import com.tricosoft.replate.Mymethods;
import com.tricosoft.replate.R;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public class Signup extends AppCompatActivity {

    TextInputEditText edname, edemail, edpassword, edmobail, edlocation;
    Button btnSignup, btnLogin;
    ImageView Profileimage, Addimage;
    Spinner spinnerUserType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Edge to edge support
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 🔹 Initialize views
        edname = findViewById(R.id.name);
        edemail = findViewById(R.id.email);
        edpassword = findViewById(R.id.password);
        edmobail = findViewById(R.id.mobail);
        edlocation = findViewById(R.id.location);
        btnSignup = findViewById(R.id.btnSignup);
        btnLogin = findViewById(R.id.btnLogin);
        Profileimage = findViewById(R.id.ProfileImage);
        Addimage = findViewById(R.id.AddImage);
        spinnerUserType = findViewById(R.id.spinnerUserType);

        // 🔹 Login button click
        btnLogin.setOnClickListener(v -> {
            startActivity(new Intent(Signup.this, Login.class));
            finish();
        });

        // 🔹 Signup button click
        btnSignup.setOnClickListener(view -> {

            String name = edname.getText().toString().trim();
            String email = edemail.getText().toString().trim();
            String password = edpassword.getText().toString().trim();
            String mobail = edmobail.getText().toString().trim();
            String location = edlocation.getText().toString().trim();
            String category = spinnerUserType.getSelectedItem().toString();

            // ✅ Validation: check empty fields
            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || mobail.isEmpty() || location.isEmpty()) {
                Toast.makeText(Signup.this, "Please fill all the fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ Validation: profile image selected
            if (Profileimage.getDrawable() == null) {
                Toast.makeText(Signup.this, "Please select a profile image", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ Convert image to Base64
            BitmapDrawable bitmapDrawable = (BitmapDrawable) Profileimage.getDrawable();
            Bitmap bitmap = bitmapDrawable.getBitmap();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, byteArrayOutputStream);
            byte[] imagebyte = byteArrayOutputStream.toByteArray();
            String image = Base64.encodeToString(imagebyte, Base64.DEFAULT);

            // 🔹 URL of PHP API
            String url = "http://192.168.100.14/app/user_sign_up/accaunt_create.php";

            // 🔹 Send data using Volley
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                    response -> {
                        if (response.contains("sign_up success")) {
                            SharedPreferences sharedPreferences = getSharedPreferences("Myapp", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("email", email);
                            editor.apply();

                            Toast.makeText(Signup.this, "Sign Up Success", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(Signup.this, MainActivity.class));
                            finish();
                        } else {
                            Toast.makeText(Signup.this, "Sign Up Failed", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> new AlertDialog.Builder(Signup.this)
                            .setTitle("Error")
                            .setMessage(error.toString())
                            .create()
                            .show()
            ) {
                @Nullable
                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> mymap = new HashMap<>();
                    mymap.put("name", name);
                    try {
                        mymap.put("email", Mymethods.encryptdata(email));
                        mymap.put("password", password);
                        mymap.put("mobail", mobail);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    mymap.put("image", image);
                    mymap.put("location", location);
                    mymap.put("category", category);
                    mymap.put("key", Mymethods.mykey);
                    return mymap;
                }
            };

            stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                    1000,
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            ));

            RequestQueue requestQueue = Volley.newRequestQueue(Signup.this);
            requestQueue.add(stringRequest);

        });

        // 🔹 ImagePicker result
        ActivityResultLauncher<Intent> launcher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent intent = result.getData();
                        Uri uri = intent.getData();
                        try {
                            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                            Profileimage.setImageBitmap(bitmap);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                });

        // 🔹 Add Image click
        Addimage.setOnClickListener(v -> ImagePicker.with(Signup.this)
                .crop()
                .compress(1024)
                .maxResultSize(1080, 1080)
                .createIntent(intent -> {
                    launcher.launch(intent);
                    return null;
                }));
    }
}

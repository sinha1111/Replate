package com.tricosoft.replate;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;
import com.tricosoft.replate.MainActivity;
import com.tricosoft.replate.Mymethods;
import com.tricosoft.replate.R;
import com.tricosoft.replate.Signup;

import java.util.HashMap;
import java.util.Map;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.annotation.Nullable;

public class Login extends AppCompatActivity {

    Button btnSignup, btnLogin;
    TextInputEditText edEmail, edPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Edge to edge support
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnSignup = findViewById(R.id.btnsignup);
        btnLogin = findViewById(R.id.btnLogin);
        edEmail = findViewById(R.id.email);
        edPassword = findViewById(R.id.password);

        // 🔹 Signup button
        btnSignup.setOnClickListener(v -> {
            startActivity(new Intent(Login.this, Signup.class));
        });

        // 🔹 Login button
        btnLogin.setOnClickListener(v -> {

            String email = edEmail.getText().toString().trim();
            String password = edPassword.getText().toString().trim();

            // ✅ Validation: check empty fields
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(Login.this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🔹 URL of login PHP
            String url = "http://192.168.100.14/app/login.php";

            // 🔹 Volley request
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                    response -> {
                        if (response.contains("valid user")) {
                            SharedPreferences sharedPreferences = getSharedPreferences("Myapp", MODE_PRIVATE);
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("email", email);
                            editor.apply();

                            Toast.makeText(Login.this, "Login Success", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(Login.this, MainActivity.class));
                            finish();
                        } else {
                            Toast.makeText(Login.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> new AlertDialog.Builder(Login.this)
                            .setTitle("Error")
                            .setMessage("Server connection failed! Please check your network or server.")
                            .create()
                            .show()
            ) {
                @Nullable
                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> mymap = new HashMap<>();
                    try {
                        mymap.put("email", Mymethods.encryptdata(email));
                        mymap.put("password", password);
                        mymap.put("key", Mymethods.mykey);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    return mymap;
                }
            };

            stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                    10000,  // 10 seconds
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            ));



            RequestQueue requestQueue = Volley.newRequestQueue(Login.this);
            requestQueue.add(stringRequest);

        });
    }
}

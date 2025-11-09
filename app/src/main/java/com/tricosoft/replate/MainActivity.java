package com.tricosoft.replate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    MaterialToolbar materialToolbar;
    FrameLayout frameLayout;
    NavigationView navigationView;
    View headerview;
    TextView user_mobail;
    TextView user_location;
    TextView user_name;
    ImageView profile_image;
    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        drawerLayout=findViewById(R.id.drawerLayout);
        materialToolbar=findViewById(R.id.toolbar);
        frameLayout=findViewById(R.id.frameLayout);
        navigationView=findViewById(R.id.navigationView);
        headerview=navigationView.getHeaderView(0);
        user_mobail=headerview.findViewById(R.id.user_mobail);
        user_name=headerview.findViewById(R.id.user_name);
        user_location=headerview.findViewById(R.id.user_location);
        profile_image=headerview.findViewById(R.id.profile_image);



        sharedPreferences = getSharedPreferences("Myapp", MODE_PRIVATE);
        String email = sharedPreferences.getString("email", "");
        try {
            Mymethods.mykey=Mymethods.encryptdata("sinha111");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        if (email.length()<=0){
            startActivity(new Intent(MainActivity.this,Login.class));
            finish();
        }else {
            objectrequest();
        }





        //=================================================

        ActionBarDrawerToggle toggle=new ActionBarDrawerToggle(
                MainActivity.this,drawerLayout,materialToolbar,R.string.open_drawer,R.string.close_drawer

        );
        //=========================================================================

        FragmentManager fragmentManager=getSupportFragmentManager();
        FragmentTransaction fragmentTransaction=fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frameLayout,new home_desing());
        fragmentTransaction.commit();

        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {

                if (menuItem.getItemId()==R.id.nav_home){

                    FragmentManager fragmentManager=getSupportFragmentManager();
                    FragmentTransaction fragmentTransaction=fragmentManager.beginTransaction();
                    fragmentTransaction.replace(R.id.frameLayout,new home_desing());
                    fragmentTransaction.commit();

                    drawerLayout.closeDrawer(GravityCompat.START);


                }if (menuItem.getItemId()==R.id.nav_my_posts){


                    FragmentManager fragmentManager=getSupportFragmentManager();
                    FragmentTransaction fragmentTransaction=fragmentManager.beginTransaction();
                    fragmentTransaction.replace(R.id.frameLayout,new user_all_post());
                    fragmentTransaction.commit();
                    drawerLayout.closeDrawer(GravityCompat.START);



                }if (menuItem.getItemId()==R.id.nav_profile){



                    FragmentManager fragmentManager=getSupportFragmentManager();
                    FragmentTransaction fragmentTransaction=fragmentManager.beginTransaction();
                    fragmentTransaction.replace(R.id.frameLayout,new home_desing());
                    fragmentTransaction.commit();
                    drawerLayout.closeDrawer(GravityCompat.START);




                }if (menuItem.getItemId()==R.id.nav_logout){




                    // 1️⃣ SharedPreferences থেকে email ফাঁকা করা
                    sharedPreferences = getSharedPreferences("Myapp", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString("email", ""); // email মুছে দিচ্ছি
                    editor.apply();

                    // 2️⃣ Login activity তে পাঠানো
                    Intent intent = new Intent(MainActivity.this, Login.class);
                    // আগের সব activity clear করে দিচ্ছি যাতে back চাপলে আবার ফিরে না আসে
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);

                    // 3️⃣ Optional: Drawer বন্ধ করা
                    drawerLayout.closeDrawer(GravityCompat.START);

                    // 4️⃣ Optional: Toast দেখানো
                    Toast.makeText(MainActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();


                 /*
                    FragmentManager fragmentManager=getSupportFragmentManager();
                    FragmentTransaction fragmentTransaction=fragmentManager.beginTransaction();
                    fragmentTransaction.replace(R.id.frameLayout,new home_desing());
                    fragmentTransaction.commit();
                    drawerLayout.closeDrawer(GravityCompat.START);*/




                }if (menuItem.getItemId()==R.id.nav_settings){

                    FragmentManager fragmentManager=getSupportFragmentManager();
                    FragmentTransaction fragmentTransaction=fragmentManager.beginTransaction();
                    fragmentTransaction.add(R.id.frameLayout,new home_desing());
                    fragmentTransaction.commit();
                    drawerLayout.closeDrawer(GravityCompat.START);




                }


                return true;
            }
        });



    }

    //==================================================
    private void objectrequest() {

        String url = "http://192.168.100.14/app/home/";

        JSONObject Object = new JSONObject();
        try {
            Object.put("key", Mymethods.mykey);
            Object.put("email", sharedPreferences.getString("email", ""));
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, Object,
                response -> {
                    try {
                        // প্রথমে status check করো
                        String status = response.getString("status");
                        if (status.equalsIgnoreCase("success")) {

                            JSONObject user = response.getJSONObject("user");

                            String name = user.getString("name");
                            String location = user.getString("location");
                            String image = user.getString("image");
                            String mobail = user.getString("mobail");
                            String userId = user.getString("user_id");
                            String category = user.getString("category");

                            user_name.setText(name);
                            user_mobail.setText(mobail);
                            user_location.setText(location);
                            Picasso.get().load(image).into(profile_image);

                            // user_id save করা
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("user_id", userId);
                            editor.apply();

                            // যদি category = seller হয় তাহলে SellerActivity খুলবে
                            if (category.equalsIgnoreCase("Buyer")) {
                                Intent intent = new Intent(MainActivity.this, SellerActivity.class);
                                startActivity(intent);
                                finish();
                            }

                        } else {
                            Toast.makeText(MainActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(MainActivity.this, "Data parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(MainActivity.this, "Server error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        );

        RequestQueue requestQueue = Volley.newRequestQueue(MainActivity.this);
        requestQueue.add(jsonObjectRequest);
    }



    //========================================================
}
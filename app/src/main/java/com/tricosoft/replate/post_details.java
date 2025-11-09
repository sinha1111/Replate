package com.tricosoft.replate;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.squareup.picasso.Picasso;

public class post_details extends AppCompatActivity {

    ImageView imageView;
    TextView title, description, location, price, mobail, date;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_details);

        imageView = findViewById(R.id.imgPostDetail);
        title = findViewById(R.id.tvTitleDetail);
        description = findViewById(R.id.tvDescriptionDetail);
        location = findViewById(R.id.tvLocationDetail);
        price = findViewById(R.id.tvPriceDetail);
        mobail = findViewById(R.id.tvMobileDetail);
        date = findViewById(R.id.tvDateDetail);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            title.setText(extras.getString("TITLE"));
            description.setText(extras.getString("DESCRIPTION"));
            location.setText(extras.getString("LOCATION"));
            price.setText(extras.getString("PRICE"));
            mobail.setText(extras.getString("MOBILE"));
            date.setText(extras.getString("DATE"));

            String imageUrl = extras.getString("IMAGE_URL");
            if (imageUrl != null && !imageUrl.isEmpty()) {
                Picasso.get().load(imageUrl).into(imageView);
            }
        }
    }
}

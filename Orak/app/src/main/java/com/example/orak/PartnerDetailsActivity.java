package com.example.orak;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.orak.entities.Partner;

public class PartnerDetailsActivity extends AppCompatActivity {

    private TextView name, address, bulstat, email, id, phone;
    private Button updatePartner, star;
    private String partnerName, partnerAddress, partnerBulstat, partnerEmail, partnerId, partnerPhone;
    private Partner partner;
    private DB db;
    private boolean favourite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.partner_details);
        db = new DB(this);

        name = findViewById(R.id.name_details); address = findViewById(R.id.address_details);
        bulstat = findViewById(R.id.bulstat_details); email = findViewById(R.id.email_details);
        id = findViewById(R.id.id_details); phone = findViewById(R.id.phone_details);
        updatePartner = findViewById(R.id.btnUpdate_details); star = findViewById(R.id.favourites);

        Intent incomingIntent = getIntent();

        if(incomingIntent != null){
            partnerName = incomingIntent.getStringExtra("name");
            partnerAddress = incomingIntent.getStringExtra("address");
            partnerBulstat = incomingIntent.getStringExtra("bulstat");
            partnerId = incomingIntent.getStringExtra("id");
            partnerEmail = incomingIntent.getStringExtra("email");
            partnerPhone = incomingIntent.getStringExtra("phone");

            favourite = checkIfFavourite(Integer.parseInt(partnerId));
            if(favourite){
                star.setForeground(AppCompatResources.getDrawable(this, R.drawable.baseline_star_yellow_24));
            }

            partner = new Partner(partnerName, partnerPhone, partnerAddress, partnerBulstat, partnerEmail, Integer.parseInt(partnerId));

            /*
            Possible improvements:
            1. Concatenate "BG" in front of BULSTAT
            2. Put labels for fields.
            Currently I did not put any labels on fields because I liked how the Activity looked like a
            businessman's personal card.
             */
            name.setText(partnerName); address.setText(partnerAddress); bulstat.setText(partnerBulstat);
            email.setText(partnerEmail); id.setText(partnerId); phone.setText(partnerPhone);

            updatePartner.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent updateIntent = new Intent(PartnerDetailsActivity.this, UpdatePartnerActivity.class);
                    updateIntent.putExtra("updateName", partnerName);
                    updateIntent.putExtra("updatePhone", partnerPhone);
                    updateIntent.putExtra("updateAddress", partnerAddress);
                    updateIntent.putExtra("updateBulstat", partnerBulstat);
                    updateIntent.putExtra("updateEmail", partnerEmail);
                    updateIntent.putExtra("updateId", partnerId);
                    startActivity(updateIntent);
                }});
            refreshStar();
        }

        star.setOnClickListener(v -> {
            if(favourite) {
                db.deletePartner(Integer.parseInt(partnerId));
            } else {
                db.createPartner(partner);
            }
            refreshStar();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (partnerId != null) {
            refreshStar();
        }
    }

    private void refreshStar() {
        favourite = checkIfFavourite(Integer.parseInt(partnerId));
        Drawable starDrawable = favourite ?
                AppCompatResources.getDrawable(this, R.drawable.baseline_star_yellow_24) :
                AppCompatResources.getDrawable(this, R.drawable.baseline_star_shadow_24);
        star.setForeground(starDrawable);
    }

    public boolean checkIfFavourite(int id){
        if(db.findById(id) != null){
            favourite = true;
            return true;
        }
        return false;
    }

}
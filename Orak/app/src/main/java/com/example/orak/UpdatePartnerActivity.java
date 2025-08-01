package com.example.orak;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.orak.entities.Contragent;
import com.example.orak.entities.Partner;
import com.example.orak.services.PartnersAPI;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class UpdatePartnerActivity extends AppCompatActivity {

    private EditText name, address, bulstat, email, phone;
    // Id field is read-only. When sending POST request to server with modified Id, the server returns
    // "true" but nothing happens (no data is updated). Since the server uses the Id param to send update
    // requests to the DB, it makes no sense for this field to be an EditText.
    private TextView id;
    private Button updatePartner;
    private String partnerName, partnerAddress, partnerBulstat, partnerEmail, partnerId, partnerPhone;
    private DB db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.partner_update);
        db = new DB(this);

        name = findViewById(R.id.name_change); address = findViewById(R.id.address_change);
        bulstat = findViewById(R.id.bulstat_change); email = findViewById(R.id.email_change);
        id = findViewById(R.id.id_change); phone = findViewById(R.id.phone_change);
        updatePartner = findViewById(R.id.btnUpdate_updateActivity);

        Intent incomingIntent = getIntent();

        if(incomingIntent != null) {
            partnerName = incomingIntent.getStringExtra("updateName");
            partnerAddress = incomingIntent.getStringExtra("updateAddress");
            partnerBulstat = incomingIntent.getStringExtra("updateBulstat");
            partnerId = incomingIntent.getStringExtra("updateId");
            partnerEmail = incomingIntent.getStringExtra("updateEmail");
            partnerPhone = incomingIntent.getStringExtra("updatePhone");

            name.setText(partnerName);
            address.setText(partnerAddress);
            bulstat.setText(partnerBulstat);
            email.setText(partnerEmail);
            id.setText(partnerId);
            phone.setText(partnerPhone);
        }

        updatePartner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Retrofit retrofit = new Retrofit.Builder()
                        .baseUrl("http://178.254.232.4:2727/TradeServices.svc/")
                        .addConverterFactory(GsonConverterFactory.create())
                        .build();

                PartnersAPI api = retrofit.create(PartnersAPI.class);

                Partner partner = new Partner(name.getText().toString(),phone.getText().toString(),address.getText().toString(),bulstat.getText().toString(),email.getText().toString(),Integer.parseInt(id.getText().toString()));
                Contragent contragent = new Contragent(partner);
                Call<Void> call = api.updatePartners(contragent);

                call.enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if(response.isSuccessful()){
                            Toast.makeText(UpdatePartnerActivity.this, "Updated successfully", Toast.LENGTH_SHORT).show();

                            if(db.findById(partner.getId()) != null) {
                                db.updatePartner(partner);
                            }

                            // Return to MainActivity to make a new request to server.
                            Intent backToTheBeginning = new Intent(UpdatePartnerActivity.this, MainActivity.class);
                            // First flag removes all activities above MainActivity from the stack, the second one relaunched MainActivity
                            backToTheBeginning.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(backToTheBeginning);
                            finish();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(UpdatePartnerActivity.this, "Error upon updating partner." + t.toString(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }
}
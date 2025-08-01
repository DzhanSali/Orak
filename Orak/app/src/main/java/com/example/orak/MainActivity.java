package com.example.orak;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.orak.entities.Partner;
import com.example.orak.recycler.RecyclerAdapter;
import com.example.orak.recycler.RecyclerItemListener;
import com.example.orak.services.PartnersAPI;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity implements RecyclerItemListener {

    private RecyclerView recyclerView;
    private List<Partner> viewItems = new ArrayList<>();
    private RecyclerView.Adapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    private SearchView searchView;
    private DB db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        db = new DB(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        searchView = findViewById(R.id.search_view);

        recyclerView = (RecyclerView) findViewById(R.id.recycler_view);
        //recyclerView.setHasFixedSize(true);
        // LayoutManager is used to tell RecyclerView how to position elements, while Adapter is used to bind data to the view
        // They are both a requirement for RecyclerView to work properly
        layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        adapter = new RecyclerAdapter(this, viewItems, this);
        recyclerView.setAdapter(adapter);
        callAPI();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                List<Partner> filteredPartners = new ArrayList<>();

                for(Partner p : viewItems){
                    if(p.getName().toUpperCase().contains(newText.toUpperCase())){
                        filteredPartners.add(p);
                    }
                }

                viewItems.clear();
                viewItems.addAll(filteredPartners);
                adapter.notifyDataSetChanged();

                if(newText.isEmpty()){
                    callAPI();
                }
                return true;
            }
        });
    }

    @Override
    public void onItemClicked(Partner partner) {
        Intent intent = new Intent(getApplicationContext(), PartnerDetailsActivity.class);
        intent.putExtra("name", partner.getName());
        intent.putExtra("phone", partner.getPhoneNumber());
        intent.putExtra("address", partner.getAddress());
        intent.putExtra("bulstat", partner.getBulstat());
        intent.putExtra("email", partner.getEmail());
        intent.putExtra("id", String.valueOf(partner.getId()));
        startActivity(intent);
    }

    private void callAPI(){
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://178.254.232.4:2727/TradeServices.svc/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        PartnersAPI api = retrofit.create(PartnersAPI.class);
        Call<List<Partner>> call = api.getPartners();

        call.enqueue(new Callback<List<Partner>>() {
            @Override
            public void onResponse(Call<List<Partner>> call, Response<List<Partner>> response) {
                if(response.isSuccessful()) {
                    viewItems.clear();
                    viewItems.addAll(response.body());
                    adapter.notifyDataSetChanged();
                }
                else {
                    Toast.makeText(MainActivity.this, "Server error", Toast.LENGTH_SHORT).show();
                    viewItems.clear();
                    viewItems.addAll(db.getAllPartners());
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<Partner>> call, Throwable t) {
                Toast.makeText(MainActivity.this, t.toString(), Toast.LENGTH_LONG).show();
                viewItems.clear();
                viewItems.addAll(db.getAllPartners());
                adapter.notifyDataSetChanged();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when coming back from PartnerDetailsActivity
        callAPI();
    }
}
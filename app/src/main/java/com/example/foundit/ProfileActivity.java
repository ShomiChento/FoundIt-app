package com.example.foundit;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ProfileActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private ItemAdapter adapter;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_profile);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        db = new DatabaseHelper(this);

        String[] u = db.getUser(Session.userId(this));
        if (u != null) ((TextView) findViewById(R.id.tvUser)).setText(u[0] + "\n" + u[1]);

        RecyclerView rv = findViewById(R.id.rv);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ItemAdapter(item -> {
            Intent i = new Intent(this, DetailsActivity.class);
            i.putExtra("item", item);
            startActivity(i);
        });
        rv.setAdapter(adapter);

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            Session.logout(this);
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.setItems(db.getItemsByUser(Session.userId(this)));
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}

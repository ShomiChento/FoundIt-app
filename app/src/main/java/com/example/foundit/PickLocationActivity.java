package com.example.foundit;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class PickLocationActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap map;
    private LatLng picked;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_pick_location);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        double lat = getIntent().getDoubleExtra("lat", 0);
        double lng = getIntent().getDoubleExtra("lng", 0);
        if (lat != 0 || lng != 0) picked = new LatLng(lat, lng);

        ((SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map)).getMapAsync(this);

        findViewById(R.id.btnConfirm).setOnClickListener(v -> {
            if (picked == null) {
                Toast.makeText(this, "Допри на мапата за да избереш место", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent r = new Intent();
            r.putExtra("lat", picked.latitude);
            r.putExtra("lng", picked.longitude);
            setResult(RESULT_OK, r);
            finish();
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap gm) {
        map = gm;
        map.getUiSettings().setZoomControlsEnabled(true);
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            map.setMyLocationEnabled(true); // копче за скок до моја локација
        }
        if (picked != null) {
            map.addMarker(new MarkerOptions().position(picked));
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(picked, 16));
        } else {
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(41.9981, 21.4254), 12)); // Скопје
        }
        map.setOnMapClickListener(ll -> {
            picked = ll;
            map.clear();
            map.addMarker(new MarkerOptions().position(ll));
        });
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
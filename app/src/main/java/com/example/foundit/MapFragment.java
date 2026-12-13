package com.example.foundit;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapFragment extends Fragment implements OnMapReadyCallback, MainActivity.Refreshable {

    private GoogleMap map;
    private DatabaseHelper db;
    private boolean cameraMoved = false;

    public MapFragment() { super(R.layout.fragment_map); }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        db = new DatabaseHelper(requireContext());
        SupportMapFragment sm = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        if (sm != null) sm.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap gm) {
        map = gm;
        map.getUiSettings().setZoomControlsEnabled(true);
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            map.setMyLocationEnabled(true);
        }
        map.setOnInfoWindowClickListener(m -> {
            Item i = (Item) m.getTag();
            if (i == null) return;
            Intent in = new Intent(getContext(), DetailsActivity.class);
            in.putExtra("item", i);
            startActivity(in);
        });
        refresh();
    }

    @Override
    public void onResume() { super.onResume(); refresh(); }

    @Override
    public void refresh() {
        MainActivity m = (MainActivity) getActivity();
        if (map == null || m == null) return;
        map.clear();
        for (Item i : db.getItems(null, m.query, m.category, m.date, 0)) {
            if (i.latitude == 0 && i.longitude == 0) continue;
            LatLng ll = new LatLng(i.latitude, i.longitude);
            float hue = i.returned ? BitmapDescriptorFactory.HUE_AZURE
                    : "LOST".equals(i.type) ? BitmapDescriptorFactory.HUE_RED
                    : BitmapDescriptorFactory.HUE_GREEN;
            Marker mk = map.addMarker(new MarkerOptions().position(ll).title(i.name)
                    .snippet(("LOST".equals(i.type) ? "Изгубено" : "Пронајдено") + " • " + i.location)
                    .icon(BitmapDescriptorFactory.defaultMarker(hue)));
            if (mk != null) mk.setTag(i);
            if (!cameraMoved) {
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(ll, 13));
                cameraMoved = true;
            }
        }
    }
}

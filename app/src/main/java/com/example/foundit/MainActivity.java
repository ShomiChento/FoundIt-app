package com.example.foundit;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    public interface Refreshable { void refresh(); }

    public String query = null, category = null, date = null;
    private BottomNavigationView nav;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        setSupportActionBar(findViewById(R.id.toolbar));
        nav = findViewById(R.id.nav);
        nav.setOnItemSelectedListener(item -> { show(item.getItemId()); return true; });
        findViewById(R.id.fab).setOnClickListener(v -> {
            Intent i = new Intent(this, AddItemActivity.class);
            if (nav.getSelectedItemId() == R.id.nav_found) i.putExtra("type", "FOUND");
            startActivity(i);
        });
        if (b == null) nav.setSelectedItemId(R.id.nav_home);
    }

    private void show(int id) {
        Fragment f;
        if (id == R.id.nav_lost) f = new LostItemsFragment();
        else if (id == R.id.nav_found) f = new FoundItemsFragment();
        else if (id == R.id.nav_map) f = new MapFragment();
        else f = new HomeFragment();
        getSupportFragmentManager().beginTransaction().replace(R.id.container, f).commit();
    }

    private void refreshCurrent() {
        Fragment f = getSupportFragmentManager().findFragmentById(R.id.container);
        if (f instanceof Refreshable) ((Refreshable) f).refresh();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView sv = (SearchView) searchItem.getActionView();
        sv.setQueryHint("Пребарај по име, опис, локација");
        sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String s) { return true; }
            @Override public boolean onQueryTextChange(String s) {
                query = s.isEmpty() ? null : s;
                refreshCurrent();
                return true;
            }
        });
        searchItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override public boolean onMenuItemActionExpand(MenuItem m) { return true; }
            @Override public boolean onMenuItemActionCollapse(MenuItem m) {
                query = null;
                refreshCurrent();
                return true;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_switch) {
            nav.setSelectedItemId(nav.getSelectedItemId() == R.id.nav_lost ? R.id.nav_found : R.id.nav_lost);
            return true;
        } else if (id == R.id.action_filter) {
            showFilterDialog();
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showFilterDialog() {
        List<String> opts = new ArrayList<>();
        opts.add("Сите категории");
        opts.addAll(Arrays.asList(getResources().getStringArray(R.array.categories)));

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 24, 48, 0);
        Spinner sp = new Spinner(this);
        sp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opts));
        sp.setSelection(category == null ? 0 : opts.indexOf(category));
        Button bd = new Button(this);
        final String[] d = {date};
        bd.setText(date == null ? "Избери датум" : date);
        bd.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (p, y, m, day) -> {
                d[0] = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, day);
                bd.setText(d[0]);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });
        box.addView(sp);
        box.addView(bd);

        new AlertDialog.Builder(this).setTitle("Филтрирање").setView(box)
                .setPositiveButton("Примени", (dl, w) -> {
                    int pos = sp.getSelectedItemPosition();
                    category = pos == 0 ? null : opts.get(pos);
                    date = d[0];
                    refreshCurrent();
                })
                .setNeutralButton("Исчисти", (dl, w) -> { category = null; date = null; refreshCurrent(); })
                .setNegativeButton("Откажи", null)
                .show();
    }
}

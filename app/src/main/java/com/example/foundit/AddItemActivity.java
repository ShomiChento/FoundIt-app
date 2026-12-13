package com.example.foundit;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Додавање на нова објава или уредување на постоечка (extra "item"). */
public class AddItemActivity extends AppCompatActivity {

    private EditText etName, etDesc, etLocation, etContact;
    private Spinner spCat;
    private RadioGroup rgType;
    private Button btnDate;
    private TextView tvCoords;
    private ImageView img;
    private double lat, lng;
    private String photoPath, date;
    private Item editing;
    private DatabaseHelper db;
    private FusedLocationProviderClient fused;

    private final ActivityResultLauncher<String> permLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), ok -> {
                if (ok) fetchLocation(); else toast("Потребна е дозвола за локација");
            });
    private final ActivityResultLauncher<Intent> mapPicker =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), r -> {
                if (r.getResultCode() == RESULT_OK && r.getData() != null) {
                    lat = r.getData().getDoubleExtra("lat", 0);
                    lng = r.getData().getDoubleExtra("lng", 0);
                    showCoords();
                    fillAddress();
                }
            });
    private final ActivityResultLauncher<String> picker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) savePhoto(uri);
            });

    @Override
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_add_item);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        db = new DatabaseHelper(this);
        fused = LocationServices.getFusedLocationProviderClient(this);

        etName = findViewById(R.id.etName);
        etDesc = findViewById(R.id.etDesc);
        etLocation = findViewById(R.id.etLocation);
        etContact = findViewById(R.id.etContact);
        spCat = findViewById(R.id.spCat);
        rgType = findViewById(R.id.rgType);
        btnDate = findViewById(R.id.btnDate);
        tvCoords = findViewById(R.id.tvCoords);
        img = findViewById(R.id.img);
        spCat.setAdapter(ArrayAdapter.createFromResource(this, R.array.categories,
                android.R.layout.simple_spinner_dropdown_item));

        Calendar c = Calendar.getInstance();
        setDate(String.format(Locale.US, "%04d-%02d-%02d", c.get(Calendar.YEAR),
                c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)));

        String[] u = db.getUser(Session.userId(this));
        if (u != null) etContact.setText(u[1]);

        editing = (Item) getIntent().getSerializableExtra("item");
        if (editing != null) fill(editing);
        if ("FOUND".equals(getIntent().getStringExtra("type"))) rgType.check(R.id.rbFound);

        btnDate.setOnClickListener(v -> {
            Calendar n = Calendar.getInstance();
            new DatePickerDialog(this, (p, y, m, d) ->
                    setDate(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)),
                    n.get(Calendar.YEAR), n.get(Calendar.MONTH), n.get(Calendar.DAY_OF_MONTH)).show();
        });
        findViewById(R.id.btnLocation).setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) fetchLocation();
            else permLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        });
        findViewById(R.id.btnPickMap).setOnClickListener(v -> {
            Intent i = new Intent(this, PickLocationActivity.class);
            i.putExtra("lat", lat);
            i.putExtra("lng", lng);
            mapPicker.launch(i);
        });
        findViewById(R.id.btnPhoto).setOnClickListener(v -> picker.launch("image/*"));
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void fill(Item i) {
        setTitle("Уреди објава");
        etName.setText(i.name);
        etDesc.setText(i.description);
        etLocation.setText(i.location);
        etContact.setText(i.contact);
        lat = i.latitude;
        lng = i.longitude;
        photoPath = i.photo;
        setDate(i.date);
        rgType.check("LOST".equals(i.type) ? R.id.rbLost : R.id.rbFound);
        String[] cats = getResources().getStringArray(R.array.categories);
        for (int k = 0; k < cats.length; k++) if (cats[k].equals(i.category)) spCat.setSelection(k);
        if (lat != 0 || lng != 0) showCoords();
        if (photoPath != null && new File(photoPath).exists()) img.setImageURI(Uri.fromFile(new File(photoPath)));
    }

    private void setDate(String d) { date = d; btnDate.setText("Датум: " + d); }

    private void showCoords() {
        tvCoords.setText(String.format(Locale.US, "Координати: %.5f, %.5f", lat, lng));
    }

    /** Ако полето за локација е празно, го полни со адреса (или координати). */
    private void fillAddress() {
        if (!etLocation.getText().toString().trim().isEmpty()) return;
        String addr = null;
        try {
            List<Address> a = new Geocoder(this, Locale.getDefault()).getFromLocation(lat, lng, 1);
            if (a != null && !a.isEmpty()) addr = a.get(0).getAddressLine(0);
        } catch (Exception ignored) { }
        etLocation.setText(addr != null ? addr : String.format(Locale.US, "%.5f, %.5f", lat, lng));
    }

    @SuppressLint("MissingPermission")
    private void fetchLocation() {
        fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).addOnSuccessListener(loc -> {
            if (loc == null) { toast("Локацијата не е достапна, вклучи GPS"); return; }
            lat = loc.getLatitude();
            lng = loc.getLongitude();
            showCoords();
            fillAddress();
        });
    }

    private void savePhoto(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = 4; // намали големина
            Bitmap bmp = BitmapFactory.decodeStream(in, null, o);
            File f = new File(getFilesDir(), "img_" + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream out = new FileOutputStream(f)) {
                bmp.compress(Bitmap.CompressFormat.JPEG, 85, out);
            }
            photoPath = f.getAbsolutePath();
            img.setImageURI(Uri.fromFile(f));
        } catch (Exception e) {
            toast("Грешка при вчитување на сликата");
        }
    }

    private void save() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) { etName.setError("Внеси име на предмет"); return; }
        Item i = editing != null ? editing : new Item();
        i.name = name;
        i.description = etDesc.getText().toString().trim();
        i.category = (String) spCat.getSelectedItem();
        i.date = date;
        i.location = etLocation.getText().toString().trim();
        i.latitude = lat;
        i.longitude = lng;
        i.type = rgType.getCheckedRadioButtonId() == R.id.rbLost ? "LOST" : "FOUND";
        i.photo = photoPath;
        i.contact = etContact.getText().toString().trim();
        if (editing == null) i.userId = Session.userId(this);
        if (editing != null) db.updateItem(i); else db.insertItem(i);
        toast("Објавата е зачувана");
        finish();
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
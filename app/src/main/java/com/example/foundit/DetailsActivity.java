package com.example.foundit;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;

public class DetailsActivity extends AppCompatActivity {

    private Item item;
    private DatabaseHelper db;

    @Override
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_details);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        item = (Item) getIntent().getSerializableExtra("item");
        db = new DatabaseHelper(this);

        ImageView img = findViewById(R.id.img);
        if (item.photo != null && new File(item.photo).exists()) img.setImageURI(Uri.fromFile(new File(item.photo)));
        else img.setImageResource(android.R.drawable.ic_menu_gallery);

        ((TextView) findViewById(R.id.tvName)).setText(item.name);
        ((TextView) findViewById(R.id.tvStatus)).setText(item.returned ? "✔ Предметот е вратен"
                : "LOST".equals(item.type) ? "Изгубен предмет" : "Пронајден предмет");
        ((TextView) findViewById(R.id.tvDesc)).setText(item.description);
        ((TextView) findViewById(R.id.tvInfo)).setText("Категорија: " + item.category
                + "\nДатум: " + item.date + "\nЛокација: " + item.location
                + "\nКонтакт: " + item.contact);

        boolean owner = item.userId == Session.userId(this);
        findViewById(R.id.btnReturned).setVisibility(owner && !item.returned ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnEdit).setVisibility(owner ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnDelete).setVisibility(owner ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnMap).setVisibility(item.latitude != 0 || item.longitude != 0 ? View.VISIBLE : View.GONE);

        findViewById(R.id.btnContact).setOnClickListener(v -> contact());
        findViewById(R.id.btnMap).setOnClickListener(v -> {
            Uri geo = Uri.parse("geo:" + item.latitude + "," + item.longitude + "?q=" + item.latitude
                    + "," + item.longitude + "(" + Uri.encode(item.name) + ")");
            try { startActivity(new Intent(Intent.ACTION_VIEW, geo)); }
            catch (ActivityNotFoundException e) { toast("Нема апликација за мапи"); }
        });
        findViewById(R.id.btnReturned).setOnClickListener(v -> {
            db.setReturned(item.id, true);
            toast("Означено како вратено");
            finish();
        });
        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            Intent i = new Intent(this, AddItemActivity.class);
            i.putExtra("item", item);
            startActivity(i);
            finish();
        });
        findViewById(R.id.btnDelete).setOnClickListener(v ->
                new AlertDialog.Builder(this).setTitle("Бришење").setMessage("Да се избрише објавата?")
                        .setPositiveButton("Да", (d, w) -> { db.deleteItem(item.id); finish(); })
                        .setNegativeButton("Не", null).show());
    }

    private void contact() {
        String c = item.contact == null ? "" : item.contact.trim();
        if (c.isEmpty()) { toast("Нема контакт податок"); return; }
        Intent i = c.contains("@")
                ? new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + c))
                : new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + c));
        if (c.contains("@")) i.putExtra(Intent.EXTRA_SUBJECT, "Found It: " + item.name);
        try { startActivity(i); } catch (ActivityNotFoundException e) { toast("Нема соодветна апликација"); }
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}

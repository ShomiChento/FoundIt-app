package com.example.foundit;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_register);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        DatabaseHelper db = new DatabaseHelper(this);
        EditText name = findViewById(R.id.etName), email = findViewById(R.id.etEmail),
                pass = findViewById(R.id.etPassword), confirm = findViewById(R.id.etConfirm);
        findViewById(R.id.btnRegister).setOnClickListener(v -> {
            String n = name.getText().toString().trim(), e = email.getText().toString().trim(),
                    p = pass.getText().toString();
            if (n.isEmpty()) { name.setError("Внеси име"); return; }
            if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) { email.setError("Невалидна е-пошта"); return; }
            if (p.length() < 4) { pass.setError("Премногу кратка лозинка"); return; }
            if (!p.equals(confirm.getText().toString())) { confirm.setError("Лозинките не се совпаѓаат"); return; }
            if (!db.register(n, e, p)) {
                Toast.makeText(this, "Е-поштата е веќе регистрирана", Toast.LENGTH_SHORT).show();
                return;
            }
            Session.login(this, db.login(e, p));
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}

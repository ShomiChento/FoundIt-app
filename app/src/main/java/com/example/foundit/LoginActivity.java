package com.example.foundit;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Session.userId(this) > 0) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_login);
        DatabaseHelper db = new DatabaseHelper(this);
        EditText email = findViewById(R.id.etEmail), pass = findViewById(R.id.etPassword);
        findViewById(R.id.btnLogin).setOnClickListener(v -> {
            int id = db.login(email.getText().toString().trim(), pass.getText().toString());
            if (id > 0) {
                Session.login(this, id);
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Погрешна е-пошта или лозинка", Toast.LENGTH_SHORT).show();
            }
        });
        findViewById(R.id.tvRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }
}

package com.example.assignment2notesmediamanager;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SettingsActivity extends AppCompatActivity {
    EditText etUsername;
    Switch swTheme;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etUsername = findViewById(R.id.etUsername);
        swTheme = findViewById(R.id.swTheme);
        btnSave = findViewById(R.id.btnSaveSettings);


// load
        android.content.SharedPreferences sp = getSharedPreferences("prefs", MODE_PRIVATE);
        etUsername.setText(sp.getString("username", ""));
        swTheme.setChecked(sp.getBoolean("dark", false));


        swTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            AppCompatDelegate.setDefaultNightMode(isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });


        btnSave.setOnClickListener(v -> {
            sp.edit().putString("username", etUsername.getText().toString()).putBoolean("dark", swTheme.isChecked()).apply();
            finish();
        });
    }
}
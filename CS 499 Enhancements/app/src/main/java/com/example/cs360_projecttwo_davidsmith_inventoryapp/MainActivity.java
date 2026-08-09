package com.example.cs360_projecttwo_davidsmith_inventoryapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText editUsername;
    private EditText editPassword;
    private Button btnLogin;
    private TextView textErrorMessage; // The new persistent error view
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Database Helper
        dbHelper = new DatabaseHelper(this);

        // Map UI components to Java variables
        editUsername = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        btnLogin = findViewById(R.id.btnLogin);
        textErrorMessage = findViewById(R.id.textErrorMessage);

        // Set up the button click listener
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Reset error message visibility on each new attempt
                textErrorMessage.setVisibility(View.GONE);

                String user = editUsername.getText().toString().trim();
                String pass = editPassword.getText().toString().trim();

                // Defensive Programming: Validate input fields
                if (user.isEmpty() || pass.isEmpty()) {
                    // Update UI with persistent error text instead of Toast
                    textErrorMessage.setText(getString(R.string.error_empty_fields));
                    textErrorMessage.setVisibility(View.VISIBLE);
                } else {
                    // Proceed with database authentication check
                    boolean isValid = dbHelper.checkUser(user, pass);

                    if (isValid) {
                        // Launch Inventory Screen
                        Intent intent = new Intent(MainActivity.this, InventoryActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        // Display invalid credentials error persistently
                        textErrorMessage.setText(getString(R.string.error_invalid_credentials));
                        textErrorMessage.setVisibility(View.VISIBLE);
                    }
                }
            }
        });
    }
}
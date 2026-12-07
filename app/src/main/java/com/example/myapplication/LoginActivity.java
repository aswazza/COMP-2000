package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etName, etSurname, etUserId;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etName = findViewById(R.id.et_name);
        etSurname = findViewById(R.id.et_surname);
        etUserId = findViewById(R.id.et_user_id);
        btnLogin = findViewById(R.id.btn_login);

        btnLogin.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String surname = etSurname.getText().toString().trim();
            String userId = etUserId.getText().toString().trim();

            if (name.isEmpty() || surname.isEmpty() || userId.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please fill in all login fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Navigate to Home/Booking page
            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
            intent.putExtra("USER_NAME", name + " " + surname);
            startActivity(intent);
        });
    }
}

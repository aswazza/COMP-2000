package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.db.AppUserEntity;
import com.example.myapplication.repository.MainRepository;

public class LoginActivity extends AppCompatActivity {

    private EditText etName, etSurname, etUserId;
    private RadioGroup rgRole;
    private Button btnLogin;
    private MainRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        repository = new MainRepository(this);

        etName = findViewById(R.id.et_name);
        etSurname = findViewById(R.id.et_surname);
        etUserId = findViewById(R.id.et_user_id);
        rgRole = findViewById(R.id.rg_role);
        btnLogin = findViewById(R.id.btn_login);

        btnLogin.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String surname = etSurname.getText().toString().trim();
            String userId = etUserId.getText().toString().trim();

            if (name.isEmpty() || surname.isEmpty() || userId.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please fill in all login fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int selectedRoleId = rgRole.getCheckedRadioButtonId();
            RadioButton selectedRoleButton = findViewById(selectedRoleId);
            String role = selectedRoleButton != null ? selectedRoleButton.getText().toString() : "Employee";

            // Authenticate API & store in local database via repository
            repository.loginUser(name, surname, userId, role, new MainRepository.Callback<AppUserEntity>() {
                @Override
                public void onSuccess(AppUserEntity user) {
                    Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                    intent.putExtra("USER_NAME", user.getName() + " " + user.getSurname());
                    intent.putExtra("USER_ID", user.getUserId());
                    intent.putExtra("USER_ROLE", user.getRole());
                    startActivity(intent);
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(LoginActivity.this, "Login error: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}

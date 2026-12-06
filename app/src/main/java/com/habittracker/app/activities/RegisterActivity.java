package com.habittracker.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.habittracker.app.R;
import com.habittracker.app.managers.SessionManager;
import com.habittracker.app.repositories.UserRepository;
import com.habittracker.app.utilities.EdgeToEdgeHelper;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilUsername, tilPassword, tilConfirm;
    private TextInputEditText etName, etEmail, etUsername, etPassword, etConfirm;
    private UserRepository userRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        EdgeToEdgeHelper.applyScrollable(this, findViewById(R.id.scrollRegister));

        userRepository = new UserRepository(this);
        sessionManager = new SessionManager(this);

        tilName = findViewById(R.id.tilRegName);
        tilEmail = findViewById(R.id.tilRegEmail);
        tilUsername = findViewById(R.id.tilRegUsername);
        tilPassword = findViewById(R.id.tilRegPassword);
        tilConfirm = findViewById(R.id.tilRegConfirmPassword);

        etName = findViewById(R.id.etRegName);
        etEmail = findViewById(R.id.etRegEmail);
        etUsername = findViewById(R.id.etRegUsername);
        etPassword = findViewById(R.id.etRegPassword);
        etConfirm = findViewById(R.id.etRegConfirmPassword);

        ImageButton btnBack = findViewById(R.id.btnBackRegister);
        AppCompatButton btnRegister = findViewById(R.id.btnRegister);
        TextView tvGoLogin = findViewById(R.id.tvGoToLogin);

        btnBack.setOnClickListener(v -> finish());
        tvGoLogin.setOnClickListener(v -> finish());
        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        tilName.setError(null);
        tilEmail.setError(null);
        tilUsername.setError(null);
        tilPassword.setError(null);
        tilConfirm.setError(null);

        String name = textOf(etName);
        String email = textOf(etEmail);
        String username = textOf(etUsername);
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String confirm = etConfirm.getText() != null ? etConfirm.getText().toString() : "";

        if (TextUtils.isEmpty(name)) {
            tilName.setError("Full name is required");
            return;
        }
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email address");
            return;
        }
        if (TextUtils.isEmpty(username) || username.length() < 3) {
            tilUsername.setError("Username must be at least 3 characters");
            return;
        }
        if (password.length() < 6) {
            tilPassword.setError("Password must be at least 6 characters");
            return;
        }
        if (!password.equals(confirm)) {
            tilConfirm.setError("Passwords do not match");
            return;
        }

        if (userRepository.isEmailOrUsernameTaken(email, username)) {
            tilUsername.setError("Email or username already registered");
            return;
        }

        long userId = userRepository.registerUser(name, email, username, password);
        if (userId > 0) {
            sessionManager.createLoginSession(userId, name, email);
            Toast.makeText(this, "Account created! Welcome, " + name, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Registration failed. Try another email/username.", Toast.LENGTH_SHORT).show();
        }
    }

    private String textOf(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}

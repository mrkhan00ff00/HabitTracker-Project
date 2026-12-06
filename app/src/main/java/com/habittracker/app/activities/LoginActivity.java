package com.habittracker.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.habittracker.app.R;
import com.habittracker.app.managers.SessionManager;
import com.habittracker.app.models.User;
import com.habittracker.app.repositories.UserRepository;
import com.habittracker.app.utilities.EdgeToEdgeHelper;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilUsername, tilPassword;
    private TextInputEditText etUsername, etPassword;
    private UserRepository userRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        EdgeToEdgeHelper.applyScrollable(this, findViewById(R.id.scrollLogin));

        userRepository = new UserRepository(this);
        sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {
            openHome();
            return;
        }

        tilUsername = findViewById(R.id.tilLoginUsername);
        tilPassword = findViewById(R.id.tilLoginPassword);
        etUsername = findViewById(R.id.etLoginUsername);
        etPassword = findViewById(R.id.etLoginPassword);
        AppCompatButton btnLogin = findViewById(R.id.btnLogin);
        TextView tvGoRegister = findViewById(R.id.tvGoToRegister);
        TextView tvForgot = findViewById(R.id.tvForgotPasswordLink);

        btnLogin.setOnClickListener(v -> attemptLogin());

        tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        tvForgot.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class)));

        TextView tvDemo = findViewById(R.id.tvDemoAccount);
        tvDemo.setOnClickListener(v -> {
            etUsername.setText("demo");
            etPassword.setText("demo123");
            Toast.makeText(this, "Demo credentials filled — tap Sign In", Toast.LENGTH_SHORT).show();
        });
    }

    private void attemptLogin() {
        tilUsername.setError(null);
        tilPassword.setError(null);

        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        if (TextUtils.isEmpty(username)) {
            tilUsername.setError("Enter username or email");
            etUsername.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Enter your password");
            etPassword.requestFocus();
            return;
        }

        User user = userRepository.authenticate(username, password);
        if (user == null) {
            tilPassword.setError("Invalid credentials");
            Toast.makeText(this, "Invalid username/email or password", Toast.LENGTH_SHORT).show();
            return;
        }

        sessionManager.createLoginSession(user.getUserId(), user.getName(), user.getEmail());
        Toast.makeText(this, "Welcome back, " + user.getName() + "!", Toast.LENGTH_SHORT).show();
        openHome();
    }

    private void openHome() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}

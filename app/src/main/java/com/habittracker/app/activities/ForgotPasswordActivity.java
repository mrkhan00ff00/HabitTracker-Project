package com.habittracker.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.habittracker.app.R;
import com.habittracker.app.models.User;
import com.habittracker.app.repositories.UserRepository;
import com.habittracker.app.utilities.EdgeToEdgeHelper;
import com.habittracker.app.utilities.HabitConstants;

import java.util.Locale;
import java.util.Random;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilUsername;
    private TextInputEditText etEmail, etUsername;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        EdgeToEdgeHelper.applyScrollable(this, findViewById(R.id.layoutForgotRoot));

        userRepository = new UserRepository(this);
        tilEmail = findViewById(R.id.tilForgotEmail);
        tilUsername = findViewById(R.id.tilForgotUsername);
        etEmail = findViewById(R.id.etForgotEmail);
        etUsername = findViewById(R.id.etForgotUsername);

        ImageButton btnBack = findViewById(R.id.btnBackForgot);
        AppCompatButton btnVerify = findViewById(R.id.btnVerifyAccount);

        btnBack.setOnClickListener(v -> finish());
        btnVerify.setOnClickListener(v -> verifyAccount());
    }

    private void verifyAccount() {
        tilEmail.setError(null);
        tilUsername.setError(null);

        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter your registered email");
            return;
        }
        if (TextUtils.isEmpty(username)) {
            tilUsername.setError("Enter your username");
            return;
        }

        User user = userRepository.findByEmailAndUsername(email, username);
        if (user == null) {
            tilUsername.setError("No account matches this email & username");
            Toast.makeText(this, "Account not found in local database", Toast.LENGTH_SHORT).show();
            return;
        }

        String code = String.format(Locale.US, "%06d", 100000 + new Random().nextInt(900000));
        Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
        intent.putExtra(HabitConstants.EXTRA_USER_ID, user.getUserId());
        intent.putExtra(HabitConstants.EXTRA_RESET_CODE, code);
        startActivity(intent);
        finish();
    }
}

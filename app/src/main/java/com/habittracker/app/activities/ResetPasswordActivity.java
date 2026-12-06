package com.habittracker.app.activities;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.habittracker.app.R;
import com.habittracker.app.repositories.UserRepository;
import com.habittracker.app.utilities.EdgeToEdgeHelper;
import com.habittracker.app.utilities.HabitConstants;

public class ResetPasswordActivity extends AppCompatActivity {

    private long userId;
    private String expectedCode;
    private TextInputLayout tilCode, tilNewPass, tilConfirmPass;
    private TextInputEditText etCode, etNewPass, etConfirmPass;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);
        EdgeToEdgeHelper.applyScrollable(this, findViewById(R.id.layoutResetRoot));

        userRepository = new UserRepository(this);
        userId = getIntent().getLongExtra(HabitConstants.EXTRA_USER_ID, -1L);
        expectedCode = getIntent().getStringExtra(HabitConstants.EXTRA_RESET_CODE);

        TextView tvBanner = findViewById(R.id.tvResetCodeBanner);
        tvBanner.setText("Local Verification Code: " + expectedCode);

        tilCode = findViewById(R.id.tilResetCode);
        tilNewPass = findViewById(R.id.tilNewPassword);
        tilConfirmPass = findViewById(R.id.tilConfirmNewPassword);
        etCode = findViewById(R.id.etResetCode);
        etNewPass = findViewById(R.id.etNewPassword);
        etConfirmPass = findViewById(R.id.etConfirmNewPassword);

        ImageButton btnBack = findViewById(R.id.btnBackReset);
        AppCompatButton btnConfirm = findViewById(R.id.btnConfirmResetPassword);

        btnBack.setOnClickListener(v -> finish());
        btnConfirm.setOnClickListener(v -> resetPassword());
    }

    private void resetPassword() {
        tilCode.setError(null);
        tilNewPass.setError(null);
        tilConfirmPass.setError(null);

        String code = etCode.getText() != null ? etCode.getText().toString().trim() : "";
        String newPass = etNewPass.getText() != null ? etNewPass.getText().toString() : "";
        String confirm = etConfirmPass.getText() != null ? etConfirmPass.getText().toString() : "";

        if (expectedCode == null || !expectedCode.equals(code)) {
            tilCode.setError("Verification code does not match");
            return;
        }
        if (newPass.length() < 6) {
            tilNewPass.setError("Password must be at least 6 characters");
            return;
        }
        if (!newPass.equals(confirm)) {
            tilConfirmPass.setError("Passwords do not match");
            return;
        }

        if (userId > 0 && userRepository.updatePassword(userId, newPass)) {
            Toast.makeText(this, "Password updated! You can now sign in.", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "Unable to update password", Toast.LENGTH_SHORT).show();
        }
    }
}

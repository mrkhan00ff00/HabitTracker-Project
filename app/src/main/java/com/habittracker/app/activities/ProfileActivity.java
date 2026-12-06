package com.habittracker.app.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.habittracker.app.R;
import com.habittracker.app.managers.SessionManager;
import com.habittracker.app.models.User;
import com.habittracker.app.repositories.UserRepository;
import com.habittracker.app.utilities.EdgeToEdgeHelper;

public class ProfileActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private UserRepository userRepository;
    private TextView tvFullName, tvUsername, tvEmail;
    private TextInputEditText etName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        EdgeToEdgeHelper.apply(this, findViewById(R.id.headerProfile), findViewById(R.id.layoutProfileContent));

        sessionManager = new SessionManager(this);
        userRepository = new UserRepository(this);

        tvFullName = findViewById(R.id.tvProfileFullName);
        tvUsername = findViewById(R.id.tvProfileUsername);
        tvEmail = findViewById(R.id.tvProfileEmail);
        etName = findViewById(R.id.etProfileName);

        findViewById(R.id.btnBackProfile).setOnClickListener(v -> finish());
        findViewById(R.id.btnUpdateProfile).setOnClickListener(v -> saveProfile());

        loadUser();
    }

    private void loadUser() {
        User user = userRepository.getUserById(sessionManager.getUserId());
        if (user != null) {
            tvFullName.setText(user.getName());
            tvUsername.setText("@" + user.getUsername());
            tvEmail.setText(user.getEmail());
            etName.setText(user.getName());
        } else {
            tvFullName.setText(sessionManager.getUserName());
            tvEmail.setText(sessionManager.getUserEmail());
            etName.setText(sessionManager.getUserName());
        }
    }

    private void saveProfile() {
        String newName = etName.getText() != null ? etName.getText().toString().trim() : "";
        if (TextUtils.isEmpty(newName)) {
            etName.setError("Name cannot be empty");
            return;
        }
        if (userRepository.updateName(sessionManager.getUserId(), newName)) {
            sessionManager.updateUserName(newName);
            tvFullName.setText(newName);
            Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
        }
    }
}

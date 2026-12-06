package com.habittracker.app.activities;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import com.habittracker.app.R;
import com.habittracker.app.managers.SessionManager;
import com.habittracker.app.managers.ThemeManager;
import com.habittracker.app.utilities.EdgeToEdgeHelper;
import com.habittracker.app.utilities.NotificationHelper;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SessionManager session = new SessionManager(this);
        ThemeManager.applyTheme(session.isDarkModeEnabled());
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        EdgeToEdgeHelper.applyWithBottomMargin(this, null, findViewById(R.id.progressSplash));

        NotificationHelper.createNotificationChannel(this);

        ImageView imgTarget = findViewById(R.id.imgSplashTarget);
        View layoutTitle = findViewById(R.id.layoutSplashTitle);
        View tvTagline = findViewById(R.id.tvSplashTagline);
        ProgressBar progressBar = findViewById(R.id.progressSplash);

        Animation pop = AnimationUtils.loadAnimation(this, R.anim.splash_target_pop);
        Animation fadeUp = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_up);
        imgTarget.startAnimation(pop);
        layoutTitle.startAnimation(fadeUp);
        tvTagline.startAnimation(fadeUp);

        ValueAnimator animator = ValueAnimator.ofInt(0, 100);
        animator.setDuration(1900);
        animator.addUpdateListener(anim -> progressBar.setProgress((int) anim.getAnimatedValue()));
        animator.start();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent next = session.isLoggedIn()
                    ? new Intent(SplashActivity.this, MainActivity.class)
                    : new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(next);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 2050);
    }
}

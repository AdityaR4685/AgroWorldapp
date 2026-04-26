package com.project.agroworldapp.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.auth.FirebaseAuth;
import com.project.agroworldapp.R;
import com.project.agroworldapp.db.PreferenceHelper;
import com.project.agroworldapp.utils.Constants;

public class SplashScreen extends AppCompatActivity {
    private static final String TAG = "SplashScreen";
    PreferenceHelper preferenceHelper;
    private boolean navigated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        preferenceHelper = PreferenceHelper.getInstance(this);
        boolean isHindi = preferenceHelper.getData(Constants.HINDI_KEY);
        if (isHindi) {
            Constants.setAppLocale(SplashScreen.this, "hi");
        } else {
            Constants.setAppLocale(SplashScreen.this, "en");
        }
        setContentView(R.layout.activity_main);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.hide();
        }

        ensureAnonymousSignIn();

        new Handler().postDelayed(this::goToDashboard, 2000);
    }

    private void ensureAnonymousSignIn() {
        try {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            if (auth.getCurrentUser() != null) {
                Log.d(TAG, "Firebase user already present: " + auth.getCurrentUser().getUid());
                return;
            }
            auth.signInAnonymously()
                    .addOnSuccessListener(result -> Log.d(TAG, "Anonymous sign-in OK"))
                    .addOnFailureListener(e -> Log.w(TAG, "Anonymous sign-in failed: " + e.getMessage()));
        } catch (Throwable t) {
            Log.w(TAG, "Firebase auth init failed: " + t.getMessage());
        }
    }

    private void goToDashboard() {
        if (navigated) return;
        navigated = true;
        Intent intent = new Intent(SplashScreen.this, DashboardActivity.class);
        startActivity(intent);
        finish();
    }

}

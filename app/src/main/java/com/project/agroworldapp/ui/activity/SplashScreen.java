package com.project.agroworldapp.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.project.agroworldapp.R;
import com.project.agroworldapp.db.PreferenceHelper;
import com.project.agroworldapp.utils.Constants;

public class SplashScreen extends AppCompatActivity {
    PreferenceHelper preferenceHelper;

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

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(SplashScreen.this, DashboardActivity.class);
                startActivity(intent);
                finish();
            }
        }, 2000);
    }

}

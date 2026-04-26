package com.project.agroworldapp.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.bumptech.glide.Glide;
import com.project.agroworldapp.R;
import com.project.agroworldapp.db.PreferenceHelper;
import com.project.agroworldapp.ui.activity.DashboardActivity;

import java.util.Locale;

public class Constants {
    public static final int REQUEST_CODE = 99;
    public static final int GPS_REQUEST_CODE = 999;
    public static final int LOGOUT_REQUEST_CODE = 129;
    public static final String ALARM_ID = "AlarmID";
    public static final String ENGLISH_KEY = "EnglishLanguage";
    public static final String HINDI_KEY = "HindiLanguage";
    public static final String BASE_URL_SHEET_DB = "https://sheetdb.io/api/v1/";
    public static final String BASE_URL_WEATHER = "https://api.openweathermap.org/data/2.5/";
    public static final String ABOUT_US_PAGE = "https://elastic-homegrown-53c.notion.site/AgroWorld-db0062bdf0ff4596a645186227edd9f8";
    public static final String PRIVACY_POLICY = "https://www.freeprivacypolicy.com/live/7de1b1a3-b257-4e98-b2ab-ed989935719b";
    public static final String ENGLISH_NEWS_WEB_URL = "https://krishijagran.com/news";
    public static final String HINDI_NEWS_WEB_URL = "https://hindi.krishijagran.com/news";
    public static final String APP_ICON_LINK = "https://raw.githubusercontent.com/AshishGavadeDev/AgroWorld/main/app/src/main/res/mipmap-xxxhdpi/ic_launcher.png";
    public static final String SUPPORT_CONTACT = "+918087477015";

    public static void printLog(String message) {
        Log.d("AgroWorldUser", message);
    }

    public static void setAppLocale(Context context, String language) {
        Locale locale = new Locale(language);
        Locale.setDefault(locale);
        Configuration config = context.getResources().getConfiguration();
        config.setLocale(locale);
        context.createConfigurationContext(config);
        context.getResources().updateConfiguration(config, context.getResources().getDisplayMetrics());
    }

    public static boolean isValidEmail(CharSequence target) {
        return (!TextUtils.isEmpty(target) && Patterns.EMAIL_ADDRESS.matcher(target).matches());
    }

    public static void showToast(Context context, String msg) {
        if (context == null) return;
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
    }

    public static void bindImage(View view, String url, ImageView imageView) {
        Glide.with(view).load(url).into(imageView);
    }

    public static boolean contactValidation(String contact) {
        return contact.length() == 10;
    }

    public static void logoutAlertMessage(Activity context) {
        if (context == null) return;
        new AlertDialog.Builder(context)
                .setTitle(context.getString(R.string.logout))
                .setIcon(R.drawable.app_icon4)
                .setMessage(context.getString(R.string.logout_alert_message))
                .setCancelable(true)
                .setNegativeButton(android.R.string.cancel, (dialog, which) -> dialog.dismiss())
                .setPositiveButton(android.R.string.yes, (arg0, arg1) -> {
                    LocalCartStorage.clear(context);
                    Intent intent = new Intent(context, DashboardActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                    context.finish();
                }).create().show();
    }

    @SuppressWarnings("HardwareIds")
    public static String getGuestEmail(Context context) {
        if (context == null) return "guest@local";
        String id = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        if (id == null || id.isEmpty()) {
            id = "guest";
        }
        return "guest" + id + "@local";
    }

    public static String safeUserEmail(Context context) {
        return getGuestEmail(context);
    }

    public static String safeUserPhone() {
        return "";
    }

    public static String plainStringEmail(String email) {
        if (email == null) return "guest";
        return email.replaceAll("[.@#$]", "");
    }

    public static void adminEmailContact(Context context) {
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:"));
        emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{"agroworldapp@gmail.com"});
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Enter your subject here..");
        context.startActivity(Intent.createChooser(emailIntent, "Email via..."));
    }

    public static boolean selectedLanguage(Context context) {
        PreferenceHelper helper = PreferenceHelper.getInstance(context);
        return helper.getData(HINDI_KEY);
    }
}

package com.project.agroworldapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.project.agroworldapp.payment.model.PaymentModel;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class LocalPaymentHistoryStorage {
    private static final String PREFS = "agroworld_payment_history";
    private static final String KEY = "transactions";

    public static List<PaymentModel> load(Context ctx) {
        if (ctx == null) return new ArrayList<>();
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY, null);
        if (json == null || json.isEmpty()) return new ArrayList<>();
        try {
            Type t = new TypeToken<List<PaymentModel>>() {}.getType();
            List<PaymentModel> list = new Gson().fromJson(json, t);
            return list != null ? list : new ArrayList<>();
        } catch (Throwable thr) {
            return new ArrayList<>();
        }
    }

    public static void append(Context ctx, PaymentModel payment) {
        if (ctx == null || payment == null) return;
        List<PaymentModel> list = load(ctx);
        list.add(payment);
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY, new Gson().toJson(list)).apply();
    }
}

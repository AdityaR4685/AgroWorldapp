package com.project.agroworldapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.project.agroworldapp.shopping.model.ProductModel;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class LocalCartStorage {
    private static final String PREFS = "agroworld_cart";
    private static final String KEY = "cart_items";

    public static List<ProductModel> load(Context ctx) {
        if (ctx == null) return new ArrayList<>();
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY, null);
        if (json == null || json.isEmpty()) return new ArrayList<>();
        try {
            Type t = new TypeToken<List<ProductModel>>() {}.getType();
            List<ProductModel> list = new Gson().fromJson(json, t);
            return list != null ? list : new ArrayList<>();
        } catch (Throwable thr) {
            return new ArrayList<>();
        }
    }

    public static void save(Context ctx, List<ProductModel> items) {
        if (ctx == null) return;
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY, new Gson().toJson(items)).apply();
    }

    public static void addOrUpdate(Context ctx, ProductModel product) {
        if (ctx == null || product == null) return;
        List<ProductModel> items = load(ctx);
        boolean updated = false;
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getTitle() != null && items.get(i).getTitle().equals(product.getTitle())) {
                items.set(i, product);
                updated = true;
                break;
            }
        }
        if (!updated) items.add(product);
        save(ctx, items);
    }

    public static void clear(Context ctx) {
        if (ctx == null) return;
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY).apply();
    }

    public static boolean contains(Context ctx, String title) {
        if (ctx == null || title == null) return false;
        for (ProductModel p : load(ctx)) {
            if (title.equals(p.getTitle())) return true;
        }
        return false;
    }
}

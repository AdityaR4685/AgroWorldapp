package com.project.agroworldapp.utils;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class LocalAssetLoader {
    private static final String TAG = "LocalAssetLoader";

    public static <T> List<T> loadList(Context context, String assetFileName, Type listType) {
        if (context == null) {
            return new ArrayList<>();
        }
        try (InputStream is = context.getAssets().open(assetFileName);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
            List<T> parsed = new Gson().fromJson(sb.toString(), listType);
            return parsed != null ? parsed : new ArrayList<>();
        } catch (IOException e) {
            Log.w(TAG, "Failed to load asset " + assetFileName + ": " + e.getMessage());
            return new ArrayList<>();
        } catch (Throwable t) {
            Log.w(TAG, "Failed to parse asset " + assetFileName + ": " + t.getMessage());
            return new ArrayList<>();
        }
    }

    public static Type listTypeOf(Class<?> clazz) {
        return TypeToken.getParameterized(List.class, clazz).getType();
    }
}

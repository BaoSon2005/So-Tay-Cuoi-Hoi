package com.example.traditionalwedding.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceHelper {

    private PreferenceHelper() {
    }

    public static void saveRole(Context context, String role) {
        SharedPreferences preferences = context.getSharedPreferences(
                Constants.PREFS_NAME,
                Context.MODE_PRIVATE
        );

        preferences.edit()
                .putString(Constants.PREF_ROLE, role)
                .apply();
    }

    public static String getRole(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(
                Constants.PREFS_NAME,
                Context.MODE_PRIVATE
        );
        return preferences.getString(Constants.PREF_ROLE, "");
    }
}

package com.example.traditionalwedding.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.traditionalwedding.models.BudgetItem;
import com.example.traditionalwedding.models.Guest;
import com.example.traditionalwedding.models.Task;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class LocalDataStore {

    private static final String CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final String KEY_GUESTS = "KEY_GUESTS";
    private static final String KEY_BUDGET_ITEMS = "KEY_BUDGET_ITEMS";
    private static final String KEY_COMPLETED_TASKS = "KEY_COMPLETED_TASKS";
    private static final String KEY_WEDDING_DATE = "KEY_WEDDING_DATE";
    private static final String KEY_OWN_COUPLE_CODE = "KEY_OWN_COUPLE_CODE";
    private static final String KEY_PARTNER_CODE = "KEY_PARTNER_CODE";
    private static final String KEY_PARTNER_NAME = "KEY_PARTNER_NAME";
    private static final String KEY_SHARED_WEDDING_ID = "KEY_SHARED_WEDDING_ID";

    private LocalDataStore() {
    }

    public static List<Guest> loadGuests(Context context) {
        List<Guest> guests = new ArrayList<>();
        JSONArray array = readArray(context, KEY_GUESTS);
        for (int i = 0; i < array.length(); i++) {
            JSONObject object = array.optJSONObject(i);
            if (object == null) {
                continue;
            }
            guests.add(new Guest(
                    object.optString("name"),
                    object.optString("phone"),
                    object.optInt("guestCount", 1),
                    object.optBoolean("confirmed", false)
            ));
        }
        return guests;
    }

    public static void saveGuests(Context context, List<Guest> guests) {
        JSONArray array = new JSONArray();
        for (Guest guest : guests) {
            JSONObject object = new JSONObject();
            try {
                object.put("name", guest.getName());
                object.put("phone", guest.getPhone());
                object.put("guestCount", guest.getGuestCount());
                object.put("confirmed", guest.isConfirmed());
                array.put(object);
            } catch (JSONException ignored) {
                // JSONObject with primitive values should not fail in normal app usage.
            }
        }
        preferences(context).edit().putString(KEY_GUESTS, array.toString()).apply();
    }

    public static List<BudgetItem> loadBudgetItems(Context context) {
        List<BudgetItem> items = new ArrayList<>();
        JSONArray array = readArray(context, KEY_BUDGET_ITEMS);
        for (int i = 0; i < array.length(); i++) {
            JSONObject object = array.optJSONObject(i);
            if (object == null) {
                continue;
            }
            items.add(new BudgetItem(
                    object.optString("category"),
                    object.optString("note"),
                    object.optDouble("plannedAmount", 0),
                    object.optDouble("spentAmount", 0),
                    object.optString("date"),
                    object.optString("paymentMethod"),
                    object.optInt("iconResId"),
                    object.optInt("color")
            ));
        }
        return items;
    }

    public static void saveBudgetItems(Context context, List<BudgetItem> items) {
        JSONArray array = new JSONArray();
        for (BudgetItem item : items) {
            JSONObject object = new JSONObject();
            try {
                object.put("category", item.getCategory());
                object.put("note", item.getNote());
                object.put("plannedAmount", item.getPlannedAmount());
                object.put("spentAmount", item.getSpentAmount());
                object.put("date", item.getDate());
                object.put("paymentMethod", item.getPaymentMethod());
                object.put("iconResId", item.getIconResId());
                object.put("color", item.getColor());
                array.put(object);
            } catch (JSONException ignored) {
                // JSONObject with primitive values should not fail in normal app usage.
            }
        }
        preferences(context).edit().putString(KEY_BUDGET_ITEMS, array.toString()).apply();
    }

    public static Set<String> loadCompletedTaskKeys(Context context) {
        Set<String> stored = preferences(context).getStringSet(KEY_COMPLETED_TASKS, new HashSet<>());
        return stored == null ? new HashSet<>() : new HashSet<>(stored);
    }

    public static void saveCompletedTaskKeys(Context context, List<Task> tasks) {
        Set<String> completedKeys = new HashSet<>();
        for (Task task : tasks) {
            if (task.isCompleted()) {
                completedKeys.add(taskKey(task));
            }
        }
        preferences(context).edit().putStringSet(KEY_COMPLETED_TASKS, completedKeys).apply();
    }

    public static String taskKey(Task task) {
        return task.getGroupName() + "|" + task.getTaskName();
    }

    public static String getWeddingDate(Context context) {
        return preferences(context).getString(KEY_WEDDING_DATE, "");
    }

    public static void saveWeddingDate(Context context, String weddingDateIso) {
        preferences(context).edit().putString(KEY_WEDDING_DATE, weddingDateIso).apply();
    }

    public static String getOwnCoupleCode(Context context) {
        SharedPreferences preferences = preferences(context);
        String storedCode = preferences.getString(KEY_OWN_COUPLE_CODE, "");
        if (storedCode != null && !storedCode.trim().isEmpty()) {
            return storedCode;
        }

        String generatedCode = generateCoupleCode();
        preferences.edit().putString(KEY_OWN_COUPLE_CODE, generatedCode).apply();
        return generatedCode;
    }

    public static boolean isCoupleConnected(Context context) {
        return !getPartnerCode(context).isEmpty();
    }

    public static String getPartnerCode(Context context) {
        return preferences(context).getString(KEY_PARTNER_CODE, "");
    }

    public static String getPartnerName(Context context) {
        return preferences(context).getString(KEY_PARTNER_NAME, "");
    }

    public static String getSharedWeddingId(Context context) {
        return preferences(context).getString(KEY_SHARED_WEDDING_ID, "");
    }

    public static void saveCoupleConnection(
            Context context,
            String partnerCode,
            String partnerName,
            String sharedWeddingId
    ) {
        preferences(context).edit()
                .putString(KEY_PARTNER_CODE, partnerCode == null ? "" : partnerCode)
                .putString(KEY_PARTNER_NAME, partnerName == null || partnerName.trim().isEmpty()
                        ? "Bạn đời"
                        : partnerName.trim())
                .putString(KEY_SHARED_WEDDING_ID, sharedWeddingId == null ? "" : sharedWeddingId)
                .apply();
    }

    public static void clearCoupleConnection(Context context) {
        preferences(context).edit()
                .remove(KEY_PARTNER_CODE)
                .remove(KEY_PARTNER_NAME)
                .remove(KEY_SHARED_WEDDING_ID)
                .apply();
    }

    private static JSONArray readArray(Context context, String key) {
        String raw = preferences(context).getString(key, "[]");
        try {
            return new JSONArray(raw);
        } catch (JSONException exception) {
            return new JSONArray();
        }
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(
                Constants.PREFS_NAME,
                Context.MODE_PRIVATE
        );
    }

    private static String generateCoupleCode() {
        SecureRandom random = new SecureRandom();
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            builder.append(CODE_ALPHABET.charAt(random.nextInt(CODE_ALPHABET.length())));
        }
        return builder.toString();
    }
}

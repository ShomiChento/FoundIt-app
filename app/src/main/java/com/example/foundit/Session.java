package com.example.foundit;

import android.content.Context;
import android.content.SharedPreferences;

public class Session {
    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences("session", Context.MODE_PRIVATE);
    }
    public static int userId(Context c) { return p(c).getInt("uid", -1); }
    public static void login(Context c, int id) { p(c).edit().putInt("uid", id).apply(); }
    public static void logout(Context c) { p(c).edit().clear().apply(); }
}

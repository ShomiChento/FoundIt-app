package com.example.foundit;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context c) { super(c, "foundit.db", null, 1); }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, " +
                "email TEXT UNIQUE, password TEXT)");
        db.execSQL("CREATE TABLE items(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, " +
                "description TEXT, category TEXT, date TEXT, location TEXT, latitude REAL, " +
                "longitude REAL, type TEXT, photo TEXT, returned INTEGER DEFAULT 0, " +
                "user_id INTEGER, contact TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int o, int n) {
        db.execSQL("DROP TABLE IF EXISTS items");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    // ---------- Корисници ----------
    private static String hash(String s) {
        try {
            StringBuilder sb = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(s.getBytes()))
                sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { return s; }
    }

    public boolean register(String name, String email, String pass) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("email", email.toLowerCase());
        v.put("password", hash(pass));
        return getWritableDatabase().insert("users", null, v) != -1;
    }

    public int login(String email, String pass) {
        Cursor c = getReadableDatabase().rawQuery("SELECT id FROM users WHERE email=? AND password=?",
                new String[]{email.toLowerCase(), hash(pass)});
        int id = c.moveToFirst() ? c.getInt(0) : -1;
        c.close();
        return id;
    }

    /** @return {име, е-пошта} или null */
    public String[] getUser(int id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT name, email FROM users WHERE id=?",
                new String[]{String.valueOf(id)});
        String[] r = c.moveToFirst() ? new String[]{c.getString(0), c.getString(1)} : null;
        c.close();
        return r;
    }

    // ---------- CRUD за предмети ----------
    private ContentValues values(Item i) {
        ContentValues v = new ContentValues();
        v.put("name", i.name);
        v.put("description", i.description);
        v.put("category", i.category);
        v.put("date", i.date);
        v.put("location", i.location);
        v.put("latitude", i.latitude);
        v.put("longitude", i.longitude);
        v.put("type", i.type);
        v.put("photo", i.photo);
        v.put("returned", i.returned ? 1 : 0);
        v.put("user_id", i.userId);
        v.put("contact", i.contact);
        return v;
    }

    public long insertItem(Item i) { return getWritableDatabase().insert("items", null, values(i)); }

    public int updateItem(Item i) {
        return getWritableDatabase().update("items", values(i), "id=?", new String[]{String.valueOf(i.id)});
    }

    public void deleteItem(int id) {
        getWritableDatabase().delete("items", "id=?", new String[]{String.valueOf(id)});
    }

    public void setReturned(int id, boolean r) {
        ContentValues v = new ContentValues();
        v.put("returned", r ? 1 : 0);
        getWritableDatabase().update("items", v, "id=?", new String[]{String.valueOf(id)});
    }

    /** Сите параметри освен limit може да бидат null (= без филтер). limit 0 = без лимит. */
    public List<Item> getItems(String type, String query, String category, String date, int limit) {
        StringBuilder w = new StringBuilder("1=1");
        List<String> a = new ArrayList<>();
        if (type != null) { w.append(" AND type=?"); a.add(type); }
        if (query != null && !query.isEmpty()) {
            w.append(" AND (name LIKE ? OR description LIKE ? OR location LIKE ?)");
            String q = "%" + query + "%";
            a.add(q); a.add(q); a.add(q);
        }
        if (category != null) { w.append(" AND category=?"); a.add(category); }
        if (date != null) { w.append(" AND date=?"); a.add(date); }
        return read(w.toString(), a, limit);
    }

    public List<Item> getItemsByUser(int uid) {
        List<String> a = new ArrayList<>();
        a.add(String.valueOf(uid));
        return read("user_id=?", a, 0);
    }

    private List<Item> read(String where, List<String> args, int limit) {
        Cursor c = getReadableDatabase().query("items", null, where, args.toArray(new String[0]),
                null, null, "id DESC", limit > 0 ? String.valueOf(limit) : null);
        List<Item> list = new ArrayList<>();
        while (c.moveToNext()) {
            Item i = new Item();
            i.id = c.getInt(c.getColumnIndexOrThrow("id"));
            i.name = c.getString(c.getColumnIndexOrThrow("name"));
            i.description = c.getString(c.getColumnIndexOrThrow("description"));
            i.category = c.getString(c.getColumnIndexOrThrow("category"));
            i.date = c.getString(c.getColumnIndexOrThrow("date"));
            i.location = c.getString(c.getColumnIndexOrThrow("location"));
            i.latitude = c.getDouble(c.getColumnIndexOrThrow("latitude"));
            i.longitude = c.getDouble(c.getColumnIndexOrThrow("longitude"));
            i.type = c.getString(c.getColumnIndexOrThrow("type"));
            i.photo = c.getString(c.getColumnIndexOrThrow("photo"));
            i.returned = c.getInt(c.getColumnIndexOrThrow("returned")) == 1;
            i.userId = c.getInt(c.getColumnIndexOrThrow("user_id"));
            i.contact = c.getString(c.getColumnIndexOrThrow("contact"));
            list.add(i);
        }
        c.close();
        return list;
    }
}

package com.example.musicplayer.auth;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class UserManager {
    private static final String PREF_NAME = "MusicPlayerUsers";
    private static final String KEY_USERS = "users";
    private SharedPreferences sharedPreferences;
    private Gson gson;

    public UserManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public boolean registerUser(User user) {
        Map<String, User> users = getAllUsers();
        if (users.containsKey(user.getUsername())) return false;
        users.put(user.getUsername(), user);
        saveAllUsers(users);
        return true;
    }

    public boolean authenticateUser(String username, String password) {
        Map<String, User> users = getAllUsers();
        User user = users.get(username);
        return user != null && user.getPassword().equals(password);
    }

    public boolean isUsernameTaken(String username) {
        return getAllUsers().containsKey(username);
    }

    public User getUser(String username) {
        return getAllUsers().get(username);
    }

    private Map<String, User> getAllUsers() {
        String usersJson = sharedPreferences.getString(KEY_USERS, "{}");
        Type type = new TypeToken<HashMap<String, User>>(){}.getType();
        Map<String, User> users = gson.fromJson(usersJson, type);
        return users != null ? users : new HashMap<>();
    }

    private void saveAllUsers(Map<String, User> users) {
        String usersJson = gson.toJson(users);
        sharedPreferences.edit().putString(KEY_USERS, usersJson).apply();
    }
}
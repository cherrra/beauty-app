package com.example.application.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.application.data.model.Master;
import com.google.gson.Gson;
import com.example.application.data.model.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FavoriteManager {
    private SharedPreferences prefs;
    private Gson gson = new Gson();

    public FavoriteManager(Context context) {
        prefs = context.getSharedPreferences("FavoritesData", Context.MODE_PRIVATE);
    }

    // Сохранение/Удаление УСЛУГИ
    public void toggleService(Service service) {
        String id = String.valueOf(service.getIdService());
        if (isFavorite("service", id)) {
            prefs.edit().remove("service_" + id).apply();
        } else {
            prefs.edit().putString("service_" + id, gson.toJson(service)).apply();
        }
    }

    // Сохранение/Удаление МАСТЕРА
    public void toggleMaster(Master master) {
        String id = String.valueOf(master.getIdMaster());
        if (isFavorite("master", id)) {
            prefs.edit().remove("master_" + id).apply();
        } else {
            prefs.edit().putString("master_" + id, gson.toJson(master)).apply();
        }
    }
    // Добавь это в FavoriteManager.java/измените эти методы в FavoriteManager.java

    // Универсальный метод добавления (если нужен именно add)
    public void addFavorite(String type, int id, Object data) {
        prefs.edit().putString(type + "_" + id, gson.toJson(data)).apply();
    }

    // Удобный метод для услуг (скроет внутри себя получение ID и приведение к JSON)
    public void addServiceToFavorites(Service service) {
        if (service != null) {
            addFavorite("service", service.getIdService(), service);
        }
    }
    public void removeFavorite(String type, int id) {
        prefs.edit().remove(type + "_" + id).apply();
    }

    // У тебя в коде используется проверка по String, давай добавим версию для int для удобства
    public boolean isFavorite(String type, int id) {
        return prefs.contains(type + "_" + id);
    }

    public boolean isFavorite(String type, String id) {
        return prefs.contains(type + "_" + id);
    }

    // Получение всех сохраненных объектов
    public List<Object> getAll(String prefix) {
        List<Object> list = new ArrayList<>();
        Map<String, ?> allEntries = prefs.getAll();
        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
            if (entry.getKey().startsWith(prefix)) {
                String json = entry.getValue().toString();
                if (prefix.equals("service")) list.add(gson.fromJson(json, Service.class));
                else list.add(gson.fromJson(json, Master.class));
            }
        }
        return list;
    }

    // Метод для прямого удаления из FavoriteManager
    public void removeFromFavorites(String type, int id) {
        String key = type + "_" + id;
        if (prefs.contains(key)) {
            prefs.edit().remove(key).apply();
        }
    }
}
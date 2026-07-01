package com.example.application.data.repository;

import android.util.Log;

import com.example.application.data.model.Order;
import com.example.application.data.model.User;
import com.example.application.network.ApiClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class OrderRepository {

    private ApiClient apiClient;

    public OrderRepository(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public void fetchUserById(String token, int userId, UserCallback callback) {
        apiClient.getUserById(token, userId, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("Ошибка сети: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        JSONObject jsonObject = new JSONObject(response.body().string());
                        User user = new User(
                                jsonObject.getInt("id"),
                                jsonObject.getString("username"),
                                jsonObject.getString("email"),
                                jsonObject.getString("birth_date"),
                                jsonObject.getString("phone_number"),
                                jsonObject.getString("link_img"),
                                jsonObject.getBoolean("is_admin")
                        );
                        callback.onSuccess(user);
                    } catch (Exception e) {
                        callback.onError("Ошибка обработки данных: " + e.getMessage());
                    }
                } else {
                    callback.onError("Ошибка сервера: " + response.code());
                }
            }
        });
    }

    public void fetchOrders(String token, OrderCallback callback) {
        apiClient.getOrders(token, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("Ошибка сети: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        JSONArray jsonArray = new JSONArray(response.body().string());
                        List<Order> orders = Order.fromJsonArray(jsonArray);
                        callback.onSuccess(orders);
                    } catch (Exception e) {
                        callback.onError("Ошибка обработки данных: " + e.getMessage());
                    }
                } else {
                    callback.onError("Ошибка сервера: " + response.code());
                }
            }
        });
    }

    public void fetchAdminOrders(String token, OrderCallback callback) {
        apiClient.getAdminOrders(token, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("Ошибка сети: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        JSONArray jsonArray = new JSONArray(response.body().string());
                        List<Order> orders = Order.fromJsonArray(jsonArray);
                        callback.onSuccess(orders);
                    } catch (Exception e) {
                        callback.onError("Ошибка обработки данных: " + e.getMessage());
                    }
                } else {
                    callback.onError("Ошибка сервера: " + response.code());
                }
            }
        });
    }

    public void deleteOrder(String token, int orderId, OrderDeleteCallback callback) {
        apiClient.deleteOrder(token, orderId, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("Ошибка удаления: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    callback.onSuccess();
                } else {
                    callback.onError("Ошибка сервера: " + response.code());
                }
            }
        });
    }

    public void updateOrderStatus(String token, int orderId, String newStatus, OrderUpdateCallback callback) {
        apiClient.updateOrderStatus(orderId, newStatus, token, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("Ошибка сети: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    callback.onSuccess();
                } else {
                    callback.onError("Ошибка сервера: " + response.code());
                }
            }
        });
    }

    // Добавьте в класс OrderRepository
    public void createOrder(String token, JSONObject orderData, CreateOrderCallback callback) {
        apiClient.createOrder(token, orderData, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("Ошибка сети: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    callback.onSuccess();
                } else {
                    String errorBody = response.body() != null ? response.body().string() : "";
                    callback.onError("Ошибка сервера (" + response.code() + "): " + errorBody);
                }
            }
        });
    }

    public interface CreateOrderCallback {
        void onSuccess();
        void onError(String error);
    }
    // --- НОВЫЙ МЕТОД ДЛЯ ПОЛУЧЕНИЯ ЗАНЯТЫХ СЛОТОВ ---
    public void getBookedTimeSlots(String token, String date, BookedTimeSlotsCallback callback) {
        apiClient.getBookedTimeSlots(token, date, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("Ошибка сети при получении занятых слотов: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        JSONArray jsonArray = new JSONArray(response.body().string());
                        List<String> bookedSlots = new ArrayList<>();
                        for (int i = 0; i < jsonArray.length(); i++) {
                            bookedSlots.add(jsonArray.getString(i));
                        }
                        callback.onSuccess(bookedSlots);
                    } catch (Exception e) {
                        callback.onError("Ошибка обработки данных о занятых слотах: " + e.getMessage());
                    }
                } else {
                    callback.onError("Ошибка сервера при получении занятых слотов: " + response.code());
                }
            }
        });
    }


    public interface MastersCallback {
        void onSuccess(List<String> masters);
        void onError(String error);
    }



    public void fetchMastersByService(String token, int serviceId, MastersCallback callback) {
        apiClient.getMastersByService(serviceId, token, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("OrderRepository", "Сетевая ошибка: " + e.getMessage());
                callback.onError("Ошибка сети");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                // Читаем тело ОДИН раз в переменную
                String responseData = response.body() != null ? response.body().string() : "";
                Log.d("OrderRepository", "Код: " + response.code() + " Тело: " + responseData);

                if (response.isSuccessful() && !responseData.isEmpty()) {
                    try {
                        JSONArray array = new JSONArray(responseData);
                        List<String> names = new ArrayList<>();

                        if (array.length() == 0) {
                            Log.w("OrderRepository", "Сервер вернул пустой список мастеров");
                        }

                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            // Проверяем все возможные варианты имени поля
                            String name = "";
                            if (obj.has("name_master")) name = obj.getString("name_master");
                            else if (obj.has("name")) name = obj.getString("name");

                            if (!name.isEmpty()) names.add(name);
                        }
                        callback.onSuccess(names);
                    } catch (Exception e) {
                        Log.e("OrderRepository", "Ошибка парсинга JSON: " + e.getMessage());
                        callback.onError("Ошибка обработки данных");
                    }
                } else {
                    Log.e("OrderRepository", "Ошибка сервера: " + response.code());
                    callback.onError("Сервер вернул " + response.code());
                }
            }
        });
    }

    public interface OrderCallback {
        void onSuccess(List<Order> orders);
        void onError(String error);
    }

    public interface OrderDeleteCallback {
        void onSuccess();
        void onError(String error);
    }

    public interface OrderUpdateCallback {
        void onSuccess();
        void onError(String error);
    }

    public interface UserCallback {
        void onSuccess(User user);
        void onError(String error);
    }

    // --- НОВЫЙ КОЛБЭК ДЛЯ ЗАНЯТЫХ СЛОТОВ ---
    public interface BookedTimeSlotsCallback {
        void onSuccess(List<String> bookedSlots);
        void onError(String error);
    }
}

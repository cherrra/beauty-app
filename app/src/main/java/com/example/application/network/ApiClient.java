package com.example.application.network;

import android.content.Context;
import android.util.Log;

import com.example.application.network.request.LoginRequest;
import com.example.application.network.request.RegisterRequest;
import com.example.application.utils.TokenInterceptor;
import com.google.gson.Gson;

import org.json.JSONObject;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.logging.HttpLoggingInterceptor;

public class ApiClient {
private static final String BASE_URL = "https://a24.clv-digital.tech/api/";
    private static ApiClient instance;
    private static Context appContext;
    private final OkHttpClient client;
    private final Gson gson = new Gson();



private ApiClient(Context context) throws GeneralSecurityException, IOException {

    HttpLoggingInterceptor logging = new HttpLoggingInterceptor(message ->
            Log.d("OKHTTP", message)
    );
    logging.setLevel(HttpLoggingInterceptor.Level.BODY);

    this.client = new OkHttpClient.Builder()
            .protocols(Collections.singletonList(Protocol.HTTP_1_1))
            .connectTimeout(1000, TimeUnit.SECONDS)
            .writeTimeout(1000, TimeUnit.SECONDS)
            .readTimeout(1000, TimeUnit.SECONDS)

            // 👇 лог ВСЕГО запроса
            .addInterceptor(chain -> {
                Request request = chain.request();

                long t1 = System.nanoTime();
                Log.d("API_REQUEST", "➡️ " + request.method() + " " + request.url());
                Log.d("API_HEADERS", request.headers().toString());

                try {
                    okhttp3.Response response = chain.proceed(request);

                    long t2 = System.nanoTime();
                    Log.d("API_RESPONSE", "⬅️ " + response.code() + " " + response.message());
                    Log.d("API_TIME", "⏱ " + ((t2 - t1) / 1e6d) + " ms");

                    return response;

                } catch (Exception e) {
                    Log.e("API_ERROR", "❌ ERROR: " + e.getMessage());
                    Log.e("API_ERROR_FULL", Log.getStackTraceString(e));
                    throw e;
                }
            })

            .addInterceptor(logging)
            .addInterceptor(new TokenInterceptor(context))
            .build();
}

    public static synchronized void init(Context context) throws GeneralSecurityException, IOException {
        if (instance == null) {
            appContext = context.getApplicationContext();
            instance = new ApiClient(appContext);
        }
    }


    public static synchronized ApiClient getInstance() {
        if (instance == null) {
            throw new IllegalStateException("ApiClient is not initialized. Call ApiClient.init(context) first.");
        }
        return instance;
    }

    public OkHttpClient getClient() {
        return client;
    }

    public Gson getGson() {
        return gson;
    }

    public static String getBaseUrl() {
        return BASE_URL;
    }


    public void login(String email, String password, Callback callback) {
        LoginRequest loginRequest = new LoginRequest(email, password);
        String json = gson.toJson(loginRequest);

        Log.d("ApiClient", "📤 JSON: " + json);

        RequestBody body = RequestBody.create(json, MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url(BASE_URL + "auth/login")
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }
    public void register(String username, String email, String password, Callback callback) {
        RegisterRequest registerRequest = new RegisterRequest(username, email, password);
        String json = gson.toJson(registerRequest);

        RequestBody body = RequestBody.create(json, MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url(BASE_URL + "auth/register")
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }

    public void getMastersByService(int serviceId, String token, Callback callback) {
        String url = BASE_URL + "masters?id_service=" + serviceId;

        Log.d("ApiClient", "Отправка запроса на: " + url);

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + token)
                .get()
                .build();

        client.newCall(request).enqueue(callback);
    }


    public void getMasterById(int masterId, String token, Callback callback) {
        String url = BASE_URL + "masters/" + masterId;

        Log.d("ApiClient", "Запрос данных мастера по URL: " + url);

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + token)
                .get()
                .build();

        client.newCall(request).enqueue(callback);
    }

    public void getUserDetails(String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "auth/user")
                .addHeader("Authorization", token)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void deleteAccount(String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "auth/delete")
                .delete()
                .addHeader("Authorization", token)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void updateUser(RequestBody body, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "auth/user")
                .addHeader("Authorization", token)
                .put(body)
                .build();

        client.newCall(request).enqueue(callback);
    }

    public void uploadImage(RequestBody body, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "/upload")
                .addHeader("Authorization", "Bearer " + token)
                .post(body)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void getAllMasters(String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "masters/all")
                .addHeader("Authorization", "Bearer " + token)
                .get()
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void deleteMaster(int masterId, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "masters/" + masterId)
                .addHeader("Authorization", "Bearer " + token)
                .delete()
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void updateMaster(int masterId, RequestBody body, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "masters/" + masterId)
                .addHeader("Authorization", "Bearer " + token)
                .put(body)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void assignServiceToMaster(RequestBody body, String token, Callback callback) {
        String url = BASE_URL + "masters/assign-service";
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Authorization", "Bearer " + token)
                .build();
        client.newCall(request).enqueue(callback);
    }
    public void addMaster(RequestBody body, String token, Callback callback) {
        String url = BASE_URL + "masters";
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Authorization", "Bearer " + token)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void createCategory(RequestBody body, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "categories")
                .post(body)
                .addHeader("Authorization", "Bearer " + token)
                .build();

        client.newCall(request).enqueue(callback);
    }

    public void uploadMasterImage(RequestBody body, String token, int masterId, Callback callback) {
        String url = BASE_URL + "masters/" + masterId + "/upload";
        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + token)
                .post(body)
                .build();
        client.newCall(request).enqueue(callback);
    }
    public void createOrder(String token, JSONObject orderData, Callback callback) {
        // В контроллере роут прописан как router.post('/', ordersController.createOrder);
        // С учетом BASE_URL это будет http://10.0.2.2:5000/api/orders
        String url = BASE_URL + "orders";

        RequestBody body = RequestBody.create(
                orderData.toString(),
                MediaType.get("application/json; charset=utf-8")
        );

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + token)
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }
    public void getCars(String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "cars")
                .addHeader("Authorization", token)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void deleteCar(int carId, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "cars/" + carId)
                .delete()
                .addHeader("Authorization", token)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void addCar(RequestBody body, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "cars")
                .addHeader("Authorization", token)
                .post(body)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void updateCar(int carId, RequestBody body, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "cars/" + carId)
                .addHeader("Authorization", token)
                .put(body)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void getCategories(String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "categories")
                .addHeader("Authorization", token)
                .build();
        client.newCall(request).enqueue(callback);
    }
    public void getServices(int categoryId, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "services?id_category=" + categoryId)
                .addHeader("Authorization", token)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void addService(RequestBody body, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "services")
                .post(body)
                .addHeader("Authorization", token)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void updateService(int serviceId, RequestBody body, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "services/" + serviceId)
                .put(body)
                .addHeader("Authorization", token)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void deleteService(int serviceId, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "services/" + serviceId)
                .delete()
                .addHeader("Authorization", token)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void getOrders(String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "orders")
                .addHeader("Authorization", "Bearer " + token)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void getAdminOrders(String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "orders/admin")
                .addHeader("Authorization", "Bearer " + token)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void deleteOrder(String token, int orderId, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "orders/" + orderId)
                .delete()
                .addHeader("Authorization", "Bearer " + token)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void updateOrderStatus(int orderId, String newStatus, String token, Callback callback) {
        RequestBody body = RequestBody.create(
                MediaType.parse("application/json"),
                "{\"status\": \"" + newStatus + "\"}"
        );

        Request request = new Request.Builder()
                .url(BASE_URL + "orders/admin/" + orderId)
                .put(body)
                .addHeader("Authorization", "Bearer " + token)
                .build();

        client.newCall(request).enqueue(callback);
    }

    public void getUserById(String token, int userId, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "users/" + userId)
                .addHeader("Authorization", "Bearer " + token)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void updateCategory(int categoryId, RequestBody body, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "categories/" + categoryId)
                .addHeader("Authorization", token)
                .put(body)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public void deleteCategory(int categoryId, String token, Callback callback) {
        Request request = new Request.Builder()
                .url(BASE_URL + "categories/" + categoryId)
                .delete()
                .addHeader("Authorization", token)
                .build();
        client.newCall(request).enqueue(callback);
    }
    public void getUsers(String token, Callback callback) {
         Request request = new Request.Builder()
                 .url(BASE_URL + "users")
                 .addHeader("Authorization", token)
                 .build();
         client.newCall(request).enqueue(callback);
        }

    public void deleteUser(int userId, String token, Callback callback) {
        Request request = new Request.Builder()
               .url(BASE_URL + "users/" + userId)
               .addHeader("Authorization", token)
               .delete()
               .build();
            client.newCall(request).enqueue(callback);
        }

    public void getBookedTimeSlots(String token, String date, Callback callback) {
        String url = BASE_URL + "orders/booked-slots?date=" + date; // Ваш текущий URL
        Log.d("ApiClient", "Отправка запроса GET на URL для занятых слотов: " + url); // <-- ДОБАВЬТЕ ЭТУ СТРОКУ
        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + token)
                .build();
        client.newCall(request).enqueue(callback);
    }
}


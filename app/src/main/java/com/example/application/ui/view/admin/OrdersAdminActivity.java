package com.example.application.ui.view.admin;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.example.application.R;
import com.example.application.utils.EncryptedSharedPrefs;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class OrdersAdminActivity extends AppCompatActivity {

    private LinearLayout adminOrderContainer;
    private EncryptedSharedPrefs encryptedSharedPrefs;
    private JSONArray allOrdersArray = new JSONArray();
    private boolean showFinishedOrders = false;
    private EditText searchEditText;
    private Button finishedOrdersButton;
    private String selectedStatusTemp;

    // Константы статусов для синхронизации с бэкендом
    private final String STATUS_CREATED = "created";
    private final String STATUS_WAITING = "waiting";
    private final String STATUS_PROGRESS = "in_progress";
    private final String STATUS_FINISHED = "finished";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders_admin);

        adminOrderContainer = findViewById(R.id.adminOrderContainer);
        searchEditText = findViewById(R.id.searchEditText);
        finishedOrdersButton = findViewById(R.id.finishedOrdersButton);
        findViewById(R.id.homeButton).setOnClickListener(v -> startActivity(new Intent(this, HomeAdminActivity.class)));
        findViewById(R.id.usersButton).setOnClickListener(v -> startActivity(new Intent(this, MasterAdminActivity.class)));
        findViewById(R.id.orderButton).setOnClickListener(v -> startActivity(new Intent(this, OrdersAdminActivity.class)));
        findViewById(R.id.usersAdminButton).setOnClickListener(v -> startActivity(new Intent(this, UsersAdminActivity.class)));
        // Вместо одной строки используем try-catch
        try {
            encryptedSharedPrefs = new EncryptedSharedPrefs(this);
        } catch (Exception e) {
            Log.e("OrdersAdmin", "Ошибка инициализации хранилища", e);
            Toast.makeText(this, "Критическая ошибка безопасности", Toast.LENGTH_SHORT).show();
            finish(); // Закрываем активность, так как без хранилища она не сможет работать
        }

        finishedOrdersButton.setOnClickListener(v -> {
            showFinishedOrders = !showFinishedOrders;
            finishedOrdersButton.setText(showFinishedOrders ? "К текущим заказам" : "Завершенные заказы");
            filterOrders(searchEditText.getText().toString());
        });

        setupSearchView();
        loadOrders();
    }

    private void loadOrders() {
        String token = encryptedSharedPrefs.getAccessToken();
        if (token != null) {
            fetchAllOrders(token);
        } else {
            Toast.makeText(this, "Сессия истекла", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchAllOrders(String token) {
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url("https://a24.clv-digital.tech/api/orders/admin") // Используйте ваш актуальный URL
                .addHeader("Authorization", "Bearer " + token)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(OrdersAdminActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String body = response.body() != null ? response.body().string() : "[]";
                if (response.isSuccessful()) {
                    try {
                        allOrdersArray = new JSONArray(body);
                        runOnUiThread(() -> filterOrders(searchEditText.getText().toString()));
                    } catch (Exception e) {
                        Log.e("OrdersAdmin", "JSON Parse Error", e);
                    }
                }
            }
        });
    }

    private void filterOrders(String query) {
        adminOrderContainer.removeAllViews();
        int visibleCount = 0;

        try {
            for (int i = 0; i < allOrdersArray.length(); i++) {
                JSONObject order = allOrdersArray.getJSONObject(i);
                String status = order.optString("status", STATUS_CREATED);
                String userName = order.optString("user_name", "");
                String orderId = String.valueOf(order.optInt("id_order"));

                boolean isFinished = STATUS_FINISHED.equalsIgnoreCase(status);
                boolean statusMatch = (showFinishedOrders == isFinished);
                boolean searchMatch = query.isEmpty() || orderId.contains(query) || userName.toLowerCase().contains(query.toLowerCase());

                if (statusMatch && searchMatch) {
                    addOrderCard(order);
                    visibleCount++;
                }
            }
            addOrdersCountView(visibleCount);
        } catch (Exception e) {
            Log.e("OrdersAdmin", "Filter error", e);
        }
    }

    private void addOrdersCountView(int count) {
        TextView tv = new TextView(this);
        tv.setText("Найдено: " + count + " " + getCorrectPlural(count, "заказ", "заказа", "заказов"));
        tv.setPadding(dpToPx(16), dpToPx(8), dpToPx(16), dpToPx(16));
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tv.setTextColor(Color.parseColor("#A5949A"));
        adminOrderContainer.addView(tv, 0);
    }


private void addOrderCard(JSONObject orderObject) {
    try {
        int orderId = orderObject.getInt("id_order");
        String status = orderObject.optString("status", STATUS_CREATED);
        String userName = orderObject.optString("user_name", "Клиент");
        String price = orderObject.optString("total_price", "0") + " ₽";

        // НОВОЕ: Извлекаем услуги и мастера
        String services = orderObject.optString("services", "Услуги не указаны");
        String masterName = orderObject.optString("master_name", "Не назначен");
        if (masterName.equals("null") || masterName.isEmpty()) {
            masterName = "Не назначен";
        }

        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(dpToPx(16), dpToPx(8), dpToPx(16), dpToPx(8));
        card.setLayoutParams(params);
        card.setRadius(dpToPx(20));
        card.setCardBackgroundColor(Color.parseColor("#FAF9FF"));
        card.setStrokeWidth(0);
        card.setCardElevation(dpToPx(2));

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));

        // ID Заказа
        TextView idTv = new TextView(this);
        idTv.setText("Заказ #" + orderId);
        idTv.setTextSize(18f);
        idTv.setTypeface(Typeface.DEFAULT_BOLD);
        idTv.setTextColor(Color.parseColor("#4A4446"));
        layout.addView(idTv);

        // Статус
        TextView statusTv = new TextView(this);
        statusTv.setText(translateStatus(status).toUpperCase());
        statusTv.setTextColor(getStatusColor(status));
        statusTv.setTextSize(12f);
        statusTv.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        statusTv.setPadding(0, 0, 0, dpToPx(8));
        layout.addView(statusTv);

        // Детали (Клиент, Цена)
        layout.addView(createDetailRow(R.drawable.ic_user_gray, "Клиент: " + userName));
        layout.addView(createDetailRow(R.drawable.ic_category_default, "Сумма: " + price));

        // НОВОЕ: Отображение Услуг
        layout.addView(createDetailRow(R.drawable.ic_category_default, "Услуги: " + services));

        // НОВОЕ: Отображение Мастера
        View masterRow = createDetailRow(R.drawable.ic_user_gray, "Мастер: " + masterName);
        // Выделим мастера цветом, как в пользовательской части
        TextView masterText = (TextView) ((LinearLayout) masterRow).getChildAt(1);
        masterText.setTextColor(Color.parseColor("#B59AD6"));
        masterText.setTypeface(null, Typeface.BOLD);
        layout.addView(masterRow);

        // Кнопка изменения статуса
        if (!STATUS_FINISHED.equalsIgnoreCase(status)) {
            MaterialButton btn = new MaterialButton(this);
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(-1, -2);
            btnParams.topMargin = dpToPx(12);
            btn.setLayoutParams(btnParams);
            btn.setText("Изменить статус");
            btn.setAllCaps(false);
            btn.setCornerRadius(dpToPx(12));
            btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F6C1D4")));
            btn.setOnClickListener(v -> showUpdateStatusDialog(orderId, status));
            layout.addView(btn);
        }

        card.addView(layout);
        adminOrderContainer.addView(card);
    } catch (Exception e) {
        Log.e("OrdersAdmin", "Card Creation Error", e);
    }
}

    private String translateStatus(String status) {
        switch (status.toLowerCase()) {
            case STATUS_CREATED: return "Создан";
            case STATUS_WAITING: return "Вас ожидают";
            case STATUS_PROGRESS: return "Выполняется";
            case STATUS_FINISHED: return "Завершено";
            default: return "Обработка";
        }
    }

    private int getStatusColor(String status) {
        switch (status.toLowerCase()) {
            case STATUS_CREATED: return Color.parseColor("#2196F3"); // Синий
            case STATUS_WAITING: return Color.parseColor("#4CAF50"); // Зеленый
            case STATUS_PROGRESS: return Color.parseColor("#FF9800"); // Оранжевый
            case STATUS_FINISHED: return Color.parseColor("#673AB7"); // Фиолетовый
            default: return Color.GRAY;
        }
    }

    private void showUpdateStatusDialog(int orderId, String currentStatus) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_update_status, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextView title = dialogView.findViewById(R.id.dialogTitle);
        title.setText("Заказ #" + orderId);

        LinearLayout container = dialogView.findViewById(R.id.statusContainer);
        selectedStatusTemp = currentStatus;

        String[] displays = {"Создан", "Вас ожидают", "Выполняется", "Завершено"};
        String[] keys = {STATUS_CREATED, STATUS_WAITING, STATUS_PROGRESS, STATUS_FINISHED};

        // Очищаем и наполняем контейнер статусами
        container.removeAllViews();
        for (int i = 0; i < keys.length; i++) {
            final String key = keys[i];
            MaterialButton statusBtn = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dpToPx(48));
            lp.setMargins(0, 0, 0, dpToPx(8));
            statusBtn.setLayoutParams(lp);
            statusBtn.setText(displays[i]);
            statusBtn.setAllCaps(false);

            // БЕЗОПАСНАЯ ЗАГРУЗКА ШРИФТА
            try {
                Typeface tf = ResourcesCompat.getFont(this, R.font.comfortaa_semibold);
                if (tf != null) {
                    statusBtn.setTypeface(tf);
                }
            } catch (Exception e) {
                Log.e("OrdersAdmin", "Font not found: comfortaa_semibold", e);
                // Если шрифта нет, останется стандартный, но приложение НЕ упадет
            }
            statusBtn.setCornerRadius(dpToPx(15));

            // Логика подсветки выбранного
            updateStatusButtonStyle(statusBtn, key.equals(selectedStatusTemp));

            statusBtn.setOnClickListener(v -> {
                selectedStatusTemp = key;
                // Перерисовываем все кнопки в контейнере
                for (int j = 0; j < container.getChildCount(); j++) {
                    View child = container.getChildAt(j);
                    if (child instanceof MaterialButton) {
                        updateStatusButtonStyle((MaterialButton) child, keys[j].equals(selectedStatusTemp));
                    }
                }
            });
            container.addView(statusBtn);
        }

        dialogView.findViewById(R.id.cancelButton).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.updateButton).setOnClickListener(v -> {
            updateStatusRequest(orderId, selectedStatusTemp);
            dialog.dismiss();
        });

        dialog.show();
    }

    // Помогатор для стилизации кнопок выбора
    private void updateStatusButtonStyle(MaterialButton btn, boolean isSelected) {
        if (isSelected) {
            btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F6C1D4")));
            btn.setTextColor(Color.WHITE);
            btn.setStrokeColor(ColorStateList.valueOf(Color.TRANSPARENT));
        } else {
            btn.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
            btn.setTextColor(Color.parseColor("#A5949A"));
            btn.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#F6C1D4")));
            btn.setStrokeWidth(dpToPx(1));
        }
    }

    private void updateStatusRequest(int orderId, String newStatus) {
        String token = encryptedSharedPrefs.getAccessToken();
        JSONObject json = new JSONObject();
        try { json.put("status", newStatus); } catch (Exception e) {}

        RequestBody body = RequestBody.create(json.toString(), MediaType.parse("application/json"));
        Request req = new Request.Builder()
                .url("https://a24.clv-digital.tech/api/orders/admin/" + orderId)
                .put(body)
                .addHeader("Authorization", "Bearer " + token)
                .build();

        new OkHttpClient().newCall(req).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(OrdersAdminActivity.this, "Ошибка соединения", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) {
                if (response.isSuccessful()) {
                    runOnUiThread(() -> loadOrders());
                }
            }
        });
    }

    private View createDetailRow(int iconRes, String text) {
        LinearLayout row = new LinearLayout(this);
        row.setPadding(0, dpToPx(4), 0, dpToPx(4));
        row.setGravity(Gravity.CENTER_VERTICAL);

        ImageView img = new ImageView(this);
        try {
            img.setImageResource(iconRes);
        } catch (Exception e) {
            img.setImageResource(android.R.drawable.ic_menu_info_details);
        }
        img.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(16), dpToPx(16)));
        img.setColorFilter(Color.parseColor("#A5949A"));

        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setPadding(dpToPx(8), 0, 0, 0);
        tv.setTextColor(Color.parseColor("#7B7687"));

        row.addView(img);
        row.addView(tv);
        return row;
    }

    private void setupSearchView() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            private Timer timer = new Timer();
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                timer.cancel();
                timer = new Timer();
                timer.schedule(new TimerTask() {
                    @Override public void run() {
                        runOnUiThread(() -> filterOrders(s.toString()));
                    }
                }, 300);
            }
        });
    }


    private String getCorrectPlural(int n, String one, String few, String many) {
        int mod10 = n % 10;
        int mod100 = n % 100;
        if (mod10 == 1 && mod100 != 11) return one;
        if (mod10 >= 2 && mod10 <= 4 && (mod100 < 10 || mod100 >= 20)) return few;
        return many;
    }

    private int dpToPx(int dp) { return (int) (dp * getResources().getDisplayMetrics().density); }
}
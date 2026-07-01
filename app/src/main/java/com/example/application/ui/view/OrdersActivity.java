package com.example.application.ui.view;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.example.application.R;
import com.example.application.utils.EncryptedSharedPrefs;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.text.SimpleDateFormat;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class OrdersActivity extends AppCompatActivity {

    private LinearLayout orderContainer;
    private ImageView backBtn;
    private LinearLayout emptyStateContainer;
    private TextView currentOrdersTab, historyOrdersTab;
    private JSONArray ordersArray;
    private String pinkColor = "#F6C1D4";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        initViews();
        fetchOrders();
    }

    private void initViews() {
        orderContainer = findViewById(R.id.orderContainer);
        emptyStateContainer = findViewById(R.id.emptyStateContainer);
        currentOrdersTab = findViewById(R.id.currentOrdersTab);
        historyOrdersTab = findViewById(R.id.historyOrdersTab);
        backBtn = findViewById(R.id.backButton);

        if (backBtn != null) backBtn.setOnClickListener(v -> finish());

        currentOrdersTab.setOnClickListener(v -> {
            updateTabUI(true);
            displayOrders(false);
        });

        historyOrdersTab.setOnClickListener(v -> {
            updateTabUI(false);
            displayOrders(true);
        });
    }

    private void updateTabUI(boolean isCurrentActive) {
        if (isCurrentActive) {
            currentOrdersTab.setBackgroundColor(Color.parseColor(pinkColor));
            currentOrdersTab.setTextColor(Color.WHITE);
            currentOrdersTab.setTypeface(null, Typeface.BOLD);

            historyOrdersTab.setBackgroundColor(Color.WHITE);
            historyOrdersTab.setTextColor(Color.parseColor(pinkColor));
            historyOrdersTab.setTypeface(null, Typeface.NORMAL);
        } else {
            historyOrdersTab.setBackgroundColor(Color.parseColor(pinkColor));
            historyOrdersTab.setTextColor(Color.WHITE);
            historyOrdersTab.setTypeface(null, Typeface.BOLD);

            currentOrdersTab.setBackgroundColor(Color.WHITE);
            currentOrdersTab.setTextColor(Color.parseColor(pinkColor));
            currentOrdersTab.setTypeface(null, Typeface.NORMAL);
        }
    }

    private void fetchOrders() {
        String token;
        try {
            token = new EncryptedSharedPrefs(this).getAccessToken();
        } catch (GeneralSecurityException | IOException e) {
            return;
        }

        if (token == null) return;

        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url("https://a24.clv-digital.tech/api/orders")
                .addHeader("Authorization", "Bearer " + token)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> showEmptyState());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        String body = response.body().string();
                        ordersArray = new JSONArray(body);
                        runOnUiThread(() -> displayOrders(false));
                    } catch (Exception e) { e.printStackTrace(); }
                }
            }
        });
    }

    private void displayOrders(boolean showFinished) {
        orderContainer.removeAllViews();
        int count = 0;

        if (ordersArray != null) {
            for (int i = 0; i < ordersArray.length(); i++) {
                try {
                    JSONObject obj = ordersArray.getJSONObject(i);
                    String status = obj.optString("status", "").toLowerCase();
                    boolean isFinished = status.equals("finished") || status.equals("canceled");

                    if (showFinished == isFinished) {
                        addOrderCard(obj);
                        count++;
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }
        emptyStateContainer.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
    }

    private void addOrderCard(JSONObject orderObject) {
        try {
            // Логирование для отладки — здесь в Logcat вы увидите, пришел ли master_name
            android.util.Log.d("ORDER_DEBUG", "JSON data: " + orderObject.toString());

            int orderId = orderObject.getInt("id_order");
            String status = orderObject.getString("status");
            String services = orderObject.optString("services", "Услуги не указаны");

            // Извлекаем мастера (ключ должен совпадать с алиасом в SQL-запросе на бэкенде)
            String masterName = orderObject.optString("master_name", "Не назначен");
            if (masterName.equals("null") || masterName.isEmpty()) {
                masterName = "Не назначен";
            }

            // 1. Создание карточки
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.setMargins(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8));
            card.setLayoutParams(params);
            card.setRadius(dpToPx(28));
            card.setCardBackgroundColor(Color.parseColor("#FAF9FF"));
            card.setCardElevation(0);
            card.setStrokeWidth(dpToPx(1));
            card.setStrokeColor(Color.parseColor("#E6E1EE"));

            // 2. Основной контейнер (Горизонтальный)
            LinearLayout root = new LinearLayout(this);
            root.setOrientation(LinearLayout.HORIZONTAL);
            root.setPadding(dpToPx(20), dpToPx(20), dpToPx(20), dpToPx(20));
            root.setGravity(Gravity.CENTER_VERTICAL);
            card.addView(root);

            // 3. Левая часть (Текстовая информация)
            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);
            left.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

            // Номер заказа
            TextView title = new TextView(this);
            title.setText("Заказ #" + orderId);
            title.setTextSize(16f);
            title.setTextColor(Color.parseColor("#4A4446"));
            title.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
            left.addView(title);

            // Дата и время
            String rawTime = orderObject.optString("order_time", "");
            String formattedTime = (rawTime.length() >= 5) ? rawTime.substring(0, 5) : rawTime;
            TextView date = new TextView(this);
            date.setText(formatDate(orderObject.getString("order_date")) + " в " + formattedTime);
            date.setTextSize(13f);
            date.setTextColor(Color.parseColor("#7B7687"));
            date.setPadding(0, dpToPx(6), 0, 0);
            left.addView(date);

            // Услуги
            TextView serviceTv = new TextView(this);
            serviceTv.setText(services);
            serviceTv.setTextSize(13f);
            serviceTv.setTextColor(Color.parseColor("#4A4446"));
            serviceTv.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
            serviceTv.setPadding(0, dpToPx(8), 0, 0);
            left.addView(serviceTv);

            // Мастер
            TextView masterTv = new TextView(this);
            masterTv.setText("Мастер: " + masterName);
            masterTv.setTextSize(13f);
            masterTv.setTextColor(Color.parseColor("#B59AD6")); // Нежный фиолетовый акцент
            masterTv.setPadding(0, dpToPx(4), 0, 0);
            left.addView(masterTv);

            root.addView(left);

            // 4. Правая часть (Статус и кнопка отмены)
            LinearLayout right = new LinearLayout(this);
            right.setOrientation(LinearLayout.VERTICAL);
            right.setGravity(Gravity.END);

            // Чип статуса
            TextView statusChip = new TextView(this);
            statusChip.setText(translateStatus(status));
            statusChip.setTextSize(11f);
            statusChip.setTextColor(getStatusColor(status));
            statusChip.setPadding(dpToPx(10), dpToPx(4), dpToPx(10), dpToPx(4));
            GradientDrawable chipBg = new GradientDrawable();
            chipBg.setColor(Color.WHITE);
            chipBg.setCornerRadius(dpToPx(12));
            statusChip.setBackground(chipBg);
            right.addView(statusChip);

            // Кнопка отмены (показывается только для активных заказов)
            if (!status.equalsIgnoreCase("finished") && !status.equalsIgnoreCase("canceled")) {
                TextView cancel = new TextView(this);
                cancel.setText("Отменить");
                cancel.setTextSize(12f);
                cancel.setTextColor(Color.parseColor("#FFBAB1")); // Розоватый оттенок
                cancel.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
                cancel.setPadding(0, dpToPx(15), 0, 0);
                cancel.setOnClickListener(v -> showCancelConfirmDialog(orderId, card));
                right.addView(cancel);
            }

            root.addView(right);

            // Добавляем готовую карточку в контейнер на экране
            orderContainer.addView(card);

        } catch (Exception e) {
            e.printStackTrace();
            android.util.Log.e("ORDER_ERROR", "Ошибка при создании карточки заказа: " + e.getMessage());
        }
    }
    private void showCancelConfirmDialog(int orderId, View cardView) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_confirm, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        TextView title = dialogView.findViewById(R.id.dialogTitle);
        TextView message = dialogView.findViewById(R.id.dialogMessage);
        Button confirmBtn = dialogView.findViewById(R.id.confirmButton);
        Button cancelBtn = dialogView.findViewById(R.id.cancelButton);

        title.setText("Отмена записи");
        message.setText("Вы уверены, что хотите отменить запись #" + orderId + "?");
        confirmBtn.setText("Да, отменить");

        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        confirmBtn.setOnClickListener(v -> {
            executeDeleteRequest(orderId, cardView);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void executeDeleteRequest(int orderId, View card) {
        String token;
        try {
            token = new EncryptedSharedPrefs(this).getAccessToken();
        } catch (Exception e) { return; }

        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url("https://a24.clv-digital.tech/api/orders/" + orderId)
                .delete()
                .addHeader("Authorization", "Bearer " + token)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(OrdersActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    runOnUiThread(() -> {
                        card.animate().alpha(0f).translationX(100f).setDuration(300).withEndAction(() -> {
                            orderContainer.removeView(card);
                            if (orderContainer.getChildCount() == 0) emptyStateContainer.setVisibility(View.VISIBLE);
                        }).start();
                        Toast.makeText(OrdersActivity.this, "Запись отменена", Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }

    private int getStatusColor(String status) {
        switch (status.toLowerCase()) {
            case "finished": return Color.GRAY;
            case "canceled": return Color.RED;
            default: return Color.parseColor(pinkColor);
        }
    }

    private String translateStatus(String status) {
        switch (status.toLowerCase()) {
            case "created": return "Ожидание";
            case "finished": return "Завершен";
            case "canceled": return "Отменен";
            default: return "В работе";
        }
    }

    private void showEmptyState() {
        emptyStateContainer.setVisibility(View.VISIBLE);
        orderContainer.removeAllViews();
    }

    private String formatDate(String raw) {
        try {
            return new SimpleDateFormat("dd.MM.yyyy").format(new SimpleDateFormat("yyyy-MM-dd").parse(raw));
        } catch (Exception e) { return raw; }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
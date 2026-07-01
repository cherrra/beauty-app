package com.example.application.ui.view;

import android.content.Intent;
import android.graphics.Color;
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
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.application.R;
import com.example.application.ui.viewmodel.UserViewModel;
import com.example.application.utils.EncryptedSharedPrefs;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class AccountActivity extends AppCompatActivity {
    private UserViewModel userViewModel;
    private EncryptedSharedPrefs encryptedSharedPrefs;

    // UI Поля профиля
    private ImageView profileImageView;
    private TextView usernameTV, emailTV, birthDateTV, phoneTV;

    // UI Поля записей
    private LinearLayout orderContainer;
    private View emptyStateContainer;
    private Button viewAllOrdersButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);
        findViewById(R.id.deleteAccountButton).setOnClickListener(v -> showDeleteAccountDialog());
        initViews();
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        try {
            encryptedSharedPrefs = new EncryptedSharedPrefs(this);
            String token = encryptedSharedPrefs.getAccessToken();
            if (token != null) {
                observeUserData(token);
                fetchOrderHistory(token);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        setupNavigationButtons();
    }

    private void initViews() {
        // Связываем с XML (ID теперь точно совпадают)
        usernameTV = findViewById(R.id.usernameTextView);
        emailTV = findViewById(R.id.emailTextView);
        birthDateTV = findViewById(R.id.birthDateDetailsTextView);
        phoneTV = findViewById(R.id.phoneNumberDetailsTextView);
        profileImageView = findViewById(R.id.profileImageView);

        orderContainer = findViewById(R.id.orderContainer);
        emptyStateContainer = findViewById(R.id.emptyStateContainer);
        viewAllOrdersButton = findViewById(R.id.viewAllOrdersButton);

        findViewById(R.id.logoutButton).setOnClickListener(v -> logout());

        // Кнопка редактирования (переход и передача данных)
        findViewById(R.id.infoButton).setOnClickListener(v -> {
            Intent intent = new Intent(this, EditActivity.class);
            intent.putExtra("username", usernameTV.getText().toString());
            intent.putExtra("email", emailTV.getText().toString());
            intent.putExtra("birthDate", birthDateTV.getText().toString());
            intent.putExtra("phoneNumber", phoneTV.getText().toString());
            startActivity(intent);
        });

        // Кнопка перехода ко всем записям
        viewAllOrdersButton.setOnClickListener(v -> {
            startActivity(new Intent(this, OrdersActivity.class));
        });
    }

    private void observeUserData(String token) {
        userViewModel.getUser(token).observe(this, user -> {
            if (user != null) {
                usernameTV.setText(user.getUsername());
                emailTV.setText(user.getEmail());

                String bDay = user.getBirthDate();
                birthDateTV.setText(bDay != null && !bDay.isEmpty() ? bDay : "Дата не указана");

                String phone = user.getPhoneNumber();
                phoneTV.setText(phone != null && !phone.isEmpty() ? phone : "Телефон не указан");

                if (user.getLinkImg() != null && !user.getLinkImg().isEmpty()) {
                    loadProfileImage(user.getLinkImg());
                }
            }
        });
    }

    private void fetchOrderHistory(String token) {
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url("https://a24.clv-digital.tech/api/orders")
                .addHeader("Authorization", "Bearer " + token)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> emptyStateContainer.setVisibility(View.VISIBLE));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        String body = response.body().string();
                        JSONArray orders = new JSONArray(body);
                        runOnUiThread(() -> filterAndRenderOrders(orders));
                    } catch (Exception e) { e.printStackTrace(); }
                }
            }
        });
    }

    private void filterAndRenderOrders(JSONArray orders) {
        try {
            orderContainer.removeAllViews();
            int shownCount = 0;

            for (int i = 0; i < orders.length(); i++) {
                JSONObject obj = orders.getJSONObject(i);
                String status = obj.optString("status", "new").toLowerCase();

                // ФИЛЬТР: Пропускаем, если статус "finished"
                if (status.equals("finished")) continue;

                addOrderCard(obj);
                shownCount++;

                // Показываем только 3 ближайших на этой странице
                if (shownCount >= 3) break;
            }

            emptyStateContainer.setVisibility(shownCount == 0 ? View.VISIBLE : View.GONE);
        } catch (Exception e) { e.printStackTrace(); }
    }

private void addOrderCard(JSONObject obj) throws Exception {

    int orderId = obj.optInt("id_order", 0);
    String status = obj.optString("status", "");
    String serviceName = obj.optString("services", "Услуга салона");

    // Карточка
    MaterialCardView card = new MaterialCardView(this);

    LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
    params.setMargins(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8));
    card.setLayoutParams(params);

    card.setRadius(dpToPx(28));
    card.setCardBackgroundColor(Color.parseColor("#FAF9FF"));
    card.setCardElevation(0);
    card.setStrokeWidth(dpToPx(1));
    card.setStrokeColor(Color.parseColor("#E6E1EE"));

    // Корень
    LinearLayout root = new LinearLayout(this);
    root.setOrientation(LinearLayout.HORIZONTAL);
    root.setPadding(dpToPx(18), dpToPx(18), dpToPx(18), dpToPx(18));
    root.setGravity(Gravity.CENTER_VERTICAL);
    card.addView(root);

    // Левая часть
    LinearLayout left = new LinearLayout(this);
    left.setOrientation(LinearLayout.VERTICAL);
    left.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

    TextView title = new TextView(this);
    title.setText(orderId != 0 ? "Заказ #" + orderId : "Запись");
    title.setTextSize(15f);
    title.setTextColor(Color.parseColor("#4A4446"));
    title.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
    left.addView(title);

    TextView service = new TextView(this);
    service.setText(serviceName);
    service.setTextSize(12.5f);
    service.setTextColor(Color.parseColor("#7B7687"));
    service.setPadding(0, dpToPx(6), 0, dpToPx(6));
    left.addView(service);

//    TextView date = new TextView(this);
//    String rawTime = obj.optString("order_time", ""); // Например: "14:30:00"
//    String formattedTime = rawTime;
//
//    // Если строка содержит время (как минимум ЧЧ:ММ), берем первые 5 символов
//    if (rawTime != null && rawTime.length() >= 5) {
//        formattedTime = rawTime.substring(0, 5);
//    }
//
//    date.setText(
//            obj.optString("order_date") + " в " + formattedTime
//    );
//    date.setTextSize(12f);
//    date.setTextColor(Color.parseColor("#7B7687"));
//    left.addView(date);
//    date.setText(
//            obj.optString("order_date") + " в " + obj.optString("order_time")
//    );
//    date.setTextSize(12f);
//    date.setTextColor(Color.parseColor("#7B7687"));
//    left.addView(date);

    root.addView(left);

    // Правая часть
    LinearLayout right = new LinearLayout(this);
    right.setOrientation(LinearLayout.VERTICAL);
    right.setGravity(Gravity.END);

    // Статус — чип
    if (!status.isEmpty()) {
        TextView statusChip = new TextView(this);
        statusChip.setText(translateStatus(status));
        statusChip.setTextSize(11f);
        statusChip.setTextColor(getStatusColor(status));
        statusChip.setPadding(dpToPx(10), dpToPx(4), dpToPx(10), dpToPx(4));

        GradientDrawable chipBg = new GradientDrawable();
        chipBg.setColor(Color.parseColor("#FFFFFF"));
        chipBg.setCornerRadius(dpToPx(12));
        statusChip.setBackground(chipBg);

        right.addView(statusChip);
    }

    root.addView(right);

    orderContainer.addView(card);
}
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
    private void loadProfileImage(String path) {
        String url = "https://a24.clv-digital.tech/api/" + (path.startsWith("/") ? path.substring(1) : path);
        Glide.with(this).load(url).circleCrop().placeholder(R.drawable.ic_placeholder).into(profileImageView);
    }

    private void setupNavigationButtons() {
        findViewById(R.id.homeButton).setOnClickListener(v -> startActivity(new Intent(this, HomeActivity.class)));
        findViewById(R.id.orderButton).setOnClickListener(v -> startActivity(new Intent(this, AddOrderActivity.class)));
        findViewById(R.id.favButton).setOnClickListener(v -> startActivity(new Intent(this, FavoriteActivity.class)));
    }

    private void logout() {
        // Инфлейтим кастомный макет подтверждения
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_confirm, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();

        // Делаем фон прозрачным, чтобы были видны закругленные углы карточки
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Находим элементы внутри диалога
        TextView title = dialogView.findViewById(R.id.dialogTitle);
        TextView message = dialogView.findViewById(R.id.dialogMessage);
        com.google.android.material.button.MaterialButton confirmBtn = dialogView.findViewById(R.id.confirmButton);
        com.google.android.material.button.MaterialButton cancelBtn = dialogView.findViewById(R.id.cancelButton);

        // Устанавливаем тексты для выхода
        title.setText("Выход из профиля");
        message.setText("Вы уверены, что хотите завершить текущий сеанс?");
        confirmBtn.setText("Выйти");

        // Обработка кнопки "Отмена"
        cancelBtn.setOnClickListener(v -> dialog.dismiss());

        // Обработка кнопки "Выйти"
        confirmBtn.setOnClickListener(v -> {
            try {
                // Очищаем токены безопасности
                encryptedSharedPrefs.clearTokens();

                // Переходим на главный экран и очищаем стек активностей
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);

                finish();
            } catch (Exception e) {
                e.printStackTrace();
            }
            dialog.dismiss();
        });

        dialog.show();
    }

    private void showDeleteAccountDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_confirm, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        TextView title = dialogView.findViewById(R.id.dialogTitle);
        TextView message = dialogView.findViewById(R.id.dialogMessage);
        com.google.android.material.button.MaterialButton confirmBtn = dialogView.findViewById(R.id.confirmButton);

        title.setText("Удаление аккаунта");
        message.setText("Это действие необратимо. Все ваши данные и история записей будут удалены. Продолжить?");
        confirmBtn.setText("Удалить");

        // Можно подкрасить кнопку удаления в красный программно, если нужно выделить опасность
        confirmBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#FF8A80")));

        dialogView.findViewById(R.id.cancelButton).setOnClickListener(v -> dialog.dismiss());

        confirmBtn.setOnClickListener(v -> {
            performDeleteAccount();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void performDeleteAccount() {
        String token = encryptedSharedPrefs.getAccessToken();
        if (token == null) return;

        userViewModel.deleteAccount(token).observe(this, success -> {
            if (success) {
                Toast.makeText(this, "Ваш аккаунт успешно удален", Toast.LENGTH_LONG).show();
                // Очищаем токены и выходим на экран входа
                try {
                    encryptedSharedPrefs.clearTokens();
                } catch (Exception e) { e.printStackTrace(); }

                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Ошибка при удалении. Попробуйте позже", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private String translateStatus(String status) {
        switch (status.toLowerCase()) {
            case "created": return "Ожидание";
            case "finished": return "Завершен";
            case "in_progress": return "В работе";
            case "completed": return "Вас ожидают";
            case "canceled": return "Отменен";
            default: return "В работе";
        }
    }
    private int getStatusColor(String status) {
        if (status == null) return Color.parseColor("#7B7687");

        switch (status.toLowerCase()) {
            case "created":
                return Color.parseColor("#F6C1D4"); // розовый
            case "completed":
                return Color.parseColor("#B59AD6"); // сиреневый
            case "in_progress":
                return Color.parseColor("#8ECAE6"); // нежно-голубой
            case "finished":
                return Color.parseColor("#8BC5A6"); // мягкий зелёный
            case "canceled":
                return Color.parseColor("#E57373"); // приглушённый красный
            default:
                return Color.parseColor("#7B7687"); // серо-фиолетовый
        }
    }


}
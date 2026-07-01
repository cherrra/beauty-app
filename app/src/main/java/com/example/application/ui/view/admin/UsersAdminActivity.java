package com.example.application.ui.view.admin;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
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

import com.bumptech.glide.Glide;
import com.example.application.R;
import com.example.application.ui.viewmodel.UserViewModel;
import com.example.application.utils.EncryptedSharedPrefs;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class UsersAdminActivity extends AppCompatActivity {

    private LinearLayout userContainer;
    private EncryptedSharedPrefs encryptedSharedPrefs;
    private final UserViewModel usersViewModel = new UserViewModel();
    private EditText searchEditText;
    private JSONArray allUsers = new JSONArray();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users);

        userContainer = findViewById(R.id.userContainer);
        searchEditText = findViewById(R.id.searchEditText);

        setupNavigation();
        setupSearchView();

        try {
            encryptedSharedPrefs = new EncryptedSharedPrefs(this);
            String token = encryptedSharedPrefs.getAccessToken();
            if (token != null) {
                fetchUsers(token);
            }
        } catch (Exception e) {
            Log.e("UsersAdminActivity", "Init error", e);
        }
    }

    private void setupSearchView() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            private Timer timer = new Timer();
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                timer.cancel();
                timer = new Timer();
                timer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        runOnUiThread(() -> filterUsers(s.toString()));
                    }
                }, 300);
            }
        });
    }

    private void filterUsers(String query) {
        userContainer.removeAllViews();
        try {
            for (int i = 0; i < allUsers.length(); i++) {
                JSONObject user = allUsers.getJSONObject(i);
                if (user.getString("username").toLowerCase().contains(query.toLowerCase())) {
                    addUserCard(user);
                }
            }
        } catch (JSONException e) { e.printStackTrace(); }
    }

    private void fetchUsers(String token) {
        usersViewModel.fetchUsers(token, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(UsersAdminActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        allUsers = new JSONArray(response.body().string());
                        runOnUiThread(() -> {
                            userContainer.removeAllViews();
                            filterUsers("");
                        });
                    } catch (Exception e) { e.printStackTrace(); }
                }
            }
        });
    }

    private void addUserCard(JSONObject userObject) throws JSONException {
        int userId = userObject.getInt("id");
        String username = userObject.getString("username");
        String email = userObject.optString("email", "Email не указан");
        String imageUrl = userObject.optString("link_img", null);

        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
        cardParams.setMargins(0, 0, 0, dpToPx(16));
        card.setLayoutParams(cardParams);
        card.setRadius(dpToPx(24));
        card.setCardElevation(dpToPx(2));
        card.setCardBackgroundColor(Color.parseColor("#FAF9FF"));

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);

        LinearLayout topLayout = new LinearLayout(this);
        topLayout.setOrientation(LinearLayout.HORIZONTAL);
        topLayout.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));
        topLayout.setGravity(Gravity.CENTER_VERTICAL);

        ImageView avatar = new ImageView(this);
        loadUserAvatar(avatar, imageUrl);
        topLayout.addView(avatar, new LinearLayout.LayoutParams(dpToPx(50), dpToPx(50)));

        LinearLayout infoLayout = new LinearLayout(this);
        infoLayout.setOrientation(LinearLayout.VERTICAL);
        infoLayout.setPadding(dpToPx(12), 0, 0, 0);
        infoLayout.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

        TextView nameTv = new TextView(this);
        nameTv.setText(username);
        nameTv.setTextSize(16f);
        nameTv.setTextColor(Color.parseColor("#4A4446"));
        nameTv.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
        infoLayout.addView(nameTv);

        TextView emailTv = new TextView(this);
        emailTv.setText(email);
        emailTv.setTextSize(12f);
        emailTv.setTextColor(Color.parseColor("#A5949A"));
        emailTv.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
        infoLayout.addView(emailTv);

        topLayout.addView(infoLayout);

        ImageView arrow = new ImageView(this);
        arrow.setImageResource(android.R.drawable.arrow_down_float);
        arrow.setColorFilter(Color.parseColor("#F6C1D4"));
        topLayout.addView(arrow, new LinearLayout.LayoutParams(dpToPx(24), dpToPx(24)));

        mainLayout.addView(topLayout);

        // --- ВЫПАДАЮЩЕЕ МЕНЮ ---
        LinearLayout dropdown = new LinearLayout(this);
        dropdown.setOrientation(LinearLayout.VERTICAL);
        dropdown.setPadding(dpToPx(16), 0, dpToPx(16), dpToPx(16));
        dropdown.setVisibility(View.GONE);

        // Создаем ряды с пометкой "Загрузка..."
        View birthRow = createDetailRow("Дата рождения:", "Нажмите для загрузки...");
        View phoneRow = createDetailRow("Телефон:", "Нажмите для загрузки...");
        dropdown.addView(birthRow);
        dropdown.addView(phoneRow);

        Button deleteBtn = new Button(this);
        deleteBtn.setText("Удалить");
        deleteBtn.setAllCaps(false);
        deleteBtn.setTextColor(Color.WHITE);
        deleteBtn.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(Color.parseColor("#FFBAB1"));
        btnBg.setCornerRadius(dpToPx(15));
        deleteBtn.setBackground(btnBg);
        deleteBtn.setOnClickListener(v -> confirmDelete(userId, card));

        LinearLayout btnWrapper = new LinearLayout(this);
        btnWrapper.setGravity(Gravity.END);
        btnWrapper.addView(deleteBtn, new LinearLayout.LayoutParams(dpToPx(100), dpToPx(45)));
        dropdown.addView(btnWrapper);

        mainLayout.addView(dropdown);
        card.addView(mainLayout);

        // Клик: раскрытие + загрузка деталей
        topLayout.setOnClickListener(v -> {
            if (dropdown.getVisibility() == View.GONE) {
                dropdown.setVisibility(View.VISIBLE);
                arrow.animate().rotation(180).setDuration(200).start();
                // Запускаем загрузку
                loadUserDetails(userId, birthRow, phoneRow);
            } else {
                dropdown.setVisibility(View.GONE);
                arrow.animate().rotation(0).setDuration(200).start();
            }
        });

        userContainer.addView(card);
    }

    private void loadUserDetails(int userId, View birthRow, View phoneRow) {
        String token = encryptedSharedPrefs.getAccessToken();
        usersViewModel.getUserById(token, userId, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    updateDetailValue(birthRow, "Ошибка сети");
                    updateDetailValue(phoneRow, "Ошибка сети");
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.body() != null) {
                    String responseBody = response.body().string();
                    // ВНИМАНИЕ: Смотрите этот лог в Logcat!
                    Log.d("DEBUG_JSON_FULL", "User ID " + userId + " Response: " + responseBody);

                    if (response.isSuccessful()) {
                        try {
                            JSONObject details = new JSONObject(responseBody);

                            // Проверяем все возможные варианты ключей (snake_case, camelCase, и сокращения)
                            String birth = details.optString("birth_date",
                                    details.optString("birthDate",
                                            details.optString("birthday", "Не указана")));

                            String phone = details.optString("phone_number",
                                    details.optString("phoneNumber",
                                            details.optString("phone", "Не указан")));

                            runOnUiThread(() -> {
                                updateDetailValue(birthRow, birth);
                                updateDetailValue(phoneRow, phone);
                            });
                        } catch (Exception e) {
                            Log.e("DEBUG_JSON_ERROR", "Ошибка парсинга", e);
                        }
                    } else {
                        runOnUiThread(() -> {
                            updateDetailValue(birthRow, "Ошибка сервера: " + response.code());
                        });
                    }
                }
            }
        });
    }
    private void updateDetailValue(View row, String value) {
        if (row instanceof LinearLayout) {
            View valueTv = ((LinearLayout) row).getChildAt(1);
            if (valueTv instanceof TextView) {
                ((TextView) valueTv).setText(value.equals("null") || value.isEmpty() ? "Не указано" : value);
            }
        }
    }

    private View createDetailRow(String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dpToPx(4), 0, dpToPx(4));

        TextView labelTv = new TextView(this);
        labelTv.setText(label);
        labelTv.setTextSize(13f);
        labelTv.setTextColor(Color.parseColor("#A5949A"));
        labelTv.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
        labelTv.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(120), -2));

        TextView valueTv = new TextView(this);
        valueTv.setText(value);
        valueTv.setTextSize(13f);
        valueTv.setTextColor(Color.parseColor("#4A4446"));
        valueTv.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));

        row.addView(labelTv);
        row.addView(valueTv);
        return row;
    }

    private void confirmDelete(int id, View view) {
        new AlertDialog.Builder(this)
                .setTitle("Удаление")
                .setMessage("Удалить пользователя?")
                .setPositiveButton("Да", (d, w) -> {
                    usersViewModel.deleteUser(id, encryptedSharedPrefs.getAccessToken(), new Callback() {
                        @Override
                        public void onFailure(Call call, IOException e) {}
                        @Override
                        public void onResponse(Call call, Response response) {
                            if (response.isSuccessful()) {
                                runOnUiThread(() -> userContainer.removeView(view));
                            }
                        }
                    });
                })
                .setNegativeButton("Нет", null)
                .show();
    }

    private void loadUserAvatar(ImageView iv, String url) {
        if (url != null && !url.isEmpty()) {
            if (!url.startsWith("http")) url = "http://10.0.2.2:5000/" + url;
            Glide.with(this).load(url).circleCrop().into(iv);
        } else {
            iv.setImageResource(R.drawable.ic_user_gray);
        }
    }

    private void setupNavigation() {
        findViewById(R.id.homeButton).setOnClickListener(v -> startActivity(new Intent(this, HomeAdminActivity.class)));
        findViewById(R.id.usersButton).setOnClickListener(v -> startActivity(new Intent(this, MasterAdminActivity.class)));
        findViewById(R.id.orderButton).setOnClickListener(v -> startActivity(new Intent(this, OrdersAdminActivity.class)));
        findViewById(R.id.usersAdminButton).setOnClickListener(v -> startActivity(new Intent(this, UsersAdminActivity.class)));
    }

    private int dpToPx(int dp) { return (int) (dp * getResources().getDisplayMetrics().density); }
}
package com.example.application.ui.view.admin;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.application.R;
import com.example.application.data.model.Category;
import com.example.application.ui.view.LoginActivity;
import com.example.application.ui.viewmodel.CategoryViewModel;
import com.example.application.utils.EncryptedSharedPrefs;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class HomeAdminActivity extends AppCompatActivity {
    private LinearLayout categoryContainer;
    private CategoryViewModel categoryViewModel;
    private EncryptedSharedPrefs encryptedSharedPrefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_admin);

        categoryContainer = findViewById(R.id.categoryContainer);

        // Навигация
        findViewById(R.id.homeButton).setOnClickListener(v -> startActivity(new Intent(this, HomeAdminActivity.class)));
        findViewById(R.id.usersButton).setOnClickListener(v -> startActivity(new Intent(this, MasterAdminActivity.class)));
        findViewById(R.id.orderButton).setOnClickListener(v -> startActivity(new Intent(this, OrdersAdminActivity.class)));
        findViewById(R.id.usersAdminButton).setOnClickListener(v -> startActivity(new Intent(this, UsersAdminActivity.class)));

        findViewById(R.id.addCategoryButton).setOnClickListener(v -> showAddCategoryDialog());
        findViewById(R.id.logoutButton).setOnClickListener(v -> showLogoutDialog());
        categoryViewModel = new ViewModelProvider(this).get(CategoryViewModel.class);

        try {
            encryptedSharedPrefs = new EncryptedSharedPrefs(this);
            String token = encryptedSharedPrefs.getAccessToken();
            if (token != null) {
                observeCategories(token);
            } else {
                Toast.makeText(this, "Необходима авторизация", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void observeCategories(String token) {
        categoryViewModel.getCategories(token).observe(this, categories -> {
            if (categories != null) {
                updateCategoryUI(categories);
            } else {
                Toast.makeText(this, "Ошибка загрузки категорий", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateCategoryUI(List<Category> categories) {
        categoryContainer.removeAllViews();
        for (Category category : categories) {
            addCategoryCard(category);
        }
    }

    private void showAddCategoryDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_category, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextInputEditText nameInput = dialogView.findViewById(R.id.categoryNameInput);
        dialogView.findViewById(R.id.cancelButton).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.addButton).setOnClickListener(v -> {
            String name = nameInput.getText().toString();
            if (!name.isEmpty()) {
                createCategory(name);
                dialog.dismiss();
            } else {
                nameInput.setError("Введите название");
            }
        });
        dialog.show();
    }

    private void createCategory(String categoryName) {
        try {
            String token = encryptedSharedPrefs.getAccessToken();
            if (token != null) {
                categoryViewModel.createCategory(categoryName, token, new Callback() {
                    @Override public void onFailure(Call call, IOException e) {}
                    @Override public void onResponse(Call call, Response response) throws IOException {
                        if (response.isSuccessful()) {
                            runOnUiThread(() -> observeCategories(token));
                        }
                    }
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void addCategoryCard(Category category) {
        // Обязательно final для использования в лямбде
        final MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
        cardParams.setMargins(0, 0, 0, dpToPx(16));
        card.setLayoutParams(cardParams);
        card.setRadius(dpToPx(28));
        card.setCardBackgroundColor(Color.parseColor("#FAF9FF"));
        card.setStrokeWidth(0);

        LinearLayout innerLayout = new LinearLayout(this);
        innerLayout.setPadding(dpToPx(20), dpToPx(20), dpToPx(20), dpToPx(20));
        innerLayout.setGravity(Gravity.CENTER_VERTICAL);

        TextView nameView = new TextView(this);
        nameView.setText(category.getCategoryName());
        nameView.setTextColor(Color.parseColor("#4A4446"));
        nameView.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
        nameView.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

        ImageButton deleteBtn = new ImageButton(this);
        deleteBtn.setImageResource(R.drawable.ic_close);
        deleteBtn.setBackgroundColor(Color.TRANSPARENT);
        deleteBtn.setColorFilter(Color.parseColor("#FFBAB1"));

        // Передаем саму карточку (card) в метод подтверждения
        deleteBtn.setOnClickListener(v -> confirmAndDeleteCategory(category.getIdCategory(), card));

        ImageButton editBtn = new ImageButton(this);
        editBtn.setImageResource(R.drawable.ic_edit);
        editBtn.setBackgroundColor(Color.TRANSPARENT);
        editBtn.setColorFilter(Color.parseColor("#F6C1D4"));
        editBtn.setOnClickListener(v -> showEditCategoryDialog(category.getIdCategory(), category.getCategoryName()));

        innerLayout.addView(nameView);
        innerLayout.addView(editBtn);
        innerLayout.addView(deleteBtn);
        card.addView(innerLayout);

        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, ServicesAdminActivity.class);
            intent.putExtra("id_category", category.getIdCategory());
            startActivity(intent);
        });

        categoryContainer.addView(card);
    }

    private void confirmAndDeleteCategory(int categoryId, View cardView) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_confirm, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        dialogView.findViewById(R.id.cancelButton).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.confirmButton).setOnClickListener(v -> {
            deleteCategory(categoryId, cardView);
            dialog.dismiss();
        });
        dialog.show();
    }

    private void deleteCategory(int categoryId, View cardView) {
        try {
            String token = encryptedSharedPrefs.getAccessToken();
            if (token != null) {
                categoryViewModel.deleteCategory(categoryId, token, new Callback() {
                    @Override public void onFailure(Call call, IOException e) {
                        runOnUiThread(() -> Toast.makeText(HomeAdminActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show());
                    }
                    @Override public void onResponse(Call call, Response response) throws IOException {
                        if (response.isSuccessful()) {
                            runOnUiThread(() -> categoryContainer.removeView(cardView));
                        }
                    }
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showEditCategoryDialog(int categoryId, String currentName) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_category, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextInputEditText nameInput = dialogView.findViewById(R.id.categoryNameInput);
        nameInput.setText(currentName);

        dialogView.findViewById(R.id.cancelButton).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.saveButton).setOnClickListener(v -> {
            String newName = nameInput.getText().toString();
            if (!newName.isEmpty()) {
                updateCategory(categoryId, newName);
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    private void updateCategory(int categoryId, String newName) {
        try {
            String token = encryptedSharedPrefs.getAccessToken();
            categoryViewModel.updateCategory(categoryId, newName, token, new Callback() {
                @Override public void onFailure(Call call, IOException e) {}
                @Override public void onResponse(Call call, Response response) throws IOException {
                    if (response.isSuccessful()) runOnUiThread(() -> observeCategories(token));
                }
            });
        } catch (Exception e) { e.printStackTrace(); }
    }
    private void showLogoutDialog() {
        // Инфлейтим ваш красивый диалог
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_confirm, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();

        // Делаем фон прозрачным для скругленных углов CardView
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Находим элементы в макете диалога
        TextView title = dialogView.findViewById(R.id.dialogTitle);
        TextView message = dialogView.findViewById(R.id.dialogMessage);
        com.google.android.material.button.MaterialButton confirmBtn = dialogView.findViewById(R.id.confirmButton);

        // Устанавливаем тексты специально для выхода
        title.setText("Выход из аккаунта");
        message.setText("Вы уверены, что хотите выйти из панели управления?");
        confirmBtn.setText("Выйти");

        // Обработка кнопок
        dialogView.findViewById(R.id.cancelButton).setOnClickListener(v -> dialog.dismiss());

        confirmBtn.setOnClickListener(v -> {
            performLogout();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void performLogout() {
        try {
            // 1. Очищаем сохраненный токен
            if (encryptedSharedPrefs != null) {
                encryptedSharedPrefs.clearTokens(); // Или метод, который удаляет конкретно accessToken
            }

            // 2. Переходим на экран логина
            // Замените LoginActivity.class на ваш актуальный класс входа
            Intent intent = new Intent(this, LoginActivity.class);

            // Очищаем стек активностей, чтобы нельзя было вернуться назад кнопкой "Back"
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

            finish();
            Toast.makeText(this, "Вы вышли из системы", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("Logout", "Ошибка при выходе", e);
        }
    }
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
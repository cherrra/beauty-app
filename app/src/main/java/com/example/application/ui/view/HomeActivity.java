package com.example.application.ui.view;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.application.R;
import com.example.application.data.model.Category;
import com.example.application.ui.viewmodel.CategoryViewModel;
import com.example.application.ui.viewmodel.UserViewModel;
import com.example.application.utils.EncryptedSharedPrefs;

import java.util.List;

public class HomeActivity extends AppCompatActivity {
    private GridLayout categoryContainer;
    private CategoryViewModel categoryViewModel;
    private UserViewModel userViewModel;
    private TextView userNameTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);


        userNameTextView = findViewById(R.id.userNameTextView);

        TextView homeButton = findViewById(R.id.homeButton);
        homeButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, HomeActivity.class);
            startActivity(intent);
        });

        TextView accountButton = findViewById(R.id.accountButton);
        accountButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, AccountActivity.class);
            startActivity(intent);
        });

        TextView garageButton = findViewById(R.id.favButton);
        garageButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, FavoriteActivity.class);
            startActivity(intent);
        });

        TextView orderButton = findViewById(R.id.orderButton);
        orderButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, AddOrderActivity.class);
            startActivity(intent);
        });

        TextView mastersButton = findViewById(R.id.mastersButton);
        mastersButton.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, MastersActivity.class);
            startActivity(intent);
        });

        categoryContainer = findViewById(R.id.categoryContainer);
        categoryViewModel = new ViewModelProvider(this).get(CategoryViewModel.class);
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        try {
            EncryptedSharedPrefs encryptedSharedPrefs = new EncryptedSharedPrefs(this);
            String token = encryptedSharedPrefs.getAccessToken();

            if (token != null) {
                loadUserDataAndCategories(token);
            } else {
                userNameTextView.setText("Гость");
                Toast.makeText(this, "Для записи необходима авторизация", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка инициализации данных", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadUserDataAndCategories(String token) {
        userViewModel.getUser(token).observe(this, user -> {
            if (user != null) {
                userNameTextView.setText(user.getUsername());
            } else {
                userNameTextView.setText("Гость");
                Toast.makeText(this, "Не удалось загрузить данные пользователя", Toast.LENGTH_SHORT).show();
            }
        });

        observeCategories(token);
    }

    public void onQuickBookingClick() {
        Intent intent = new Intent(HomeActivity.this, ServicesActivity.class);
        startActivity(intent);
        Toast.makeText(this, "Переход к Быстрой записи", Toast.LENGTH_SHORT).show();
    }

    private void observeCategories(String token) {
        categoryViewModel.getCategories(token).observe(this, categories -> {
            if (categories != null) {
                updateCategoryUI(categories);
            } else {
                Toast.makeText(this, "Не удалось загрузить список услуг", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateCategoryUI(List<Category> categories) {
        categoryContainer.removeAllViews();
        int numColumns = 2;
        categoryContainer.setColumnCount(numColumns);

        for (Category category : categories) {
            addCategoryCard(category, categoryContainer);
        }
    }

    private void addCategoryCard(Category category, GridLayout container) {
        com.google.android.material.card.MaterialCardView card = new com.google.android.material.card.MaterialCardView(this);

        GridLayout.LayoutParams cardParams = new GridLayout.LayoutParams();
        cardParams.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        cardParams.width = 0;
        cardParams.height = dpToPx(160);
        cardParams.setMargins(dpToPx(10), dpToPx(10), dpToPx(10), dpToPx(10));
        card.setLayoutParams(cardParams);

        card.setRadius(dpToPx(30));
        card.setCardBackgroundColor(Color.parseColor("#FAF9FF"));
        card.setCardElevation(0);

        card.setStrokeWidth(dpToPx(1));
        card.setStrokeColor(Color.parseColor("#D1CDDE"));

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));
        card.addView(layout);

        ImageView iconView = new ImageView(this);
        iconView.setImageResource(R.drawable.ic_category_default);

        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dpToPx(50), dpToPx(50));
        iconParams.setMargins(0, 0, 0, dpToPx(12));
        iconView.setLayoutParams(iconParams);
        iconView.setColorFilter(Color.parseColor("#F6C1D4"));
        layout.addView(iconView);

        TextView nameView = new TextView(this);
        nameView.setText(category.getCategoryName());
        nameView.setTextSize(15f);
        nameView.setTextColor(Color.parseColor("#4A4446"));

        try {
            Typeface comfortaaBold = ResourcesCompat.getFont(this, R.font.comfortaa_bold);
            nameView.setTypeface(comfortaaBold);
        } catch (Exception e) {
            nameView.setTypeface(Typeface.DEFAULT_BOLD);
        }

        nameView.setGravity(Gravity.CENTER_HORIZONTAL);
        nameView.setLetterSpacing(0.02f);
        nameView.setMaxLines(2);
        layout.addView(nameView);

        card.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.96f).scaleY(0.96f).alpha(0.8f).setDuration(150).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(150).start();
                    if (event.getAction() == MotionEvent.ACTION_UP) v.performClick();
                    break;
            }
            return true;
        });

        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, ServicesActivity.class);
            intent.putExtra("id_category", category.getIdCategory());
            serviceLauncher.launch(intent);
        });

        container.addView(card);
    }
    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    private final ActivityResultLauncher<Intent> serviceLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    setResult(RESULT_OK, result.getData());
                    finish();
                }
            }
    );
}
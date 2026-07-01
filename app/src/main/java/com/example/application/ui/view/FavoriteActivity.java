package com.example.application.ui.view;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.bumptech.glide.Glide;
import com.example.application.R;
import com.example.application.data.model.Master;
import com.example.application.data.model.Service;
import com.example.application.utils.FavoriteManager;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.List;

public class FavoriteActivity extends AppCompatActivity {

    private GridLayout masterContainer;
    private LinearLayout serviceContainer;
    private FavoriteManager favManager;

    private static final String BASE_URL = "https://a24.clv-digital.tech/api/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite);

        initViews();
        setupNavigation();
        displayFavorites();
    }

    private void initViews() {
        masterContainer = findViewById(R.id.favoriteMastersContainer);
        serviceContainer = findViewById(R.id.favoriteServicesContainer);
        favManager = new FavoriteManager(this);

    }

    private void displayFavorites() {
        masterContainer.removeAllViews();
        serviceContainer.removeAllViews();

        // 1. Услуги
        List<Object> services = favManager.getAll("service");
        for (Object obj : services) {
            Service s = (Service) obj;
            // У услуг обычно нет фото в этом списке, передаем null
            addSimpleCard(serviceContainer, s.getServiceName(), s.getPrice() + " ₽", s.getIdService(), "service", null);
        }

        // 2. Мастера
        List<Object> masters = favManager.getAll("master");
        for (Object obj : masters) {
            Master m = (Master) obj;
            // ПЕРЕДАЕМ ССЫЛКУ НА ФОТО (m.getLinkImg())
            addSimpleCard(masterContainer, m.getNameMaster(), "Специалист", m.getIdMaster(), "master", m.getLinkImg());
        }
    }

    // Добавлен параметр String imageUrl
//    private void addSimpleCard(ViewGroup container, String title, String subtitle, int id, String type, String imageUrl) {
//        MaterialCardView card = new MaterialCardView(this);
//        boolean isMaster = type.equals("master");
//
//        if (container instanceof GridLayout) {
//            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
//            params.width = 0;
//            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
//            params.setMargins(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));
//            card.setLayoutParams(params);
//        } else {
//            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
//            params.setMargins(0, 0, 0, dpToPx(12));
//            card.setLayoutParams(params);
//        }
//
//        card.setRadius(dpToPx(28));
//        card.setCardElevation(0);
//        card.setStrokeWidth(dpToPx(1));
//        card.setStrokeColor(Color.parseColor("#D1CDDE"));
//
//        LinearLayout contentLayout = new LinearLayout(this);
//        contentLayout.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));
//        contentLayout.setGravity(Gravity.CENTER);
//        contentLayout.setOrientation(isMaster ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
//
//        // Иконка / Аватар
//        ShapeableImageView iconView = new ShapeableImageView(this);
//        int iconSize = isMaster ? dpToPx(70) : dpToPx(48); // Чуть увеличили для фото
//        iconView.setLayoutParams(new LinearLayout.LayoutParams(iconSize, iconSize));
//        iconView.setBackgroundColor(Color.parseColor("#FAF9FF"));
//        iconView.setShapeAppearanceModel(iconView.getShapeAppearanceModel().toBuilder()
//                .setAllCornerSizes(iconSize / 2f).build());
//
//        // ЛОГИКА ЗАГРУЗКИ ФОТО
//        if (isMaster && imageUrl != null && !imageUrl.isEmpty()) {
//            // Убираем лишние слэши и склеиваем URL
//            String cleanPath = imageUrl.startsWith("/") ? imageUrl.substring(1) : imageUrl;
//            String fullUrl = BASE_URL + cleanPath;
//
//            Glide.with(this)
//                    .load(fullUrl)
//                    .placeholder(R.drawable.ic_user_gray)
//                    .error(R.drawable.ic_user_gray)
//                    .centerCrop()
//                    .into(iconView);
//        } else {
//            // Если фото нет или это услуга
//            iconView.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
//            iconView.setImageResource(isMaster ? R.drawable.ic_user_gray : R.drawable.ic_category_default);
//            iconView.setColorFilter(Color.parseColor(isMaster ? "#F6C1D4" : "#D1CDDE"));
//        }
//        contentLayout.addView(iconView);
//
//        // Текстовый блок
//        LinearLayout textLayout = new LinearLayout(this);
//        textLayout.setOrientation(LinearLayout.VERTICAL);
//        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
//                isMaster ? -1 : 0, -2, isMaster ? 0 : 1f);
//
//        if (isMaster) {
//            textParams.setMargins(0, dpToPx(10), 0, dpToPx(8));
//            textLayout.setGravity(Gravity.CENTER);
//        } else {
//            textParams.setMarginStart(dpToPx(16));
//        }
//        textLayout.setLayoutParams(textParams);
//
//        TextView t1 = new TextView(this);
//        t1.setText(title);
//        t1.setTextColor(Color.parseColor("#4A4446"));
//        t1.setTextSize(isMaster ? 14f : 16f);
//        t1.setGravity(isMaster ? Gravity.CENTER : Gravity.START);
//        applyComfortaa(t1, true);
//
//        TextView t2 = new TextView(this);
//        t2.setText(subtitle);
//        t2.setTextColor(Color.parseColor(isMaster ? "#A5949A" : "#F6C1D4"));
//        t2.setTextSize(12f);
//        t2.setGravity(isMaster ? Gravity.CENTER : Gravity.START);
//        applyComfortaa(t2, false);
//
//        textLayout.addView(t1);
//        textLayout.addView(t2);
//        contentLayout.addView(textLayout);
//
//        // Кнопка удаления
//        ImageView deleteBtn = new ImageView(this);
//        deleteBtn.setImageResource(R.drawable.ic_close);
//        deleteBtn.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(32), dpToPx(32)));
//        deleteBtn.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));
//        deleteBtn.setColorFilter(Color.parseColor("#FFBAB1"));
//        deleteBtn.setOnClickListener(v -> {
//            favManager.removeFromFavorites(type, id);
//            displayFavorites();
//        });
//        contentLayout.addView(deleteBtn);
//
//        card.addView(contentLayout);
//        container.addView(card);
//    }
    private void addSimpleCard(ViewGroup container, String title, String subtitle, int id, String type, String imageUrl) {
        MaterialCardView card = new MaterialCardView(this);
        boolean isMaster = type.equals("master");

        // 1. Настройка размеров и отступов карточки
        if (container instanceof GridLayout) {
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));
            card.setLayoutParams(params);
        } else {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.setMargins(0, 0, 0, dpToPx(12));
            card.setLayoutParams(params);
        }

        // 2. Стилизация внешнего вида
        card.setRadius(dpToPx(28));
        card.setCardElevation(0);
        card.setStrokeWidth(dpToPx(1));
        card.setStrokeColor(Color.parseColor("#D1CDDE"));
        card.setCardBackgroundColor(Color.parseColor("#FAF9FF"));
        card.setClickable(true);
        card.setFocusable(true);

        // 3. ЛОГИКА ПЕРЕХОДА ПРИ НАЖАТИИ
        card.setOnClickListener(v -> {
            if (isMaster) {
                Intent intent = new Intent(this, MasterDetailActivity.class);
                intent.putExtra("MASTER_ID", id);
                intent.putExtra("MASTER_NAME", title);
                startActivity(intent);
            } else {
                // Для услуг можно добавить переход на ServicesActivity или детали услуги
                Toast.makeText(this, "Услуга: " + title, Toast.LENGTH_SHORT).show();
            }
        });

        // 4. Основной контейнер контента
        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));
        contentLayout.setGravity(Gravity.CENTER);
        contentLayout.setOrientation(isMaster ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);

        // 5. Иконка или Аватар мастера
        ShapeableImageView iconView = new ShapeableImageView(this);
        int iconSize = isMaster ? dpToPx(75) : dpToPx(48);
        iconView.setLayoutParams(new LinearLayout.LayoutParams(iconSize, iconSize));
        iconView.setShapeAppearanceModel(iconView.getShapeAppearanceModel().toBuilder()
                .setAllCornerSizes(iconSize / 2f).build());

        if (isMaster && imageUrl != null && !imageUrl.isEmpty()) {
            String cleanPath = imageUrl.startsWith("/") ? imageUrl.substring(1) : imageUrl;
            String fullUrl = BASE_URL + cleanPath;

            Glide.with(this)
                    .load(fullUrl)
                    .placeholder(R.drawable.ic_user_gray)
                    .error(R.drawable.ic_user_gray)
                    .centerCrop()
                    .into(iconView);
        } else {
            iconView.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
            iconView.setImageResource(isMaster ? R.drawable.ic_user_gray : R.drawable.ic_category_default);
            iconView.setColorFilter(Color.parseColor(isMaster ? "#F6C1D4" : "#D1CDDE"));
        }
        contentLayout.addView(iconView);

        // 6. Текстовый блок (Заголовок и Подзаголовок)
        LinearLayout textLayout = new LinearLayout(this);
        textLayout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                isMaster ? -1 : 0, -2, isMaster ? 0 : 1f);

        if (isMaster) {
            textParams.setMargins(0, dpToPx(10), 0, dpToPx(8));
            textLayout.setGravity(Gravity.CENTER);
        } else {
            textParams.setMarginStart(dpToPx(16));
        }
        textLayout.setLayoutParams(textParams);

        TextView t1 = new TextView(this);
        t1.setText(title);
        t1.setTextColor(Color.parseColor("#4A4446"));
        t1.setTextSize(isMaster ? 14f : 16f);
        t1.setGravity(isMaster ? Gravity.CENTER : Gravity.START);
        applyComfortaa(t1, true);

        TextView t2 = new TextView(this);
        t2.setText(subtitle);
        t2.setTextColor(Color.parseColor(isMaster ? "#A5949A" : "#F6C1D4"));
        t2.setTextSize(12f);
        t2.setGravity(isMaster ? Gravity.CENTER : Gravity.START);
        applyComfortaa(t2, false);

        textLayout.addView(t1);
        textLayout.addView(t2);
        contentLayout.addView(textLayout);

        // 7. Кнопка удаления (Крестик)
        ImageView deleteBtn = new ImageView(this);
        deleteBtn.setImageResource(R.drawable.ic_close);
        LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(dpToPx(32), dpToPx(32));
        if (isMaster) {
            deleteParams.gravity = Gravity.CENTER;
        }
        deleteBtn.setLayoutParams(deleteParams);
        deleteBtn.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));
        deleteBtn.setColorFilter(Color.parseColor("#FFBAB1"));

        // Клик по кнопке удаления не вызывает клик по всей карточке
        deleteBtn.setOnClickListener(v -> {
            favManager.removeFromFavorites(type, id);
            displayFavorites(); // Перерисовываем список
        });
        contentLayout.addView(deleteBtn);

        card.addView(contentLayout);
        container.addView(card);
    }

    private void applyComfortaa(TextView tv, boolean isBold) {
        try {
            int fontRes = isBold ? R.font.comfortaa_bold : R.font.comfortaa_semibold;
            tv.setTypeface(ResourcesCompat.getFont(this, fontRes));
        } catch (Exception e) {
            tv.setTypeface(Typeface.DEFAULT, isBold ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private void setupNavigation() {
        findViewById(R.id.homeButton).setOnClickListener(v ->
                startActivity(new Intent(this, HomeActivity.class)));
        findViewById(R.id.accountButton).setOnClickListener(v ->
                startActivity(new Intent(this, AccountActivity.class)));
        findViewById(R.id.orderButton).setOnClickListener(v ->
                startActivity(new Intent(this, AddOrderActivity.class)));
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
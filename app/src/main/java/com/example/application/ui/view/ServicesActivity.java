package com.example.application.ui.view;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.application.R;
import com.example.application.data.model.Master;
import com.example.application.data.model.Service;
import com.example.application.ui.viewmodel.ServiceViewModel;
import com.example.application.utils.EncryptedSharedPrefs;
import com.example.application.utils.FavoriteManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

public class ServicesActivity extends AppCompatActivity {

    private GridLayout servicesContainer;
    private ServiceViewModel serviceViewModel;
    private SharedPreferences sharedPreferences;
    private FavoriteManager favManager;
    private TextView totalPriceView;
    private Button nextButton;

    private double totalPrice = 0;
    private String token;
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_services);

        servicesContainer = findViewById(R.id.servicesContainer);
        totalPriceView = findViewById(R.id.totalPriceView);
        nextButton = findViewById(R.id.nextButton);
        favManager = new FavoriteManager(this);
        sharedPreferences = getSharedPreferences("OrderPrefs", MODE_PRIVATE);
        categoryId = getIntent().getIntExtra("id_category", -1);

        findViewById(R.id.backArrow).setOnClickListener(v -> finish());
        nextButton.setOnClickListener(v ->
                startActivity(new Intent(this, AddOrderActivity.class)));

        loadCartTotal();

        try {
            token = new EncryptedSharedPrefs(this).getAccessToken();
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка токена", Toast.LENGTH_SHORT).show();
            return;
        }

        serviceViewModel = new ViewModelProvider(this).get(ServiceViewModel.class);
        serviceViewModel.getServices(categoryId, token).observe(this, services -> {
            if (services != null) updateUI(services);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCartTotal(); // пересчёт если вернулись из корзины
    }

    private void updateUI(List<Service> services) {
        servicesContainer.removeAllViews();
        for (Service service : services) {
            addCard(service);
        }
    }

private void addCard(Service service) {
    MaterialCardView card = new MaterialCardView(this);

    GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
    lp.width = GridLayout.LayoutParams.MATCH_PARENT;
    lp.height = GridLayout.LayoutParams.WRAP_CONTENT;
    lp.setMargins(dpToPx(16), dpToPx(8), dpToPx(16), dpToPx(8));
    card.setLayoutParams(lp);

    card.setRadius(dpToPx(24)); // Чуть меньше радиус для маленьких карточек
    card.setCardBackgroundColor(Color.parseColor("#FAF9FF"));

    card.setRadius(dpToPx(30));
    card.setCardBackgroundColor(Color.parseColor("#FAF9FF"));
    card.setCardElevation(0);
    card.setStrokeWidth(dpToPx(1));
    card.setStrokeColor(Color.parseColor("#D1CDDE"));

    // Основной контейнер — RelativeLayout, чтобы удобно разместить сердечко в углу
    android.widget.RelativeLayout frame = new android.widget.RelativeLayout(this);

    LinearLayout root = new LinearLayout(this);
    root.setPadding(dpToPx(20), dpToPx(20), dpToPx(20), dpToPx(20));
    root.setOrientation(LinearLayout.VERTICAL);

    // 🔹 Кнопка Избранное (Сердечко)
    ImageView favBtn = new ImageView(this);
    boolean isFav = favManager.isFavorite("service", service.getIdService());
    favBtn.setImageResource(isFav ? R.drawable.ic_favorite_pink : R.drawable.ic_favorite_gray);
    favBtn.setColorFilter(Color.parseColor(isFav ? "#F6C1D4" : "#D1CDDE"));

    android.widget.RelativeLayout.LayoutParams favParams = new android.widget.RelativeLayout.LayoutParams(dpToPx(40), dpToPx(40));
    favParams.addRule(android.widget.RelativeLayout.ALIGN_PARENT_TOP);
    favParams.addRule(android.widget.RelativeLayout.ALIGN_PARENT_END);
    favParams.setMargins(0, dpToPx(10), dpToPx(10), 0);
    favBtn.setLayoutParams(favParams);
    favBtn.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));

    favBtn.setOnClickListener(v -> {
        int sId = service.getIdService();
        boolean nowFav = favManager.isFavorite("service", sId);

        if (nowFav) {
            favManager.removeFromFavorites("service", sId);
            favBtn.setImageResource(R.drawable.ic_favorite_gray);
            favBtn.setColorFilter(Color.parseColor("#D1CDDE"));
        } else {
            // ПЕРЕДАЕМ ТРИ АРГУМЕНТА: тип, id, сам объект
            favManager.addFavorite("service", sId, service);

            favBtn.setImageResource(R.drawable.ic_favorite_pink);
            favBtn.setColorFilter(Color.parseColor("#F6C1D4"));
        }
    });

    // 🔹 Название услуги
    TextView name = new TextView(this);
    name.setText(service.getServiceName());
    name.setTextSize(17f);
    name.setTextColor(Color.parseColor("#4A4446"));
    name.setPadding(0, 0, dpToPx(30), 0); // Отступ справа, чтобы не перекрывать сердечко
    try {
        name.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
    } catch (Exception e) {}
    root.addView(name);

    // 🔹 Цена
    TextView price = new TextView(this);
    price.setText(service.getPrice() + " ₽");
    price.setTextSize(15f);
    price.setTextColor(Color.parseColor("#F6C1D4"));
    price.setPadding(0, dpToPx(4), 0, dpToPx(8));
    try {
        price.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
    } catch (Exception e) {}
    root.addView(price);

    // 🔹 Описание
    if (service.getDescription() != null && !service.getDescription().isEmpty()) {
        TextView description = new TextView(this);
        description.setText(service.getDescription());
        description.setTextSize(13f);
        description.setTextColor(Color.GRAY);
        description.setPadding(0, 0, 0, dpToPx(12));
        try {
            description.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_semibold));
        } catch (Exception e) {}
        root.addView(description);
    }

    // 🔹 Чипы мастеров
    if (service.getMasters() != null && !service.getMasters().isEmpty()) {
        ChipGroup chipGroup = new ChipGroup(this);
        chipGroup.setChipSpacingHorizontal(dpToPx(8));
        chipGroup.setPadding(0, 0, 0, dpToPx(12));

        for (Master master : service.getMasters()) {
            Chip chip = new Chip(this);
            chip.setText(master.getNameMaster());
            chip.setTextSize(11f);
            chip.setTextColor(Color.WHITE);
            chip.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#F6C1D4")));
            chip.setChipCornerRadius(dpToPx(20));
            chip.setChipStrokeWidth(0f);
            try {
                chip.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_semibold));
            } catch (Exception e) {}
            chip.setOnClickListener(v -> {
                Intent intent = new Intent(this, MasterDetailActivity.class);
                intent.putExtra("MASTER_ID", master.getIdMaster());
                startActivity(intent);
            });
            chipGroup.addView(chip);
        }
        root.addView(chipGroup);
    }

    // 🔹 Кнопка добавления
    LinearLayout buttonContainer = new LinearLayout(this);
    buttonContainer.setGravity(Gravity.END);
    MaterialButton addButton = new MaterialButton(this);
    addButton.setText("Добавить");
    addButton.setAllCaps(false);
    addButton.setCornerRadius(dpToPx(20));
    addButton.setBackgroundColor(Color.parseColor("#F6C1D4"));
    addButton.setTextColor(Color.WHITE);
    try {
        addButton.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
    } catch (Exception e) {}
    addButton.setOnClickListener(v -> addToCart(service));
    buttonContainer.addView(addButton);
    root.addView(buttonContainer);

    // Собираем слои
    frame.addView(root);
    frame.addView(favBtn);
    card.addView(frame);

    // Эффект нажатия
    card.setOnTouchListener((v, event) -> {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                v.animate().scaleX(0.98f).scaleY(0.98f).alpha(0.9f).setDuration(150).start();
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                v.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(150).start();
                if (event.getAction() == MotionEvent.ACTION_UP) v.performClick();
                break;
        }
        return true;
    });

    servicesContainer.addView(card);
}

    // Вспомогательный метод, если его нет в этом классе
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private void addToCart(Service service) {
        try {
            // Читаем текущую корзину
            String json = sharedPreferences.getString("selectedServices", "[]");
            JSONArray array = new JSONArray(json);

            // Создаем объект новой услуги
            JSONObject obj = new JSONObject();
            obj.put("id_service", service.getIdService());
            obj.put("service_name", service.getServiceName());
            obj.put("price", service.getPrice());

            // Сохраняем доступных мастеров для этой услуги, чтобы выбрать их позже
            JSONArray mastersArray = new JSONArray();
            if (service.getMasters() != null) {
                for (Master m : service.getMasters()) {
                    JSONObject masterObj = new JSONObject();
                    masterObj.put("id_master", m.getIdMaster());
                    masterObj.put("name", m.getNameMaster());
                    mastersArray.put(masterObj);
                }
            }
            obj.put("available_masters", mastersArray);

            // ВАЖНО: Добавляем объект в массив!
            array.put(obj);

            // Сохраняем обновленный массив
            sharedPreferences.edit()
                    .putString("selectedServices", array.toString())
                    .apply();

            // Обновляем плашку с ценой
            loadCartTotal();
            Toast.makeText(this, "Услуга добавлена", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка при добавлении", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadCartTotal() {
        try {
            String json = sharedPreferences.getString("selectedServices", "[]");
            JSONArray array = new JSONArray(json);

            totalPrice = 0;
            for (int i = 0; i < array.length(); i++) {
                totalPrice += array.getJSONObject(i).getDouble("price");
            }

            totalPriceView.setText("Итого: " + totalPrice + " ₽");
            nextButton.setVisibility(totalPrice > 0 ? View.VISIBLE : View.GONE);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

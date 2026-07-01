package com.example.application.ui.view;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import com.example.application.R;
import com.example.application.data.model.Service;
import com.example.application.data.repository.OrderRepository;
import com.example.application.network.ApiClient;
import com.example.application.utils.EncryptedSharedPrefs;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddOrderActivity extends AppCompatActivity {

    // UI Элементы корзины
    private LinearLayout selectedServicesContainer;
    private TextView totalPriceView;
    private SharedPreferences sharedPreferences;

    // UI Элементы календаря и времени
    private EditText dateInput;
    private LinearLayout timeSlotsContainer;
    private TextView timeSlotsTitle;
    private Button bookButton;

    // Данные услуг
    private List<Service> services = new ArrayList<>();
    private List<String> selectedMasters = new ArrayList<>();
    private List<Integer> selectedMasterIds = new ArrayList<>();
    private List<List<String>> availableMasters = new ArrayList<>();

    // Данные времени
    private String selectedTimeSlot = "";
    private Calendar calendar = Calendar.getInstance();
    private OrderRepository ordersRepository;
    private List<String> bookedTimeSlots = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_order);

        ordersRepository = new OrderRepository(ApiClient.getInstance());

        initViews();

        findViewById(R.id.clearServicesButton).setOnClickListener(v -> clearCart());
        bookButton.setOnClickListener(v -> submitOrder());

        TextView homeButton = findViewById(R.id.homeButton);
        homeButton.setOnClickListener(v -> {
            Intent intent = new Intent(AddOrderActivity.this, HomeActivity.class);
            startActivity(intent);
        });

        TextView accountButton = findViewById(R.id.accountButton);
        accountButton.setOnClickListener(v -> {
            Intent intent = new Intent(AddOrderActivity.this, AccountActivity.class);
            startActivity(intent);
        });

        TextView garageButton = findViewById(R.id.favButton);
        garageButton.setOnClickListener(v -> {
            Intent intent = new Intent(AddOrderActivity.this, FavoriteActivity.class);
            startActivity(intent);
        });

        TextView orderButton = findViewById(R.id.orderButton);
        orderButton.setOnClickListener(v -> {
            Intent intent = new Intent(AddOrderActivity.this, AddOrderActivity.class);
            startActivity(intent);
        });

        setupDateTimePickers();
        loadCart();
    }

    private void initViews() {
        selectedServicesContainer = findViewById(R.id.selectedServicesContainer);
        totalPriceView = findViewById(R.id.totalPriceView);
        dateInput = findViewById(R.id.dateInput);
        timeSlotsContainer = findViewById(R.id.timeSlotsContainer);
        timeSlotsTitle = findViewById(R.id.timeSlotsTitle);
        bookButton = findViewById(R.id.bookButton);
        sharedPreferences = getSharedPreferences("OrderPrefs", MODE_PRIVATE);
    }

    // ========================= ЛОГИКА КАЛЕНДАРЯ И СЛОТОВ =========================

    private void setupDateTimePickers() {
        dateInput.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, day) -> {
                calendar.set(year, month, day);
                updateDateInput();
                loadBookedTimeSlotsForDate(calendar);
            },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH));

            // Нельзя записываться на прошедшие даты
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
            datePickerDialog.show();
        });
    }

    private void updateDateInput() {
        String date = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(calendar.getTime());
        dateInput.setText(date);
    }

    private void loadBookedTimeSlotsForDate(Calendar date) {
        String formattedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date.getTime());

        try {
            EncryptedSharedPrefs encryptedPrefs = new EncryptedSharedPrefs(this);
            String token = encryptedPrefs.getAccessToken();

            ordersRepository.getBookedTimeSlots(token, formattedDate, new OrderRepository.BookedTimeSlotsCallback() {
                @Override
                public void onSuccess(List<String> slots) {
                    runOnUiThread(() -> {
                        bookedTimeSlots = slots;
                        generateTimeSlots(bookedTimeSlots);
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        Toast.makeText(AddOrderActivity.this, "Ошибка загрузки времени", Toast.LENGTH_SHORT).show();
                        generateTimeSlots(new ArrayList<>()); // Показываем пустые слоты в случае ошибки
                    });
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void generateTimeSlots(List<String> bookedSlots) {
        timeSlotsContainer.removeAllViews();
        timeSlotsContainer.setVisibility(View.VISIBLE);
        timeSlotsTitle.setVisibility(View.VISIBLE);
        selectedTimeSlot = "";

        SimpleDateFormat serverFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
        SimpleDateFormat displayFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

        Calendar slotCalendar = (Calendar) calendar.clone();
        LinearLayout currentRow = null;

        // Генерация с 09:00 до 20:00 с шагом 30 минут
        for (int hour = 9; hour < 20; hour++) {
            for (int minute = 0; minute < 60; minute += 30) {
                slotCalendar.set(Calendar.HOUR_OF_DAY, hour);
                slotCalendar.set(Calendar.MINUTE, minute);
                slotCalendar.set(Calendar.SECOND, 0);

                String serverTime = serverFormat.format(slotCalendar.getTime());
                String displayTime = displayFormat.format(slotCalendar.getTime());

                // Создаем строку (по 2 кнопки в ряд)
                if (currentRow == null || currentRow.getChildCount() >= 2) {
                    currentRow = new LinearLayout(this);
                    currentRow.setOrientation(LinearLayout.HORIZONTAL);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                    lp.setMargins(0, 0, 0, 16);
                    currentRow.setLayoutParams(lp);
                    timeSlotsContainer.addView(currentRow);
                }

                Button btn = new Button(this);
                btn.setText(displayTime);
                btn.setTag(serverTime);

                boolean isBooked = bookedSlots.contains(serverTime);
                styleSlotButton(btn, isBooked);

                if (!isBooked) {
                    btn.setOnClickListener(v -> handleTimeSlotSelection(v));
                }

                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dpToPx(48), 1.0f);
                p.setMargins(dpToPx(8), 0, dpToPx(8), 0);
                btn.setLayoutParams(p);
                currentRow.addView(btn);
            }
        }
    }

    private void styleSlotButton(Button btn, boolean isBooked) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(24f);

        if (isBooked) {
            shape.setColor(Color.parseColor("#E4E2F3")); // Полупрозрачный для занятых
            btn.setTextColor(Color.parseColor("#F6C1D4"));
            btn.setEnabled(false);
        } else {
            shape.setColor(Color.parseColor("#F6C1D4")); // Синий для свободных
            btn.setTextColor(Color.WHITE);
            btn.setEnabled(true);
        }
        btn.setBackground(shape);
        btn.setAllCaps(false);
        btn.setTypeface(null, Typeface.BOLD);
    }

    private void handleTimeSlotSelection(View selectedView) {
        // Сброс стиля всех кнопок во всех строках
        for (int i = 0; i < timeSlotsContainer.getChildCount(); i++) {
            LinearLayout row = (LinearLayout) timeSlotsContainer.getChildAt(i);
            for (int j = 0; j < row.getChildCount(); j++) {
                Button b = (Button) row.getChildAt(j);
                if (b.isEnabled()) styleSlotButton(b, false);
            }
        }

        // Подсветка выбранного
        selectedTimeSlot = (String) selectedView.getTag();
        GradientDrawable selectedShape = new GradientDrawable();
        selectedShape.setShape(GradientDrawable.RECTANGLE);
        selectedShape.setCornerRadius(24f);
        selectedShape.setColor(Color.parseColor("#ed91b3")); // Темно-синий
        selectedView.setBackground(selectedShape);
    }

    // ========================= ЛОГИКА КОРЗИНЫ (УСЛУГИ) =========================

    private void loadCart() {
        services.clear();
        selectedMasters.clear();
        selectedMasterIds.clear();
        availableMasters.clear();
        // Мы будем хранить список ID мастеров параллельно списку имен
        List<List<Integer>> availableMasterIdsList = new ArrayList<>();

        try {
            String json = sharedPreferences.getString("selectedServices", "[]");
            JSONArray array = new JSONArray(json);

            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);

                services.add(new Service(
                        obj.getInt("id_service"),
                        obj.getString("service_name"),
                        "",
                        obj.getDouble("price"),
                        0,
                        null
                ));

                List<String> masterNames = new ArrayList<>();
                List<Integer> masterIds = new ArrayList<>();
                JSONArray mastersArray = obj.optJSONArray("available_masters");

                if (mastersArray != null) {
                    for (int j = 0; j < mastersArray.length(); j++) {
                        JSONObject mObj = mastersArray.getJSONObject(j);
                        masterNames.add(mObj.getString("name"));
                        masterIds.add(mObj.getInt("id_master"));
                    }
                }

                availableMasters.add(masterNames);
                // Создаем временное хранилище ID для диалога (через тег или доп. список)
                selectedMasters.add("Мастер по умолчанию");
                selectedMasterIds.add(null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        refreshUI();
    }

    private void refreshUI() {
        selectedServicesContainer.removeAllViews();
        double total = 0;
        for (int i = 0; i < services.size(); i++) {
            total += services.get(i).getPrice();
            addCard(i);
        }
        totalPriceView.setText("Итого: " + total + " ₽");
    }

private void addCard(int index) {
    if (index >= services.size()) return;
    Service service = services.get(index);

    MaterialCardView card = new MaterialCardView(this);
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
    lp.setMargins(dpToPx(16), dpToPx(8), dpToPx(16), dpToPx(8));
    card.setLayoutParams(lp);

    card.setRadius(dpToPx(28));
    card.setCardBackgroundColor(Color.parseColor("#FAF9FF"));
    card.setCardElevation(0);
    card.setStrokeWidth(dpToPx(1));
    card.setStrokeColor(Color.parseColor("#D1CDDE"));

    // Корень
    LinearLayout root = new LinearLayout(this);
    root.setOrientation(LinearLayout.HORIZONTAL);
    root.setPadding(dpToPx(20), dpToPx(20), dpToPx(20), dpToPx(20));
    root.setGravity(Gravity.CENTER_VERTICAL);

    // Левая часть (Инфо)
    LinearLayout infoLayout = new LinearLayout(this);
    infoLayout.setOrientation(LinearLayout.VERTICAL);
    infoLayout.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

    // Название услуги
    TextView nameTV = new TextView(this);
    nameTV.setText(service.getServiceName());
    nameTV.setTextSize(16f);
    nameTV.setTextColor(Color.parseColor("#4A4446"));
    try {
        nameTV.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
    } catch (Exception e) {}
    infoLayout.addView(nameTV);

    // Цена
    TextView priceTV = new TextView(this);
    priceTV.setText(service.getPrice() + " ₽");
    priceTV.setTextSize(14f);
    priceTV.setTextColor(Color.parseColor("#F6C1D4"));
    priceTV.setPadding(0, dpToPx(2), 0, dpToPx(6));
    try {
        priceTV.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
    } catch (Exception e) {}
    infoLayout.addView(priceTV);

    // Выбранный мастер (кликабельная область)
    LinearLayout masterSelector = new LinearLayout(this);
    masterSelector.setOrientation(LinearLayout.HORIZONTAL);
    masterSelector.setGravity(Gravity.CENTER_VERTICAL);
    masterSelector.setOnClickListener(v -> showMasterDialog(index));

    TextView masterTV = new TextView(this);
    masterTV.setText("Мастер: " + selectedMasters.get(index));
    masterTV.setTextSize(12f);
    masterTV.setTextColor(Color.parseColor("#7B7687"));
    try {
        masterTV.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_semibold));
    } catch (Exception e) {}

    ImageView editIcon = new ImageView(this);
    editIcon.setImageResource(R.drawable.ic_edit); // замени на свою иконку карандаша
    editIcon.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(14), dpToPx(14)));
    editIcon.setPadding(dpToPx(4), 0, 0, 0);
    editIcon.setColorFilter(Color.parseColor("#7B7687"));

    masterSelector.addView(masterTV);
    masterSelector.addView(editIcon);
    infoLayout.addView(masterSelector);

    root.addView(infoLayout);

    // Кнопка удаления (Крестик)
    ImageView deleteBtn = new ImageView(this);
    deleteBtn.setImageResource(R.drawable.ic_close);
    deleteBtn.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(36), dpToPx(36)));
    deleteBtn.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));
    deleteBtn.setColorFilter(Color.parseColor("#FFBAB1")); // Нежно-красный
    deleteBtn.setOnClickListener(v -> removeService(index));
    root.addView(deleteBtn);

    card.addView(root);
    selectedServicesContainer.addView(card);
}
    private void showMasterDialog(int index) {
        if (index >= availableMasters.size()) return;

        // Получаем данные из SharedPreferences заново для этого индекса, чтобы вытащить ID
        try {
            String json = sharedPreferences.getString("selectedServices", "[]");
            JSONArray array = new JSONArray(json);
            JSONObject serviceObj = array.getJSONObject(index);
            JSONArray mArray = serviceObj.getJSONArray("available_masters");

            List<String> displayNames = new ArrayList<>();
            List<Integer> ids = new ArrayList<>();

            displayNames.add("Любой мастер");
            ids.add(null);

            for (int i = 0; i < mArray.length(); i++) {
                displayNames.add(mArray.getJSONObject(i).getString("name"));
                ids.add(mArray.getJSONObject(i).getInt("id_master"));
            }

            String[] items = displayNames.toArray(new String[0]);

            new AlertDialog.Builder(this)
                    .setTitle("Выберите мастера")
                    .setItems(items, (dialog, which) -> {
                        selectedMasters.set(index, displayNames.get(which));
                        selectedMasterIds.set(index, ids.get(which)); // Теперь тут реальный ID из БД
                        refreshUI();
                    })
                    .show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void removeService(int index) {
        services.remove(index);
        selectedMasters.remove(index);
        selectedMasterIds.remove(index);
        availableMasters.remove(index);
        updatePrefs();
        refreshUI();
    }

    private void updatePrefs() {
        try {
            JSONArray array = new JSONArray();
            for (int i = 0; i < services.size(); i++) {
                JSONObject obj = new JSONObject();
                Service s = services.get(i);
                obj.put("id_service", s.getIdService());
                obj.put("service_name", s.getServiceName());
                obj.put("price", s.getPrice());
                JSONArray mastersArray = new JSONArray();
                for (String m : availableMasters.get(i)) mastersArray.put(m);
                obj.put("available_masters", mastersArray);
                array.put(obj);
            }
            sharedPreferences.edit().putString("selectedServices", array.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void clearCart() {
        sharedPreferences.edit().remove("selectedServices").apply();
        loadCart();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void submitOrder() {
        if (services.isEmpty()) {
            Toast.makeText(this, "Корзина пуста", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedTimeSlot.isEmpty()) {
            Toast.makeText(this, "Выберите время", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            EncryptedSharedPrefs encryptedPrefs = new EncryptedSharedPrefs(this);
            String token = encryptedPrefs.getAccessToken();

            // 1. Подготовка данных по формату бэкенда
            JSONObject orderJson = new JSONObject();

            // Ключи должны строго совпадать с const { order_date, order_time, total_price, services } = req.body;
            orderJson.put("order_date", new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.getTime()));
            orderJson.put("order_time", selectedTimeSlot);

            double total = 0;
            JSONArray servicesArray = new JSONArray();
            for (int i = 0; i < services.size(); i++) {
                Service s = services.get(i);
                JSONObject sObj = new JSONObject();
                sObj.put("id_service", s.getIdService());
                sObj.put("price", s.getPrice());

                // Мастер (если есть)
                Integer masterId = selectedMasterIds.get(i);
                sObj.put("id_master", masterId == null ? JSONObject.NULL : masterId);

                servicesArray.put(sObj);
                total += s.getPrice();
            }

            orderJson.put("total_price", total);
            orderJson.put("services", servicesArray);

            bookButton.setEnabled(false);
            bookButton.setText("Отправка...");

            // 2. Вызов API
            ApiClient.getInstance().createOrder(token, orderJson, new okhttp3.Callback() {
                @Override
                public void onFailure(okhttp3.Call call, IOException e) {
                    runOnUiThread(() -> {
                        bookButton.setEnabled(true);
                        bookButton.setText("Записаться");
                        Toast.makeText(AddOrderActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
                    });
                }

                @Override
                public void onResponse(okhttp3.Call call, okhttp3.Response response) throws IOException {
                    final String responseData = response.body().string();
                    runOnUiThread(() -> {
                        if (response.isSuccessful()) {
                            Toast.makeText(AddOrderActivity.this, "Заказ успешно создан!", Toast.LENGTH_LONG).show();
                            clearCart();
                            finish();
                        } else {
                            bookButton.setEnabled(true);
                            bookButton.setText("Записаться");
                            // Выводим ошибку от бэкенда (например, "Время уже занято")
                            try {
                                JSONObject errObj = new JSONObject(responseData);
                                Toast.makeText(AddOrderActivity.this, errObj.optString("message", "Ошибка сервера"), Toast.LENGTH_LONG).show();
                            } catch (Exception e) {
                                Toast.makeText(AddOrderActivity.this, "Ошибка: " + response.code(), Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
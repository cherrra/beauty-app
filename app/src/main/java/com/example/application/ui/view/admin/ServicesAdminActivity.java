package com.example.application.ui.view.admin;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.application.R;
import com.example.application.data.model.Master;
import com.example.application.data.model.Service;
import com.example.application.ui.viewmodel.ServiceViewModel;
import com.example.application.utils.EncryptedSharedPrefs;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class ServicesAdminActivity extends AppCompatActivity {
    private LinearLayout servicesContainer; // Используем вертикальный LinearLayout для списка
    private ServiceViewModel serviceViewModel;
    private String token;
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_services_admin);

        categoryId = getIntent().getIntExtra("id_category", -1);
        servicesContainer = findViewById(R.id.servicesContainer);

        try {
            token = new EncryptedSharedPrefs(this).getAccessToken();
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка авторизации", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        serviceViewModel = new ViewModelProvider(this).get(ServiceViewModel.class);

        findViewById(R.id.backArrow).setOnClickListener(v -> finish());
        findViewById(R.id.addServiceButton).setOnClickListener(v -> showServiceDialog(null));

        if (categoryId != -1) {
            observeServices();
        }
    }

    private void observeServices() {
        serviceViewModel.getServices(categoryId, token).observe(this, services -> {
            servicesContainer.removeAllViews();
            if (services != null) {
                for (Service service : services) {
                    addServiceCard(service);
                }
            }
        });
    }

    private void addServiceCard(Service service) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(dpToPx(16), dpToPx(8), dpToPx(16), dpToPx(8));
        card.setLayoutParams(params);
        card.setRadius(dpToPx(24));
        card.setCardBackgroundColor(Color.parseColor("#FAF9FF"));
        card.setCardElevation(0);
        card.setStrokeWidth(dpToPx(1));
        card.setStrokeColor(Color.parseColor("#E6E1EE"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setPadding(dpToPx(18), dpToPx(18), dpToPx(18), dpToPx(18));
        root.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(root);

        // Левая часть: Инфо
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

        TextView name = new TextView(this);
        name.setText(service.getServiceName());
        name.setTextSize(16f);
        name.setTextColor(Color.parseColor("#4A4446"));
        name.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
        left.addView(name);

        if (service.getDescription() != null && !service.getDescription().isEmpty()) {
            TextView desc = new TextView(this);
            desc.setText(service.getDescription());
            desc.setTextSize(12f);
            desc.setTextColor(Color.parseColor("#7B7687"));
            desc.setPadding(0, dpToPx(4), 0, dpToPx(8));
            left.addView(desc);
        }

        // Чипы мастеров
        if (service.getMasters() != null && !service.getMasters().isEmpty()) {
            LinearLayout mastersLayout = new LinearLayout(this);
            mastersLayout.setOrientation(LinearLayout.HORIZONTAL);

            // Теперь мы идем по списку объектов Master, а не по строке
            for (Master master : service.getMasters()) {
                TextView chip = new TextView(this);
                chip.setText(master.getNameMaster()); // Берем имя из объекта
                chip.setTextSize(10f);
                chip.setTextColor(Color.parseColor("#F6C1D4"));
                chip.setPadding(dpToPx(8), dpToPx(3), dpToPx(8), dpToPx(3));

                GradientDrawable bg = new GradientDrawable();
                bg.setColor(Color.WHITE);
                bg.setCornerRadius(dpToPx(10));
                chip.setBackground(bg);

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
                lp.rightMargin = dpToPx(6);
                mastersLayout.addView(chip, lp);
            }
            left.addView(mastersLayout);
        }
        root.addView(left);

        // Правая часть: Цена и Управление
        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.END);

        TextView price = new TextView(this);
        price.setText(String.format("%.0f ₽", service.getPrice()));
        price.setTextSize(15f);
        price.setTextColor(Color.parseColor("#F6C1D4"));
        price.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
        right.addView(price);

        // Кнопка Редактировать
        MaterialButton editBtn = new MaterialButton(this, null, com.google.android.material.R.attr.materialIconButtonStyle);
        editBtn.setIconResource(R.drawable.ic_edit); // замените на ваш ресурс
        editBtn.setIconTint(ColorStateList.valueOf(Color.parseColor("#F6C1D4")));
        editBtn.setOnClickListener(v -> showServiceDialog(service));

        // Кнопка Удалить
        MaterialButton deleteBtn = new MaterialButton(this, null, com.google.android.material.R.attr.materialIconButtonStyle);
        deleteBtn.setIconResource(R.drawable.ic_close); // замените на ваш ресурс
        deleteBtn.setIconTint(ColorStateList.valueOf(Color.parseColor("#FFBAB1")));
        deleteBtn.setOnClickListener(v -> confirmDelete(service));

        LinearLayout actions = new LinearLayout(this);
        actions.addView(editBtn);
        actions.addView(deleteBtn);
        right.addView(actions);

        root.addView(right);
        servicesContainer.addView(card);
    }

    private void showServiceDialog(Service service) {
        View view = getLayoutInflater().inflate(R.layout.dialog_edit_service, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextInputEditText nameIn = view.findViewById(R.id.serviceNameInput);
        TextInputEditText priceIn = view.findViewById(R.id.servicePriceInput);
        TextInputEditText descIn = view.findViewById(R.id.serviceDescriptionInput);
        LinearLayout mastersCheckContainer = view.findViewById(R.id.mastersSelectionContainer);

        if (service != null) {
            nameIn.setText(service.getServiceName());
            priceIn.setText(String.valueOf(service.getPrice()));
            descIn.setText(service.getDescription());
        }

        // Загрузка мастеров с чекбоксами
        Set<Integer> selectedMasterIds = new HashSet<>();
// Внутри showServiceDialog
        serviceViewModel.getAllMastersList(token).observe(this, masters -> {
            mastersCheckContainer.removeAllViews();
            for (Master m : masters) {
                CheckBox cb = new CheckBox(this);
                cb.setText(m.getNameMaster());
                cb.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa));

                // Проверяем, привязан ли мастер, сравнивая ID
                if (service != null && service.getMasters() != null) {
                    for (Master attachedMaster : service.getMasters()) {
                        if (attachedMaster.getIdMaster() == m.getIdMaster()) {
                            cb.setChecked(true);
                            selectedMasterIds.add(m.getIdMaster());
                            break;
                        }
                    }
                }

                cb.setOnCheckedChangeListener((v, isChecked) -> {
                    if (isChecked) selectedMasterIds.add(m.getIdMaster());
                    else selectedMasterIds.remove(m.getIdMaster());
                });
                mastersCheckContainer.addView(cb);
            }
        });

        view.findViewById(R.id.saveButton).setOnClickListener(v -> {
            saveService(service, nameIn.getText().toString(), priceIn.getText().toString(),
                    descIn.getText().toString(), selectedMasterIds);
            dialog.dismiss();
        });

        view.findViewById(R.id.cancelButton).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void saveService(Service service, String name, String price, String desc, Set<Integer> masterIds) {
        try {
            JSONObject data = new JSONObject();
            data.put("service_name", name);
            data.put("price", Double.parseDouble(price));
            data.put("description", desc);
            data.put("id_category", categoryId);

            Callback actionCallback = new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {}

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (response.isSuccessful()) {
                        // После создания/обновления услуги привязываем мастеров
                        // В реальном приложении лучше передавать массив ID сразу в запросе создания
                        runOnUiThread(() -> {
                            observeServices();
                            Toast.makeText(ServicesAdminActivity.this, "Успешно", Toast.LENGTH_SHORT).show();
                        });
                    }
                }
            };

            if (service == null) {
                serviceViewModel.addService(data, token, actionCallback);
            } else {
                serviceViewModel.updateService(service.getIdService(), data, token, actionCallback);
            }

            // Логика привязки мастеров (через ваш API assign-service)
            for (Integer mId : masterIds) {
                serviceViewModel.assignMasterToService(mId, service != null ? service.getIdService() : 0, token);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void confirmDelete(Service service) {
        new AlertDialog.Builder(this)
                .setTitle("Удаление")
                .setMessage("Удалить услугу " + service.getServiceName() + "?")
                .setPositiveButton("Да", (d, w) -> {
                    serviceViewModel.deleteService(service.getIdService(), token, new Callback() {
                        @Override public void onFailure(Call call, IOException e) {}
                        @Override public void onResponse(Call call, Response response) {
                            runOnUiThread(() -> observeServices());
                        }
                    });
                })
                .setNegativeButton("Нет", null)
                .show();
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
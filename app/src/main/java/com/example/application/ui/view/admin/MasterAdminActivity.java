package com.example.application.ui.view.admin;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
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
import com.example.application.data.model.Master;
import com.example.application.ui.viewmodel.MasterViewModel;
import com.example.application.utils.EncryptedSharedPrefs;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class MasterAdminActivity extends AppCompatActivity {
    private LinearLayout mastersContainer;
    private MasterViewModel viewModel;
    private String token;

    // Поля для работы с изображением
    private Uri selectedImageUri;
    private ImageView currentDialogImageView;
    private static final int PICK_IMAGE_REQUEST = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_master_admin);

        mastersContainer = findViewById(R.id.mastersContainer);

        // Навигация
        findViewById(R.id.backButton).setOnClickListener(v -> onBackPressed());
        findViewById(R.id.homeButton).setOnClickListener(v -> startActivity(new Intent(this, HomeAdminActivity.class)));
        findViewById(R.id.usersButton).setOnClickListener(v -> startActivity(new Intent(this, MasterAdminActivity.class)));
        findViewById(R.id.orderButton).setOnClickListener(v -> startActivity(new Intent(this, OrdersAdminActivity.class)));
        findViewById(R.id.usersAdminButton).setOnClickListener(v -> startActivity(new Intent(this, UsersAdminActivity.class)));

        // Кнопка добавления
        findViewById(R.id.addMasterButton).setOnClickListener(v -> showEditDialog(null));

        viewModel = new ViewModelProvider(this).get(MasterViewModel.class);

        try {
            token = new EncryptedSharedPrefs(this).getAccessToken();
            if (token != null) {
                viewModel.getMasters().observe(this, this::displayMasters);
                viewModel.loadAllMasters(token);
            }
        } catch (Exception e) {
            Log.e("MasterAdmin", "Error initializing", e);
        }
    }

    private void displayMasters(List<Master> masters) {
        mastersContainer.removeAllViews();
        for (Master m : masters) {
            addMasterCard(m);
        }
    }

private void addMasterCard(Master master) {
    final MaterialCardView card = new MaterialCardView(this);
    LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
    cardParams.setMargins(0, 0, 0, 32);
    card.setLayoutParams(cardParams);
    card.setRadius(dpToPx(28));
    card.setCardBackgroundColor(Color.parseColor("#FAF9FF"));
    card.setStrokeWidth(0);
    card.setClickable(true);
    card.setFocusable(true);

    // Нажатие на карточку открывает инфо-диалог
    card.setOnClickListener(v -> showMasterInfoDialog(master));

    LinearLayout innerLayout = new LinearLayout(this);
    innerLayout.setPadding(dpToPx(20), dpToPx(24), dpToPx(20), dpToPx(24)); // Чуть больше паддинги для красоты
    innerLayout.setGravity(Gravity.CENTER_VERTICAL);

    LinearLayout infoLayout = new LinearLayout(this);
    infoLayout.setOrientation(LinearLayout.VERTICAL);
    infoLayout.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));

    TextView nameView = new TextView(this);
    nameView.setText(master.getNameMaster());
    nameView.setTextSize(17f); // Немного крупнее, так как описание убрали
    nameView.setTextColor(Color.parseColor("#4A4446"));
    nameView.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));

    // BioView удален отсюда

    infoLayout.addView(nameView);

    ImageButton editBtn = new ImageButton(this);
    editBtn.setImageResource(R.drawable.ic_edit);
    editBtn.setBackgroundColor(Color.TRANSPARENT);
    editBtn.setColorFilter(Color.parseColor("#F6C1D4"));
    editBtn.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
    editBtn.setOnClickListener(v -> showEditDialog(master));

    ImageButton deleteBtn = new ImageButton(this);
    deleteBtn.setImageResource(R.drawable.ic_close);
    deleteBtn.setBackgroundColor(Color.TRANSPARENT);
    deleteBtn.setColorFilter(Color.parseColor("#FFBAB1"));
    deleteBtn.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
    deleteBtn.setOnClickListener(v -> showDeleteConfirm(master));

    innerLayout.addView(infoLayout);
    innerLayout.addView(editBtn);
    innerLayout.addView(deleteBtn);
    card.addView(innerLayout);
    mastersContainer.addView(card);
}

    private void showMasterInfoDialog(Master master) {
        // Используем LayoutInflater для создания View диалога
        // Предполагаем, что у вас есть разметка dialog_master_info (создадим ее ниже)
        View infoView = getLayoutInflater().inflate(R.layout.dialog_master_info, null);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(infoView)
                .create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        ImageView portrait = infoView.findViewById(R.id.masterPortraitInfo);
        TextView name = infoView.findViewById(R.id.masterNameInfo);
        TextView bio = infoView.findViewById(R.id.masterBioInfo);
        Button closeBtn = infoView.findViewById(R.id.closeInfoButton);

        name.setText(master.getNameMaster());
        bio.setText(master.getBio());

        // Загрузка фото через Glide (как в MasterDetailActivity)
        String BASE_URL = "http://10.0.2.2:5000/";
        if (master.getLinkImg() != null && !master.getLinkImg().isEmpty()) {
            String cleanPath = master.getLinkImg().startsWith("/")
                    ? master.getLinkImg().substring(1) : master.getLinkImg();

            Glide.with(this)
                    .load(BASE_URL + cleanPath)
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_placeholder)
                    .centerCrop()
                    .into(portrait);
        }

        closeBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
    private void showEditDialog(Master master) {
        selectedImageUri = null; // Сброс выбранного фото при открытии
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_master, null);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextInputEditText etName = dialogView.findViewById(R.id.editMasterName);
        TextInputEditText etBio = dialogView.findViewById(R.id.editMasterBio);
        currentDialogImageView = dialogView.findViewById(R.id.masterDialogImage);
        Button btnSelectPhoto = dialogView.findViewById(R.id.btnSelectPhoto);
        Button btnSave = dialogView.findViewById(R.id.saveButton);
        Button btnCancel = dialogView.findViewById(R.id.cancelButton);

        if (master != null) {
            etName.setText(master.getNameMaster());
            etBio.setText(master.getBio());
        }

        // Кнопка выбора фото
        btnSelectPhoto.setOnClickListener(v -> openImagePicker());

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String bio = etBio.getText().toString();
            if (!name.isEmpty()) {
                // Сохраняем текстовые данные
                viewModel.saveMaster(master == null ? null : master.getIdMaster(), name, bio, token);

                // Если редактируем существующего и выбрано новое фото — загружаем его
                if (master != null && selectedImageUri != null) {
                    viewModel.uploadMasterImage(selectedImageUri, token, master.getIdMaster(), this);
                } else if (master == null && selectedImageUri != null) {
                    Toast.makeText(this, "Фото будет доступно после создания мастера", Toast.LENGTH_SHORT).show();
                }

                dialog.dismiss();
            } else {
                etName.setError("Введите имя");
            }
        });

        dialog.show();
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            // Обновляем превью в открытом диалоге
            if (currentDialogImageView != null) {
                currentDialogImageView.setImageURI(selectedImageUri);
            }
        }
    }

    private void showDeleteConfirm(Master master) {
        new AlertDialog.Builder(this)
                .setTitle("Удаление")
                .setMessage("Удалить мастера " + master.getNameMaster() + "?")
                .setPositiveButton("Удалить", (d, w) -> viewModel.deleteMaster(master.getIdMaster(), token))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
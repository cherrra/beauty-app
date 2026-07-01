package com.example.application.ui.view;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.application.R;
import com.example.application.data.model.Master;
import com.example.application.ui.viewmodel.MasterViewModel;
import com.example.application.utils.EncryptedSharedPrefs;
import com.example.application.utils.FavoriteManager;

public class MasterDetailActivity extends AppCompatActivity {
    private MasterViewModel viewModel;
    private TextView nameTv, bioTv;
    private ImageView backBtn, favBtn, avatarIv; // Добавили avatarIv
    private FavoriteManager favManager;
    private Master currentMaster;

    // Тот же базовый URL, что и в FavoriteActivity
    private static final String BASE_URL = "https://a24.clv-digital.tech/api/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_master_detail);

        // 1. Инициализация UI
        nameTv = findViewById(R.id.masterNameDetail);
        bioTv = findViewById(R.id.masterBioDetail);
        favBtn = findViewById(R.id.favBtn);
        avatarIv = findViewById(R.id.masterPortrait); // Убедитесь, что ID совпадает с XML
        backBtn = findViewById(R.id.backArrow); // Или ваш ID кнопки назад

        favManager = new FavoriteManager(this);
        viewModel = new ViewModelProvider(this).get(MasterViewModel.class);

        // 2. Получаем данные из интента
        int masterId = getIntent().getIntExtra("MASTER_ID", -1);
        String fastName = getIntent().getStringExtra("MASTER_NAME");

        if (fastName != null) nameTv.setText(fastName);

        updateHeartIcon(masterId);

        // 3. Подписка на данные
        viewModel.getMaster().observe(this, master -> {
            if (master != null) {
                currentMaster = master;
                nameTv.setText(master.getNameMaster());
                bioTv.setText(master.getBio());

                // --- ЛОГИКА ЗАГРУЗКИ ФОТО ---
                if (master.getLinkImg() != null && !master.getLinkImg().isEmpty()) {
                    String cleanPath = master.getLinkImg().startsWith("/")
                            ? master.getLinkImg().substring(1)
                            : master.getLinkImg();
                    String fullUrl = BASE_URL + cleanPath;

                    Glide.with(this)
                            .load(fullUrl)
                            .placeholder(R.drawable.ic_user_gray)
                            .error(R.drawable.ic_user_gray)
                            .centerCrop()
                            .into(avatarIv);
                }
            }
        });

        // 4. Загрузка данных
        loadData(masterId);

        // 5. Клики
        favBtn.setOnClickListener(v -> {
            if (masterId != -1) toggleFavorite(masterId);
        });

        if (backBtn != null) backBtn.setOnClickListener(v -> finish());
    }

    private void loadData(int masterId) {
        if (masterId != -1) {
            try {
                String token = new EncryptedSharedPrefs(this).getAccessToken();
                viewModel.loadMaster(masterId, token);
            } catch (Exception e) {
                Toast.makeText(this, "Ошибка авторизации", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void toggleFavorite(int masterId) {
        if (favManager.isFavorite("master", masterId)) {
            favManager.removeFromFavorites("master", masterId); // Используем ваш метод удаления
            Toast.makeText(this, "Удалено из избранного", Toast.LENGTH_SHORT).show();
        } else {
            if (currentMaster != null) {
                favManager.addFavorite("master", masterId, currentMaster);
                Toast.makeText(this, "Добавлено в избранное", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Данные еще загружаются...", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        updateHeartIcon(masterId);
    }

    private void updateHeartIcon(int masterId) {
        if (favManager.isFavorite("master", masterId)) {
            favBtn.setImageResource(R.drawable.ic_favorite_pink);
        } else {
            favBtn.setImageResource(R.drawable.ic_heart_outline);
        }
    }
}
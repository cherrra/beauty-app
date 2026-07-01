package com.example.application.ui.view;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.application.R;
import com.example.application.data.model.Category;
import com.example.application.data.model.Master;
import com.example.application.network.ApiClient;
import com.example.application.ui.viewmodel.CategoryViewModel;
import com.example.application.ui.viewmodel.ServiceViewModel;
import com.example.application.utils.EncryptedSharedPrefs;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class MastersActivity extends AppCompatActivity {

    private LinearLayout mainContainer;
    private CategoryViewModel categoryViewModel;
    private ServiceViewModel serviceViewModel;
    private String currentToken;

    private static final String BASE_URL = "https://a24.clv-digital.tech/api/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_masters);

        mainContainer = findViewById(R.id.mainMastersContainer);
        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        categoryViewModel = new ViewModelProvider(this).get(CategoryViewModel.class);
        serviceViewModel = new ViewModelProvider(this).get(ServiceViewModel.class);

        try {
            currentToken = new EncryptedSharedPrefs(this).getAccessToken();
            if (currentToken != null) {
                loadCategoriesAndTheirMasters();
            } else {
                Toast.makeText(this, "Авторизуйтесь для просмотра", Toast.LENGTH_SHORT).show();
                finish();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadCategoriesAndTheirMasters() {
        categoryViewModel.getCategories(currentToken).observe(this, categories -> {
            if (categories != null) {
                mainContainer.removeAllViews();
                for (Category category : categories) {
                    addCategorySection(category);
                }
            }
        });
    }

    private void addCategorySection(Category category) {
        addCategoryHeader(category.getCategoryName());

        LinearLayout mastersListLayout = new LinearLayout(this);
        mastersListLayout.setOrientation(LinearLayout.VERTICAL);
        mainContainer.addView(mastersListLayout);

        serviceViewModel.getServices(category.getIdCategory(), currentToken).observe(this, services -> {
            if (services == null || services.isEmpty()) {
                showEmptyPlaceholder(mastersListLayout);
                return;
            }
            loadMastersForService(services.get(0).getIdService(), mastersListLayout);
        });
    }

    private void loadMastersForService(int serviceId, LinearLayout container) {
        ApiClient.getInstance().getMastersByService(serviceId, currentToken, new Callback() {
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    List<Master> masters = ApiClient.getInstance().getGson().fromJson(
                            response.body().string(),
                            new TypeToken<ArrayList<Master>>(){}.getType()
                    );

                    runOnUiThread(() -> {
                        container.removeAllViews();
                        if (masters == null || masters.isEmpty()) {
                            showEmptyPlaceholder(container);
                        } else {
                            for (Master master : masters) {
                                addMasterCard(master, container);
                            }
                        }
                    });
                }
            }

            @Override public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> showEmptyPlaceholder(container));
            }
        });
    }

    private void addCategoryHeader(String title) {
        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextSize(20f);
        tv.setTextColor(Color.parseColor("#4A4446"));
        tv.setPadding(dpToPx(8), dpToPx(24), 0, dpToPx(12));
        try {
            tv.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
        } catch (Exception e) {
            tv.setTypeface(Typeface.DEFAULT_BOLD);
        }
        mainContainer.addView(tv);
    }

    private void showEmptyPlaceholder(LinearLayout container) {
        if (container.getChildCount() == 0) {
            TextView tv = new TextView(this);
            tv.setText("Мастера в этой категории скоро появятся");
            tv.setTextColor(Color.parseColor("#A5949A"));
            tv.setTextSize(14f);
            tv.setPadding(dpToPx(12), dpToPx(4), 0, dpToPx(16));
            try {
                tv.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_semibold));
            } catch (Exception e) {}
            container.addView(tv);
        }
    }

    private void addMasterCard(Master master, LinearLayout container) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dpToPx(8), 0, dpToPx(8));
        card.setLayoutParams(lp);

        card.setRadius(dpToPx(30));
        card.setCardBackgroundColor(Color.parseColor("#FAF9FF"));
        card.setCardElevation(0);
        card.setStrokeWidth(dpToPx(1));
        card.setStrokeColor(Color.parseColor("#D1CDDE"));

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));
        layout.setGravity(Gravity.CENTER_VERTICAL);

        // Аватар
        ShapeableImageView avatar = new ShapeableImageView(this);
        avatar.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(64), dpToPx(64)));
        avatar.setShapeAppearanceModel(avatar.getShapeAppearanceModel().toBuilder()
                .setAllCornerSizes(dpToPx(32)).build());

        String photoUrl = BASE_URL + (master.getLinkImg() != null ? master.getLinkImg() : "");
        Glide.with(this).load(photoUrl).placeholder(R.drawable.ic_user_gray).centerCrop().into(avatar);

        // Инфо
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dpToPx(16), 0, 0, 0);

        TextView name = new TextView(this);
        name.setText(master.getNameMaster());
        name.setTextColor(Color.parseColor("#4A4446"));
        name.setTextSize(17f);
        try {
            name.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_bold));
        } catch (Exception e) { name.setTypeface(Typeface.DEFAULT_BOLD); }

        TextView bio = new TextView(this);
        bio.setText(master.getBio());
        bio.setTextColor(Color.parseColor("#8E8E8E"));
        bio.setTextSize(13f);
        bio.setMaxLines(2);
        try {
            bio.setTypeface(ResourcesCompat.getFont(this, R.font.comfortaa_semibold));
        } catch (Exception e) {}

        info.addView(name);
        info.addView(bio);
        layout.addView(avatar);
        layout.addView(info);
        card.addView(layout);

        // Эффект нажатия (как в ServicesActivity)
        card.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.97f).scaleY(0.97f).alpha(0.9f).setDuration(150).start();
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
            Intent intent = new Intent(this, MasterDetailActivity.class);
            intent.putExtra("MASTER_ID", master.getIdMaster());
            startActivity(intent);
        });

        container.addView(card);
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
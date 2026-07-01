package com.example.application.ui.viewmodel;

import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.application.data.model.Master;
import com.example.application.data.repository.MasterRepository;
import com.example.application.network.ApiClient;
import com.google.gson.reflect.TypeToken;
import org.json.JSONObject;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import okhttp3.*;

public class MasterViewModel extends ViewModel {
    private final MutableLiveData<List<Master>> mastersList = new MutableLiveData<>();
    private final MasterRepository repository;

    public MasterViewModel() {
        this.repository = new MasterRepository(ApiClient.getInstance());
    }

    public LiveData<List<Master>> getMasters() { return mastersList; }

    public void loadAllMasters(String token) {
        repository.getAllMasters(token, new Callback() {
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    String json = response.body().string();
                    Type listType = new TypeToken<ArrayList<Master>>(){}.getType();
                    List<Master> list = ApiClient.getInstance().getGson().fromJson(json, listType);
                    mastersList.postValue(list);
                }
            }
            @Override public void onFailure(Call call, IOException e) { Log.e("VM", "Error", e); }
        });
    }

    public void saveMaster(Integer id, String name, String bio, String token) {
        try {
            JSONObject json = new JSONObject();
            json.put("name_master", name);
            json.put("bio", bio);
            RequestBody body = RequestBody.create(json.toString(), MediaType.parse("application/json"));

            Callback refreshCallback = new Callback() {
                @Override
                public void onResponse(Call call, Response response) {
                    if (response.isSuccessful()) loadAllMasters(token);
                }
                @Override public void onFailure(Call call, IOException e) {}
            };

            if (id == null) {
                repository.addMaster(body, token, refreshCallback);
            } else {
                repository.updateMaster(id, body, token, refreshCallback);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Добавьте это в начало класса (поля)
    private final MutableLiveData<Master> selectedMaster = new MutableLiveData<>();

    // Добавьте этот метод (геттер для Activity)
    public LiveData<Master> getMaster() {
        return selectedMaster;
    }
    // Добавьте в MasterViewModel
    public void uploadMasterImage(android.net.Uri imageUri, String token, int masterId, android.content.Context context) {
        try {
            // Открываем поток данных из Uri
            java.io.InputStream inputStream = context.getContentResolver().openInputStream(imageUri);
            java.io.ByteArrayOutputStream byteBuffer = new java.io.ByteArrayOutputStream();

            int bufferSize = 1024;
            byte[] buffer = new byte[bufferSize];

            int len;
            if (inputStream != null) {
                while ((len = inputStream.read(buffer)) != -1) {
                    byteBuffer.write(buffer, 0, len);
                }
                inputStream.close();
            }

            byte[] imageData = byteBuffer.toByteArray();

            // Формируем Multipart запрос
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("image", "master_" + masterId + ".jpg",
                            RequestBody.create(imageData, MediaType.parse("image/jpeg")))
                    .build();

            // Отправляем через ApiClient
            ApiClient.getInstance().uploadMasterImage(requestBody, token, masterId, new Callback() {
                @Override
                public void onResponse(Call call, Response response) throws java.io.IOException {
                    if (response.isSuccessful()) {
                        Log.d("VM", "Image uploaded successfully");
                        loadAllMasters(token); // Обновляем список
                    }
                }

                @Override
                public void onFailure(Call call, java.io.IOException e) {
                    Log.e("VM", "Upload failed", e);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Добавьте этот метод для загрузки одного мастера по ID
    public void loadMaster(int masterId, String token) {
        repository.getMasterById(masterId, token, new Callback() {
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    String json = response.body().string();
                    Master master = ApiClient.getInstance().getGson().fromJson(json, Master.class);
                    selectedMaster.postValue(master); // Передаем данные в Activity
                }
            }
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("VM", "Error loading master details", e);
            }
        });
    }
    public void deleteMaster(int id, String token) {
        repository.deleteMaster(id, token, new Callback() {
            @Override
            public void onResponse(Call call, Response response) {
                if (response.isSuccessful()) loadAllMasters(token);
            }
            @Override public void onFailure(Call call, IOException e) {}
        });
    }
}
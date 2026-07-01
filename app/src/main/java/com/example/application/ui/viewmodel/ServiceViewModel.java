package com.example.application.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.application.data.model.Master;
import com.example.application.data.model.Service;
import com.example.application.data.repository.ServicesRepository;
import com.example.application.network.ApiClient;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ServiceViewModel extends ViewModel {
    private final ServicesRepository repository;
    private final MutableLiveData<List<Master>> allMasters = new MutableLiveData<>();

    public ServiceViewModel() {
        this.repository = new ServicesRepository();
    }

    public LiveData<List<Service>> getServices(int categoryId, String token) {
        return repository.fetchServices(categoryId, token);
    }

    // Загрузка всех доступных мастеров для выбора в диалоге
    public LiveData<List<Master>> getAllMastersList(String token) {
        ApiClient.getInstance().getAllMasters(token, new Callback() {
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    List<Master> list = new Gson().fromJson(response.body().string(),
                            new TypeToken<ArrayList<Master>>(){}.getType());
                    allMasters.postValue(list);
                }
            }
            @Override public void onFailure(Call call, IOException e) {}
        });
        return allMasters;
    }

    // Привязка мастера к услуге
    public void assignMasterToService(int masterId, int serviceId, String token) {
        try {
            JSONObject json = new JSONObject();
            json.put("id_master", masterId);
            json.put("id_service", serviceId);
            RequestBody body = RequestBody.create(json.toString(), MediaType.parse("application/json"));
            ApiClient.getInstance().assignServiceToMaster(body, token, new Callback() {
                @Override public void onResponse(Call call, Response response) {}
                @Override public void onFailure(Call call, IOException e) {}
            });
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void addService(JSONObject newServiceData, String token, Callback callback) {
        repository.addService(newServiceData, token, callback);
    }

    public void updateService(int serviceId, JSONObject updateData, String token, Callback callback) {
        repository.updateService(serviceId, updateData, token, callback);
    }

    public void deleteService(int serviceId, String token, Callback callback) {
        repository.deleteService(serviceId, token, callback);
    }
}
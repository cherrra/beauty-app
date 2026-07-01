package com.example.application.data.repository;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.application.data.model.Master;
import com.example.application.data.model.Service;
import com.example.application.network.ApiClient;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ServicesRepository {
    public LiveData<List<Service>> fetchServices(int categoryId, String token) {
        MutableLiveData<List<Service>> servicesLiveData = new MutableLiveData<>();

        ApiClient.getInstance().getServices(categoryId, token, new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                servicesLiveData.postValue(null);
            }
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        String responseData = response.body().string();
                        JSONArray jsonArray = new JSONArray(responseData);
                        List<Service> services = new ArrayList<>();

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);

                            // Используем opt... чтобы избежать "No value for..."
                            int idService = jsonObject.optInt("id_service", -1);
                            String name = jsonObject.optString("service_name", "Без названия");
                            String desc = jsonObject.optString("description", "");
                            double price = jsonObject.optDouble("price", 0.0);
                            int idCat = jsonObject.optInt("id_category", -1);

                            List<Master> mastersList = new ArrayList<>();
                            JSONArray mastersJson = jsonObject.optJSONArray("masters");

                            if (mastersJson != null) {
                                for (int j = 0; j < mastersJson.length(); j++) {
                                    JSONObject mObj = mastersJson.optJSONObject(j);
                                    if (mObj != null) {
                                        mastersList.add(new Master(
                                                mObj.optInt("id_master", -1),
                                                mObj.optString("name_master", "Мастер"),
                                                ""
                                        ));
                                    }
                                }
                            }

                            // Если idService валидный, добавляем в список
                            if (idService != -1) {
                                services.add(new Service(idService, name, desc, price, idCat, mastersList));
                            }
                        }
                        servicesLiveData.postValue(services);
                    } catch (JSONException e) {
                        Log.e("REPO", "JSON Error: " + e.getMessage());
                        servicesLiveData.postValue(null);
                    }
                } else {
                    servicesLiveData.postValue(null);
                }
            }
        });
        return servicesLiveData;
    }
//            @Override
//            public void onResponse(Call call, Response response) throws IOException {
//                if (response.isSuccessful()) {
//                    try {
//                        String responseData = response.body().string();
//                        JSONArray jsonArray = new JSONArray(responseData);
//                        List<Service> services = new ArrayList<>();
//
//                        for (int i = 0; i < jsonArray.length(); i++) {
//                            JSONObject jsonObject = jsonArray.getJSONObject(i);
//
//                            // Парсим список мастеров
//                            List<String> mastersList = new ArrayList<>();
//                            JSONArray mastersJson = jsonObject.optJSONArray("masters");
//                            if (mastersJson != null) {
//                                for (int j = 0; j < mastersJson.length(); j++) {
//                                    mastersList.add(mastersJson.getString(j));
//                                }
//                            }
//
//                            services.add(new Service(
//                                    jsonObject.getInt("id_service"),
//                                    jsonObject.getString("service_name"),
//                                    jsonObject.optString("description", ""),
//                                    jsonObject.getDouble("price"),
//                                    jsonObject.getInt("id_category"),
//                                    mastersList
//                            ));
//                        }
//                        servicesLiveData.postValue(services);
//                    } catch (JSONException e) {
//                        e.printStackTrace();
//                        servicesLiveData.postValue(null);
//                    }
//                } else {
//                    servicesLiveData.postValue(null);
//                }
//            }
//        });
//        return servicesLiveData;
//    }

    public void addService(JSONObject newServiceData, String token, Callback callback) {
        RequestBody body = RequestBody.create(newServiceData.toString(), MediaType.get("application/json"));
        ApiClient.getInstance().addService(body, token, callback);
    }

    public void updateService(int serviceId, JSONObject updateData, String token, Callback callback) {
        RequestBody body = RequestBody.create(updateData.toString(), MediaType.get("application/json"));
        ApiClient.getInstance().updateService(serviceId, body, token, callback);
    }

    public void deleteService(int serviceId, String token, Callback callback) {
        ApiClient.getInstance().deleteService(serviceId, token, callback);
    }
}
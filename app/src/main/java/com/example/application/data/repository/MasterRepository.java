package com.example.application.data.repository;

import com.example.application.network.ApiClient;
import okhttp3.Callback;
import okhttp3.RequestBody;

public class MasterRepository {
    private ApiClient apiClient;

    public MasterRepository(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public void getAllMasters(String token, Callback callback) {
        apiClient.getAllMasters(token, callback);
    }

    public void getMasterById(int masterId, String token, Callback callback) {
        apiClient.getMasterById(masterId, token, callback);
    }
    public void addMaster(RequestBody body, String token, Callback callback) {
        apiClient.addMaster(body, token, callback);
    }

    public void updateMaster(int masterId, RequestBody body, String token, Callback callback) {
        apiClient.updateMaster(masterId, body, token, callback);
    }

    public void deleteMaster(int masterId, String token, Callback callback) {
        apiClient.deleteMaster(masterId, token, callback);
    }
}
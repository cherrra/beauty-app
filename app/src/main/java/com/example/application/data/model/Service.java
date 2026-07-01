package com.example.application.data.model;

import java.util.List;

public class Service {
    private int idService;
    private String serviceName;
    private String description;
    private double price;
    private int idCategory;
    private List<Master> masters; // ИЗМЕНИТЕ ТУТ: было String, стало Master

    public Service(int idService, String serviceName, String description, double price, int idCategory, List<Master> masters) {
        this.idService = idService;
        this.serviceName = serviceName;
        this.description = description;
        this.price = price;
        this.idCategory = idCategory;
        this.masters = masters;
    }

    public int getIdService() { return idService; }
    public String getServiceName() { return serviceName; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public int getIdCategory() { return idCategory; }

    // Метод теперь возвращает объекты Master
    public List<Master> getMasters() { return masters; }
}
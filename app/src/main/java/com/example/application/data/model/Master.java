package com.example.application.data.model;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class Master implements Serializable {
    @SerializedName("id_master")
    private int idMaster;

    @SerializedName("name_master")
    private String nameMaster;

    @SerializedName("link_img")
    private String linkImg;
    private String bio;

    public Master(int idMaster, String nameMaster, String bio/*, String linkImg*/) {
        this.idMaster = idMaster;
        this.nameMaster = nameMaster;
        this.bio = bio;
//        this.linkImg = linkImg;
    }

    public int getIdMaster() { return idMaster; }
    public String getNameMaster() { return nameMaster; }
    public String getBio() { return bio; }
    public String getLinkImg() { return linkImg; }
    public void setLinkImg(String linkImg) { this.linkImg = linkImg; }
}
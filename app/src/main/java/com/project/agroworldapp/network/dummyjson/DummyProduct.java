package com.project.agroworldapp.network.dummyjson;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class DummyProduct {
    @SerializedName("id")
    private int id;

    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("category")
    private String category;

    @SerializedName("price")
    private double price;

    @SerializedName("brand")
    private String brand;

    @SerializedName("thumbnail")
    private String thumbnail;

    @SerializedName("images")
    private List<String> images;

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public String getBrand() { return brand; }
    public String getThumbnail() { return thumbnail; }
    public List<String> getImages() { return images; }
}

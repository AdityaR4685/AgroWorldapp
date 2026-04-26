package com.project.agroworldapp.network.dummyjson;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class DummyProductsResponse {
    @SerializedName("products")
    private List<DummyProduct> products;

    @SerializedName("total")
    private int total;

    public List<DummyProduct> getProducts() { return products; }
    public int getTotal() { return total; }
}

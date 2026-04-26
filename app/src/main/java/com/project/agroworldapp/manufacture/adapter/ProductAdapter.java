package com.project.agroworldapp.manufacture.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.project.agroworldapp.databinding.ProductItemLayoutBinding;
import com.project.agroworldapp.manufacture.viewholder.ProductViewHolder;
import com.project.agroworldapp.shopping.listener.OnProductListener;
import com.project.agroworldapp.shopping.model.ProductModel;

import java.util.ArrayList;
import java.util.List;


public class ProductAdapter extends RecyclerView.Adapter<ProductViewHolder> {
    private final OnProductListener listener;
    private List<ProductModel> productModelList;

    public ProductAdapter(List<ProductModel> productModelList, OnProductListener clickListener, int layoutType) {
        this.productModelList = productModelList;
        this.listener = clickListener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ProductViewHolder(ProductItemLayoutBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        holder.setData(productModelList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return productModelList.size();
    }

    public void searchInProductList(ArrayList<ProductModel> searchProductList) {
        productModelList = searchProductList;
        notifyDataSetChanged();
    }

    public void removeItem(int position) {
        productModelList.remove(position);
        notifyItemRangeChanged(position, productModelList.size());
    }
}

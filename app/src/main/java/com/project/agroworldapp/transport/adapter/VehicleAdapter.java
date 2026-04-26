package com.project.agroworldapp.transport.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.project.agroworldapp.databinding.TransportItemLayoutBinding;
import com.project.agroworldapp.transport.model.VehicleModel;
import com.project.agroworldapp.transport.viewHolder.VehicleViewHolder;

import java.util.ArrayList;
import java.util.List;

public class VehicleAdapter extends RecyclerView.Adapter<VehicleViewHolder> {
    private final OnVehicleCallClick listener;
    private List<VehicleModel> vehicleItemList;

    public VehicleAdapter(List<VehicleModel> vehicleItemList, OnVehicleCallClick clickListener, int type) {
        this.vehicleItemList = vehicleItemList;
        this.listener = clickListener;
    }

    @NonNull
    @Override
    public VehicleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VehicleViewHolder(TransportItemLayoutBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VehicleViewHolder holder, int position) {
        holder.setData(vehicleItemList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return vehicleItemList.size();
    }

    public void searchInVehicleList(ArrayList<VehicleModel> searchProductList) {
        vehicleItemList = searchProductList;
        notifyDataSetChanged();
    }

    public void removeItem(int position) {
        vehicleItemList.remove(position);
        notifyItemRemoved(position);
    }
}

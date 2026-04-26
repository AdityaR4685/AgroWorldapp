package com.project.agroworldapp.shopping.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import com.project.agroworldapp.R;
import com.project.agroworldapp.databinding.ActivityAddToCartBinding;
import com.project.agroworldapp.db.PreferenceHelper;
import com.project.agroworldapp.payment.activities.PaymentDetailsActivity;
import com.project.agroworldapp.shopping.adapter.ProductCartAdapter;
import com.project.agroworldapp.shopping.listener.ItemCartActionListener;
import com.project.agroworldapp.shopping.model.ProductModel;
import com.project.agroworldapp.utils.Constants;
import com.project.agroworldapp.utils.CustomMultiColorProgressBar;
import com.project.agroworldapp.utils.LocalCartStorage;
import com.project.agroworldapp.utils.Permissions;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AddToCartActivity extends AppCompatActivity implements ItemCartActionListener {
    private static final DecimalFormat df = new DecimalFormat("0.00");
    private final ArrayList<ProductModel> productCartList = new ArrayList<>();
    PreferenceHelper preferenceHelper;
    boolean selectedLanguage;
    private ActivityAddToCartBinding binding;
    private ProductCartAdapter productAdapter;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private String addressLine;
    private double totalItemAmount = 0.0;
    private CustomMultiColorProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_add_to_cart);
        preferenceHelper = PreferenceHelper.getInstance(this);
        selectedLanguage = preferenceHelper.getData(Constants.HINDI_KEY);
        Log.d("customProgressCycle", "AddToCartActivity- onCreate");
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
        progressBar = new CustomMultiColorProgressBar(this, getString(R.string.loader_message));
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.hide();
        }
        setRecyclerView();
        loadCartFromLocalStorage();

        binding.tvAddAddress.setOnClickListener(v -> {
            if ((ContextCompat.checkSelfPermission(AddToCartActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)) {
                askPermission();
            } else {
                getLastLocation();
            }
        });

        binding.btnProceedToPayment.setOnClickListener(v -> {
            String value = binding.tvTotalAmount.getText().toString();
            Log.d("valueInit", "size " + productCartList.size() + " value " + value);

            if (productCartList.isEmpty()) {
                Constants.showToast(this, getString(R.string.no_cart_data_found));
                return;
            }
            if (addressLine == null) {
                binding.tvAddAddress.setError(getString(R.string.required_location));
                return;
            }
            // Persist any quantity changes the user made.
            LocalCartStorage.save(this, productCartList);
            Intent intent = new Intent(this, PaymentDetailsActivity.class);
            intent.putExtra("productItemList", productCartList);
            intent.putExtra("address", addressLine);
            intent.putExtra("totalAmount", binding.tvTotalAmount.getText().toString());
            startActivityForResult(intent, 201);
            finish();
        });
    }

    private void loadCartFromLocalStorage() {
        progressBar.showProgressBar();
        productCartList.clear();
        List<ProductModel> stored = LocalCartStorage.load(this);
        totalItemAmount = 0.0;
        if (!stored.isEmpty()) {
            productCartList.addAll(stored);
            for (ProductModel p : productCartList) {
                int q = Math.max(1, p.getQuantity());
                totalItemAmount += p.getPrice() * q;
            }
            binding.recyclerViewCrtList.setVisibility(View.VISIBLE);
            binding.tvNoCartDataFound.setVisibility(View.GONE);
            binding.tvTotalAmount.setText("₹ " + df.format(totalItemAmount));
            productAdapter.notifyDataSetChanged();
        } else {
            binding.recyclerViewCrtList.setVisibility(View.GONE);
            binding.tvNoCartDataFound.setVisibility(View.VISIBLE);
            binding.tvTotalAmount.setText("₹ " + df.format(totalItemAmount));
        }
        progressBar.hideProgressBar();
    }

    private void setRecyclerView() {
        productAdapter = new ProductCartAdapter(productCartList, AddToCartActivity.this);
        binding.recyclerViewCrtList.setAdapter(productAdapter);
        binding.recyclerViewCrtList.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewCrtList.setHasFixedSize(true);
    }

    @Override
    public void onIncreaseItemClick(ProductModel productModel, int quantity) {
        productModel.setQuantity(quantity);
        String[] currentValue = binding.tvTotalAmount.getText().toString().split("₹");
        double currentDoubleValue = Double.valueOf(currentValue[1].trim()) + productModel.getPrice();
        binding.tvTotalAmount.setText("₹ " + df.format(currentDoubleValue));
        LocalCartStorage.save(this, productCartList);
    }

    @Override
    public void onDecreaseItemClick(ProductModel productModel, int quantity) {
        productModel.setQuantity(quantity);
        String[] currentValue = binding.tvTotalAmount.getText().toString().split("₹");
        double currentDoubleValue = Double.valueOf(currentValue[1].trim()) - productModel.getPrice();
        binding.tvTotalAmount.setText("₹ " + df.format(currentDoubleValue));
        LocalCartStorage.save(this, productCartList);
    }

    private void getLastLocation() {
        if (ContextCompat.checkSelfPermission(AddToCartActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationProviderClient.getLastLocation().addOnSuccessListener(new OnSuccessListener<Location>() {
                @SuppressLint("SetTextI18n")
                @Override
                public void onSuccess(Location location) {
                    if (location != null) {
                        Geocoder geocoder = new Geocoder(AddToCartActivity.this, Locale.getDefault());
                        List<Address> addresses;
                        try {
                            addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
                            if (addresses != null && !addresses.isEmpty()) {
                                addressLine = addresses.get(0).getAddressLine(0);
                                binding.tvAddAddress.setText(addressLine);
                            }
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
            });
        } else {
            askPermission();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == Constants.REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLastLocation();
            } else {
                Constants.showToast(AddToCartActivity.this, getString(R.string.provide_permission));
            }
        }
    }

    private void askPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, Constants.REQUEST_CODE);
        }
    }

    @Override
    public void onRemovedItemClick(ProductModel productModel, int position) {
        if (position < 0 || position >= productCartList.size()) return;
        productCartList.remove(position);
        totalItemAmount -= productModel.getPrice() * Math.max(1, productModel.getQuantity());
        if (totalItemAmount < 0) totalItemAmount = 0;
        binding.tvTotalAmount.setText("₹ " + df.format(totalItemAmount));
        LocalCartStorage.save(this, productCartList);
        productAdapter.notifyDataSetChanged();
        Constants.showToast(AddToCartActivity.this,
                getString(R.string.item_removed_from_cart) + productModel.getPrice());
        if (productCartList.isEmpty()) {
            binding.recyclerViewCrtList.setVisibility(View.GONE);
            binding.tvNoCartDataFound.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 201) {
            finish();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        finish();
        super.onBackPressed();
    }
}

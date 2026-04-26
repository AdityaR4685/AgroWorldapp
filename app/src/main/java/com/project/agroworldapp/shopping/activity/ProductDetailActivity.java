package com.project.agroworldapp.shopping.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import com.bumptech.glide.Glide;
import com.project.agroworldapp.R;
import com.project.agroworldapp.databinding.ActivityProductDetailBinding;
import com.project.agroworldapp.shopping.model.ProductModel;
import com.project.agroworldapp.utils.Constants;
import com.project.agroworldapp.utils.LocalCartStorage;

public class ProductDetailActivity extends AppCompatActivity {
    private ActivityProductDetailBinding binding;
    private ActionBar actionBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_product_detail);
        actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
        Log.d("customProgressCycle", "ProductDetailActivity- onCreate");
        Intent intent = getIntent();
        ProductModel productModel = ((ProductModel) intent.getSerializableExtra("productModel"));
        if (productModel == null) {
            finish();
            return;
        }
        updateUI(productModel);
    }

    private void updateUI(ProductModel productModel) {
        if (actionBar != null) {
            actionBar.setTitle(productModel.getTitle());
        }
        Glide.with(binding.ivProductDetailView).load(productModel.getImageUrl()).into(binding.ivProductDetailView);
        binding.tvPriceDetail.setText(getString(R.string.price) + "- ₹ " + productModel.getPrice());
        binding.tvSeedTitleDetail.setText(productModel.getTitle());
        binding.tvPrice.setText("₹ " + productModel.getPrice());
        String desc = productModel.getDescription() != null ? productModel.getDescription() : "";
        binding.tvProductDescription.setText(desc.replaceAll("~", "\n\n"));

        if (LocalCartStorage.contains(this, productModel.getTitle())) {
            binding.btnBuyNow.setText(getString(R.string.go_to_cart));
        }

        binding.btnBuyNow.setOnClickListener(v -> {
            if (binding.btnBuyNow.getText().toString().contains(getString(R.string.add_to_cart))) {
                addItemToCart(productModel);
            } else {
                startActivity(new Intent(ProductDetailActivity.this, AddToCartActivity.class));
            }
        });
    }

    private void addItemToCart(ProductModel productModel) {
        LocalCartStorage.addOrUpdate(this, productModel);
        Constants.showToast(this, "Item added to cart");
        binding.btnBuyNow.setText(getString(R.string.go_to_cart));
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

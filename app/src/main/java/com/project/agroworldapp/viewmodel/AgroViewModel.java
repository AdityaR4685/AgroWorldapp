package com.project.agroworldapp.viewmodel;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.project.agroworldapp.R;
import com.project.agroworldapp.articles.model.CropsResponse;
import com.project.agroworldapp.articles.model.DiseasesResponse;
import com.project.agroworldapp.articles.model.FlowersResponse;
import com.project.agroworldapp.articles.model.FruitsResponse;
import com.project.agroworldapp.articles.model.HowToExpandResponse;
import com.project.agroworldapp.articles.model.InsectControlResponse;
import com.project.agroworldapp.network.dummyjson.DummyJsonApi;
import com.project.agroworldapp.network.dummyjson.DummyProduct;
import com.project.agroworldapp.network.dummyjson.DummyProductsResponse;
import com.project.agroworldapp.payment.model.PaymentModel;
import com.project.agroworldapp.shopping.model.ProductModel;
import com.project.agroworldapp.transport.model.VehicleModel;
import com.project.agroworldapp.ui.repository.AgroWorldRepositoryImpl;
import com.project.agroworldapp.utils.Constants;
import com.project.agroworldapp.utils.LocalPaymentHistoryStorage;
import com.project.agroworldapp.utils.Resource;
import com.project.agroworldapp.weather.model.weather_data.WeatherResponse;
import com.project.agroworldapp.weather.model.weatherlist.WeatherDatesResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AgroViewModel extends ViewModel {
    AgroWorldRepositoryImpl repository;
    private final Context context;
    boolean selectedLanguage;
    private final DummyJsonApi dummyJsonApi;

    private static final String[] CITY_POOL = {
            "Pune, Maharashtra", "Mumbai, Maharashtra", "Nashik, Maharashtra",
            "Nagpur, Maharashtra", "Aurangabad, Maharashtra", "Bengaluru, Karnataka",
            "Hyderabad, Telangana", "Indore, Madhya Pradesh", "Jaipur, Rajasthan",
            "Lucknow, Uttar Pradesh"
    };

    public AgroViewModel(AgroWorldRepositoryImpl repository, Context context) {
        this.repository = repository;
        this.context = context;
        this.selectedLanguage = Constants.selectedLanguage(context);
        this.dummyJsonApi = DummyJsonApi.create();
    }

    /**
     *  Call the weather API & return the updated live data to views.
     */
    private final MutableLiveData<Resource<WeatherResponse>> weatherResponseMutableLivedata = new MutableLiveData<>();
    public LiveData<Resource<WeatherResponse>> observeWeatherResponseLivedata = weatherResponseMutableLivedata;
    public void performWeatherRequest(double latitude, double longitude, String apiKey) {
        repository.getWeatherData(latitude, longitude, apiKey).enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    weatherResponseMutableLivedata.setValue(Resource.success(response.body()));
                } else {
                    weatherResponseMutableLivedata.postValue(Resource.error(response.message(), null));
                }
            }
            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {
                weatherResponseMutableLivedata.postValue(Resource.error(t.getLocalizedMessage(), null));
            }
        });
    }

    /**
     *  For calling the weather forecast api & returning livedata to views.
     */
    private final MutableLiveData<Resource<WeatherDatesResponse>> weatherDatesMutableLivedata = new MutableLiveData<>();
    public LiveData<Resource<WeatherDatesResponse>> observeWeatherDateResourceLiveData = weatherDatesMutableLivedata;

    public void performWeatherForecastRequest(double latitude, double longitude, String apiKey) {
        repository.getWeatherForecastData(latitude, longitude, apiKey).enqueue(new Callback<WeatherDatesResponse>() {
            @Override
            public void onResponse(Call<WeatherDatesResponse> call, Response<WeatherDatesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    weatherDatesMutableLivedata.setValue(Resource.success(response.body()));
                } else {
                    weatherDatesMutableLivedata.postValue(Resource.error(response.message(), null));
                }
            }
            @Override
            public void onFailure(Call<WeatherDatesResponse> call, Throwable t) {
                weatherDatesMutableLivedata.postValue(Resource.error(t.getLocalizedMessage(), null));
            }
        });
    }

    /**
     * Diseases (sheetDB).
     */
    private final MutableLiveData<Resource<List<DiseasesResponse>>> diseasesMutableLiveData = new MutableLiveData<>();
    public LiveData<Resource<List<DiseasesResponse>>> observeDiseaseResponseLivedata = diseasesMutableLiveData;

    public void getDiseasesResponseLivedata() {
        Call<List<DiseasesResponse>> diseasesApiService = selectedLanguage
                ? repository.getLocalizedDiseasesList()
                : repository.getDiseasesList();
        diseasesApiService.enqueue(new Callback<List<DiseasesResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<DiseasesResponse>> call, @NonNull Response<List<DiseasesResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    diseasesMutableLiveData.setValue(Resource.success(response.body()));
                } else {
                    diseasesMutableLiveData.setValue(Resource.error(context.getString(R.string.token_expired), null));
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<DiseasesResponse>> call, @NonNull Throwable t) {
                diseasesMutableLiveData.postValue(Resource.error(t.getLocalizedMessage(), null));
            }
        });
    }

    /**
     * Insects & control (sheetDB).
     */
    private final MutableLiveData<Resource<List<InsectControlResponse>>> insectControlMutableLiveData = new MutableLiveData<>();
    public LiveData<Resource<List<InsectControlResponse>>> observeInsectControlLiveData = insectControlMutableLiveData;

    public void getInsectAndControlLivedata() {
        Call<List<InsectControlResponse>> insectControlApiService = selectedLanguage
                ? repository.getLocalizedInsectAndControlList()
                : repository.getInsectAndControlList();
        insectControlApiService.enqueue(new Callback<List<InsectControlResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<InsectControlResponse>> call, @NonNull Response<List<InsectControlResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    insectControlMutableLiveData.setValue(Resource.success(response.body()));
                } else {
                    insectControlMutableLiveData.setValue(Resource.error(context.getString(R.string.token_expired), null));
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<InsectControlResponse>> call, @NonNull Throwable t) {
                insectControlMutableLiveData.postValue(Resource.error(t.getLocalizedMessage(), null));
            }
        });
    }

    /**
     * Fruits (sheetDB).
     */
    private final MutableLiveData<Resource<List<FruitsResponse>>> fruitsMutableLiveData = new MutableLiveData<>();
    public LiveData<Resource<List<FruitsResponse>>> observeFruitsLiveData = fruitsMutableLiveData;

    public void getFruitsResponseLivedata() {
        Call<List<FruitsResponse>> fruitsApiService = selectedLanguage
                ? repository.getLocalizedFruitsList()
                : repository.getFruitsFromDB();
        fruitsApiService.enqueue(new Callback<List<FruitsResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<FruitsResponse>> call, @NonNull Response<List<FruitsResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    fruitsMutableLiveData.setValue(Resource.success(response.body()));
                } else {
                    fruitsMutableLiveData.setValue(Resource.error(context.getString(R.string.token_expired), null));
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<FruitsResponse>> call, @NonNull Throwable t) {
                fruitsMutableLiveData.postValue(Resource.error(t.getLocalizedMessage(), null));
            }
        });
    }

    /**
     * How to expand (sheetDB).
     */
    private final MutableLiveData<Resource<List<HowToExpandResponse>>> howToExpandLivedata = new MutableLiveData<>();
    public LiveData<Resource<List<HowToExpandResponse>>> observeHowToExpandLivedata = howToExpandLivedata;

    public void getHowToExpandResponseLivedata() {
        Call<List<HowToExpandResponse>> howToExpandApiService = selectedLanguage
                ? repository.getLocalizedHowToExpandData()
                : repository.getListOfHowToExpandData();
        howToExpandApiService.enqueue(new Callback<List<HowToExpandResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<HowToExpandResponse>> call, @NonNull Response<List<HowToExpandResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    howToExpandLivedata.setValue(Resource.success(response.body()));
                } else {
                    howToExpandLivedata.setValue(Resource.error(context.getString(R.string.token_expired), null));
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<HowToExpandResponse>> call, @NonNull Throwable t) {
                howToExpandLivedata.postValue(Resource.error(t.getLocalizedMessage(), null));
            }
        });
    }

    /**
     * Crops (sheetDB).
     */
    private final MutableLiveData<Resource<List<CropsResponse>>> cropsMutableLiveData = new MutableLiveData<>();
    public LiveData<Resource<List<CropsResponse>>> observeCropsLiveData = cropsMutableLiveData;

    public void getCropsResponseLivedata() {
        Call<List<CropsResponse>> cropApiService = selectedLanguage
                ? repository.getLocalizedCropsList()
                : repository.getListOfCrops();
        cropApiService.enqueue(new Callback<List<CropsResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<CropsResponse>> call, @NonNull Response<List<CropsResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    cropsMutableLiveData.setValue(Resource.success(response.body()));
                } else {
                    cropsMutableLiveData.setValue(Resource.error(context.getString(R.string.token_expired), null));
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<CropsResponse>> call, @NonNull Throwable t) {
                cropsMutableLiveData.postValue(Resource.error(t.getLocalizedMessage(), null));
            }
        });
    }

    /**
     * Flowers (sheetDB).
     */
    private final MutableLiveData<Resource<List<FlowersResponse>>> flowersMutableLiveData = new MutableLiveData<>();
    public LiveData<Resource<List<FlowersResponse>>> observeFlowersLiveData = flowersMutableLiveData;

    public void getFlowersResponseLivedata() {
        Call<List<FlowersResponse>> flowerApi = selectedLanguage
                ? repository.getLocalizedFlowersList()
                : repository.getFlowersList();
        flowerApi.enqueue(new Callback<List<FlowersResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<FlowersResponse>> call, @NonNull Response<List<FlowersResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    flowersMutableLiveData.setValue(Resource.success(response.body()));
                } else {
                    flowersMutableLiveData.postValue(Resource.error(context.getString(R.string.token_expired), null));
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<FlowersResponse>> call, @NonNull Throwable t) {
                flowersMutableLiveData.postValue(Resource.error(t.getLocalizedMessage(), null));
            }
        });
    }

    /**
     * Products fetched from DummyJSON.
     */
    private final MutableLiveData<Resource<List<ProductModel>>> productMutableLivedata = new MutableLiveData<>();
    public LiveData<Resource<List<ProductModel>>> observeProductLivedata = productMutableLivedata;

    public void getProductModelLivedata() {
        fetchProductsInto(productMutableLivedata, false);
    }

    /**
     * Same data set used for the localized product list.
     */
    private final MutableLiveData<Resource<List<ProductModel>>> localizedProductMutableLivedata = new MutableLiveData<>();
    public LiveData<Resource<List<ProductModel>>> observeLocalizedProductLivedata = localizedProductMutableLivedata;

    public void getLocalizedProductDataList() {
        fetchProductsInto(localizedProductMutableLivedata, true);
    }

    private void fetchProductsInto(MutableLiveData<Resource<List<ProductModel>>> sink, boolean localized) {
        dummyJsonApi.getProductsByCategory("groceries").enqueue(new Callback<DummyProductsResponse>() {
            @Override
            public void onResponse(@NonNull Call<DummyProductsResponse> call, @NonNull Response<DummyProductsResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getProducts() != null) {
                    List<ProductModel> products = new ArrayList<>();
                    for (DummyProduct dp : response.body().getProducts()) {
                        if (dp == null || dp.getTitle() == null) continue;
                        if (dp.getTitle().toLowerCase().contains("beef")) continue;
                        String title = localized ? translateTitle(dp.getTitle()) : dp.getTitle();
                        String description = dp.getDescription() != null ? dp.getDescription() : "";
                        double inrPrice = Math.round(dp.getPrice() * 83.0);
                        String image = dp.getThumbnail() != null
                                ? dp.getThumbnail()
                                : (dp.getImages() != null && !dp.getImages().isEmpty() ? dp.getImages().get(0) : "");
                        products.add(new ProductModel(title, description, inrPrice, image, 1));
                    }
                    sink.setValue(Resource.success(products));
                } else {
                    sink.setValue(Resource.error(context.getString(R.string.token_expired), null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<DummyProductsResponse> call, @NonNull Throwable t) {
                sink.postValue(Resource.error(t.getLocalizedMessage(), null));
            }
        });
    }

    private String translateTitle(String englishTitle) {
        // DummyJSON has no Hindi data; return original title as a graceful fallback.
        return englishTitle;
    }

    /**
     * Vehicles fetched from DummyJSON `products/category/vehicle`.
     */
    private final MutableLiveData<Resource<List<VehicleModel>>> transportResourceMutableLiveData = new MutableLiveData<>();
    public LiveData<Resource<List<VehicleModel>>> observeTransportResourceLiveData = transportResourceMutableLiveData;

    public void getVehicleModelLivedata() {
        dummyJsonApi.getProductsByCategory("vehicle").enqueue(new Callback<DummyProductsResponse>() {
            @Override
            public void onResponse(@NonNull Call<DummyProductsResponse> call, @NonNull Response<DummyProductsResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getProducts() != null) {
                    List<VehicleModel> vehicles = new ArrayList<>();
                    int idx = 0;
                    for (DummyProduct dp : response.body().getProducts()) {
                        if (dp == null || dp.getTitle() == null) continue;
                        String model = (dp.getBrand() != null && !dp.getBrand().isEmpty())
                                ? dp.getBrand() + " " + dp.getTitle()
                                : dp.getTitle();
                        String address = CITY_POOL[idx % CITY_POOL.length];
                        double dailyInr = Math.max(800.0, Math.round(dp.getPrice() * 0.5));
                        String rates = "₹ " + (long) dailyInr;
                        String unit = "per day";
                        String contact = Constants.SUPPORT_CONTACT;
                        String image = dp.getThumbnail() != null
                                ? dp.getThumbnail()
                                : (dp.getImages() != null && !dp.getImages().isEmpty() ? dp.getImages().get(0) : "");
                        vehicles.add(new VehicleModel(model, address, rates, unit, contact, image));
                        idx++;
                    }
                    transportResourceMutableLiveData.setValue(Resource.success(vehicles));
                } else {
                    transportResourceMutableLiveData.setValue(Resource.error(context.getString(R.string.token_expired), null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<DummyProductsResponse> call, @NonNull Throwable t) {
                transportResourceMutableLiveData.postValue(Resource.error(t.getLocalizedMessage(), null));
            }
        });
    }

    /**
     * Payment transaction history backed by local SharedPreferences.
     */
    private final MutableLiveData<Resource<List<PaymentModel>>> paymentHistoryMutableLiveData = new MutableLiveData<>();
    public LiveData<Resource<List<PaymentModel>>> observePaymentHistoryLiveData = paymentHistoryMutableLiveData;

    public void getTransactionList(String email) {
        List<PaymentModel> list = LocalPaymentHistoryStorage.load(context);
        if (list == null || list.isEmpty()) {
            paymentHistoryMutableLiveData.setValue(Resource.error(
                    context.getString(R.string.no_payment_transaction_message), null));
        } else {
            paymentHistoryMutableLiveData.setValue(Resource.success(list));
        }
    }

    /**
     * Records the transaction locally so it shows up in payment history.
     */
    private final MutableLiveData<Resource<String>> uploadPaymentTransactionMutableLivedata = new MutableLiveData<>();
    public LiveData<Resource<String>> observeUploadPaymentTransactionLivedata = uploadPaymentTransactionMutableLivedata;

    public void uploadTransaction(PaymentModel paymentModel, String email) {
        LocalPaymentHistoryStorage.append(context, paymentModel);
        uploadPaymentTransactionMutableLivedata.postValue(Resource.success("success"));
    }
}

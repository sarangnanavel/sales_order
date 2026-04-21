package com.cov.orderbooking.Repository;

import static com.cov.orderbooking.Config.Constant.SHRD_PREF;
import static com.cov.orderbooking.Config.Constant.SHRD_PREF_USER_CODE;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;


import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.cov.orderbooking.Model.LoginRequest;
import com.cov.orderbooking.Service.ApiService;
import com.cov.orderbooking.Service.ApiUtils;
import com.cov.orderbooking.Model.LoginModel;
import com.google.gson.Gson;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AppRepository {

    private final Context context;
    private final ApiService apiService;
    private final SharedPreferences sharedPreferences;
    private MutableLiveData<LoginModel> loginModelLiveData;
    private String userCode = "";

    public AppRepository(Application application) {
        context = application.getApplicationContext();
        apiService = ApiUtils.getApiService(context);
        sharedPreferences = context.getSharedPreferences(SHRD_PREF, Context.MODE_PRIVATE);
        userCode = sharedPreferences.getString(SHRD_PREF_USER_CODE, "");
    }

}

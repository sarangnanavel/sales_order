package com.cov.orderbooking.Service;

import static com.cov.orderbooking.Config.Constant.BASE_URL;

import android.content.Context;

public class ApiUtils {
    private ApiUtils() {
    }

    public static ApiService getApiService(Context context) {
        return RetrofitClient.getClient(BASE_URL, context).create(ApiService.class);
    }
}

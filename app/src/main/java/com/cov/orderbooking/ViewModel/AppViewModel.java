package com.cov.orderbooking.ViewModel;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.cov.orderbooking.Activity.screen.FindActivity;
import com.cov.orderbooking.Activity.screen.ItemListActivity;
import com.cov.orderbooking.Activity.screen.MainActivity;
import com.cov.orderbooking.Model.Find.FindResponse;
import com.cov.orderbooking.Model.Find.FindResponseObject;
import com.cov.orderbooking.Model.customer.CustomerModel;
import com.cov.orderbooking.Model.item.ItemModel;
import com.cov.orderbooking.Model.listView.ListViewResponse;
import com.cov.orderbooking.Model.post.BasePostResponse;
import com.cov.orderbooking.Model.post.HeaderModel;
import com.cov.orderbooking.Repository.AppRepository;
import com.cov.orderbooking.RoomDb.LocalDataBase;
import com.cov.orderbooking.Service.ApiService;
import com.cov.orderbooking.Service.ApiUtils;
import com.cov.orderbooking.Service.MessageInterface;
import com.cov.orderbooking.Utils.PdfGenerator;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class AppViewModel extends AndroidViewModel {

    private  AppRepository appRepository;
    Context context;
    public MutableLiveData<CustomerModel> liveData;
    public MutableLiveData<ItemModel> itemLiveData;
    public MutableLiveData<FindResponse> findResponseMutableLiveData;
    public MutableLiveData<HeaderModel> postLiveData;
    public MutableLiveData<BasePostResponse> responseMutableLiveData;
    public MutableLiveData<ListViewResponse> _listViewMutableLiveData;
    ApiService apiService;
    @SuppressLint("StaticFieldLeak")
    MainActivity mainActivity;
    FindActivity _findActivity;
    ItemListActivity _itemListActivity;
    PdfGenerator _pdfGenerator;

    public AppViewModel(@NonNull Application application, Context context) {
        super(application);
        liveData = new MutableLiveData<>();
        itemLiveData = new MutableLiveData<>();
        postLiveData = new MutableLiveData<>();
        findResponseMutableLiveData = new MutableLiveData<>();
        _listViewMutableLiveData = new MutableLiveData<>();
        mainActivity = new MainActivity();
        _findActivity = new FindActivity();
        _itemListActivity = new ItemListActivity();
        _pdfGenerator = new PdfGenerator();
        this.context = context;
        responseMutableLiveData = new MutableLiveData<>();
        appRepository = new AppRepository(application);
        apiService = ApiUtils.getApiService(context);
    }

    public LiveData<CustomerModel> getCustomerData() {
            return liveData;
    }

    public LiveData<ItemModel> getItemData() {
        return itemLiveData;
    }

    public LiveData<HeaderModel> postOrder() {
        return postLiveData;
    }

    public LiveData<HeaderModel> updateOrder(){
        return postLiveData;
    }

    public LiveData<FindResponse> findOrder() {
        return findResponseMutableLiveData;
    }

    public LiveData<ListViewResponse> listItem(){
        return _listViewMutableLiveData;
    }
    public LiveData<ListViewResponse> pdfResponse(){
        return _listViewMutableLiveData;
    }


    public void updateOrderData(HeaderModel model){
        apiService.updateItem(model).enqueue(new Callback<BasePostResponse>() {
            @Override
            public void onResponse(Call<BasePostResponse> call, Response<BasePostResponse> response) {
                if (response.isSuccessful()){
                    responseMutableLiveData.postValue(response.body());
                    LocalDataBase.getInstance(context).getLocalSaveDao().deleteAll();
                    _itemListActivity.postSuccess(response.body().getStatusMessage(),context);
                }else {
                    _itemListActivity.postFailed(response.body().getStatusMessage(),context);
                }
            }

            @Override
            public void onFailure(Call<BasePostResponse> call, Throwable throwable) {

            }
        });
    }

    public void postOrderData(HeaderModel model) {
        apiService.postOrder(model).enqueue(new Callback<BasePostResponse>() {
            @Override
            public void onResponse(Call<BasePostResponse> call, Response<BasePostResponse> response) {
                if (response.isSuccessful()){
                    responseMutableLiveData.postValue(response.body());
                    LocalDataBase.getInstance(context).getLocalSaveDao().deleteAll();
                    mainActivity.postSuccess(response.body().getStatusMessage(),context);
                } else {
                    mainActivity.postFailed(response.body().getStatusMessage().toString(),context);
                }
            }

            @Override
            public void onFailure(Call<BasePostResponse> call, Throwable throwable) {
                Log.e("TAG",throwable.getMessage());
            }
        });
    }


    public void fetchFindData(String date) {
        apiService.ListOrder(date).enqueue(new Callback<FindResponse>() {
            @Override
            public void onResponse(Call<FindResponse> call, Response<FindResponse> response) {
                if (response.isSuccessful()){
                    findResponseMutableLiveData.postValue(response.body());
                    _findActivity.OnGetSuccess(response.body().getStatusMessage(),context);
                }else {
                    _findActivity.OnGetFailed(response.message(),context);
                }
            }

            @Override
            public void onFailure(Call<FindResponse> call, Throwable throwable) {
                Log.e("TAG",throwable.getMessage());
            }
        });
    }

    public void fetchCustomerData() {
        apiService.getCustomer().enqueue(new Callback<CustomerModel>() {
            @Override
            public void onResponse(Call<CustomerModel> call, retrofit2.Response<CustomerModel> response) {
                if(response.isSuccessful()){
                    liveData.postValue(response.body());
                    Log.e("TAG",liveData.toString());
                }
            }

            @Override
            public void onFailure(Call<CustomerModel> call, Throwable throwable) {
                    Log.e("TAG",throwable.getMessage());
            }
        });
    }



    public void fetchItemData() {
        apiService.getItem().enqueue(new Callback<ItemModel>() {
            @Override
            public void onResponse(Call<ItemModel> call, retrofit2.Response<ItemModel> response) {
                if(response.isSuccessful()){
                    itemLiveData.postValue(response.body());
                    Log.e("TAG",itemLiveData.toString());
                }
            }

            @Override
            public void onFailure(Call<ItemModel> call, Throwable throwable) {
                Log.e("TAG",throwable.getMessage());
            }
        });
    }

    public void fetchListViewData(String docEntry) {
        apiService.getListView(docEntry).enqueue(new Callback<ListViewResponse>() {
            @Override
            public void onResponse(Call<ListViewResponse> call, Response<ListViewResponse> response) {
                if (response.isSuccessful()){
                    _listViewMutableLiveData.postValue(response.body());
                    _itemListActivity.OnGetSuccess(response.body().getStatusMessage(),context);
                }
            }

            @Override
            public void onFailure(Call<ListViewResponse> call, Throwable throwable) {

            }
        });
    }

    public void fetchPDFViewData(String docEntry, FindResponseObject _findResponse) {
        apiService.getListView(docEntry).enqueue(new Callback<ListViewResponse>() {
            @Override
            public void onResponse(Call<ListViewResponse> call, Response<ListViewResponse> response) {
                if (response.isSuccessful()){
                    _listViewMutableLiveData.postValue(response.body());
                    _findActivity.OnGetPdfSuccess(response.body().getResponseObject(),_findResponse,context);
                    Log.e("TAG",response.body().getStatusMessage());
                    Log.e("TAG_response",response.body().getResponseObject().toString());
                }
            }

            @Override
            public void onFailure(Call<ListViewResponse> call, Throwable throwable) {

            }
        });
    }
}


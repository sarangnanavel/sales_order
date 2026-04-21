package com.cov.orderbooking.Service;

import com.cov.orderbooking.Model.Find.FindResponse;
import com.cov.orderbooking.Model.LoginModel;
import com.cov.orderbooking.Model.customer.CustomerModel;
import com.cov.orderbooking.Model.item.ItemModel;
import com.cov.orderbooking.Model.listView.ListViewResponse;
import com.cov.orderbooking.Model.post.BasePostResponse;
import com.cov.orderbooking.Model.post.HeaderModel;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Query;

public interface ApiService {

    @GET("/api/Login/validateLogin")
    Call<LoginModel> checkLogin(@Query("UserName") String userName, @Query("Password") String password);

    @GET("/api/Order/Customer")
    Call<CustomerModel> getCustomer();

    @GET("/api/Order/Item")
    Call<ItemModel> getItem();

    @POST("/api/Order/postOrder")
    Call<BasePostResponse> postOrder(@Body HeaderModel model);

    @GET("/api/Order/FindOrder")
    Call<FindResponse> ListOrder(@Query("DocDate") String docDate);

    @GET("/api/Order/ListItem")
    Call<ListViewResponse> getListView(@Query("DocEntry") String docEntry);

    @PUT("/api/Order/UpdateOrder")
    Call<BasePostResponse> updateItem(@Body HeaderModel model);
}

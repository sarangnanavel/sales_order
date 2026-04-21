package com.cov.orderbooking.Model.Find;

import com.cov.orderbooking.Model.item.ResponseObject;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class FindResponse {

    @SerializedName("statusCode")
    @Expose
    private Integer statusCode;
    @SerializedName("statusMessage")
    @Expose
    private String statusMessage;
    @SerializedName("responseObject")
    @Expose
    private List<FindResponseObject> responseObject;

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    public List<FindResponseObject> getResponseObject() {
        return responseObject;
    }

    public void setResponseObject(List<FindResponseObject> responseObject) {
        this.responseObject = responseObject;
    }
}

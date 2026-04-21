package com.cov.orderbooking.Model.Find;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class FindResponseObject {

    @SerializedName("DocEntry")
    @Expose
    private Integer docEntry;
    @SerializedName("DocNum")
    @Expose
    private String docNum;
    @SerializedName("DocDate")
    @Expose
    private String docDate;
    @SerializedName("CustomerCode")
    @Expose
    private String customerCode;
    @SerializedName("CustomerName")
    @Expose
    private String customerName;
    @SerializedName("DocTotal")
    @Expose
    private String docTotal;
    @SerializedName("Remarks")
    @Expose
    private String remarks;

    public Integer getDocEntry() {
        return docEntry;
    }

    public void setDocEntry(Integer docEntry) {
        this.docEntry = docEntry;
    }

    public String getDocNum() {
        return docNum;
    }

    public void setDocNum(String docNum) {
        this.docNum = docNum;
    }

    public String getDocDate() {
        return docDate;
    }

    public void setDocDate(String docDate) {
        this.docDate = docDate;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getDocTotal() {
        return docTotal;
    }

    public void setDocTotal(String docTotal) {
        this.docTotal = docTotal;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

}

package com.cov.orderbooking.Model.listView;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ListViewResponseObject {

    @SerializedName("Line")
    @Expose
    private String line;
    @SerializedName("ItemCode")
    @Expose
    private String itemCode;
    @SerializedName("ItemName")
    @Expose
    private String itemName;
    @SerializedName("Price")
    @Expose
    private String price;
    @SerializedName("Quantity")
    @Expose
    private String qty;
    @SerializedName("LineTotal")
    @Expose
    private String lineTotal;

    public String getLine() {
        return line;
    }

    public void setLine(String line) {
        this.line = line;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getQty() {
        return qty;
    }

    public void setQty(String qty) {
        this.qty = qty;
    }

    public String getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(String lineTotal) {
        this.lineTotal = lineTotal;
    }
}

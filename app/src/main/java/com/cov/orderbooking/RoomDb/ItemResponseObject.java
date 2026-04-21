package com.cov.orderbooking.RoomDb;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

@Entity(tableName = "Save_Item")
public class ItemResponseObject {

    @ColumnInfo(name = "SlNo")
    @PrimaryKey(autoGenerate = true)
    int id;
    @SerializedName("ItemCode")
    @Expose
    private String itemCode;
    @SerializedName("ItemName")
    @Expose
    private String itemName;
    @SerializedName("Price")
    @Expose
    private String price;
    @SerializedName("Qty")
    @Expose
    private String qty;
    @SerializedName("LineTotal")
    @Expose
    private String lineTotal;
    @SerializedName("Flag")
    @Expose
    private String flag;

    public ItemResponseObject(int id,String itemCode, String itemName, String price, String qty, String lineTotal, String flag){
        this.itemCode = itemCode;
        this.id = id;
        this.itemName = itemName;
        this.price = price;
        this.qty = qty;
        this.lineTotal = lineTotal;
        this.flag = flag;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }
}

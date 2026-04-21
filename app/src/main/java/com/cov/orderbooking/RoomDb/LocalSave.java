package com.cov.orderbooking.RoomDb;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;


@Dao
public interface LocalSave {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertTask(ItemResponseObject... responseObjects);

    @Query("Update Save_Item SET  ItemCode=:itemCode,ItemName=:itemName,Price=:price,Qty=:qty, LineTotal=:lineTotal where SlNo=:slNo")
    void updateItem(String itemCode,String itemName,String price,String qty,String lineTotal,int slNo);

    @Query("SELECT * FROM Save_Item")
    List<ItemResponseObject> getTask();

    @Query("DELETE FROM Save_Item")
    void deleteAll();

    @Query("Delete from Save_Item where SlNo=:slNo")
    void deleteItem(int slNo);
}

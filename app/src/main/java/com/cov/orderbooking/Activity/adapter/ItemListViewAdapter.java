package com.cov.orderbooking.Activity.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cov.orderbooking.Model.Find.FindResponseObject;
import com.cov.orderbooking.Model.listView.ListViewResponseObject;
import com.cov.orderbooking.R;
import com.cov.orderbooking.RoomDb.ItemResponseObject;

import java.util.ArrayList;
import java.util.List;

public class ItemListViewAdapter extends RecyclerView.Adapter<ItemListViewAdapter.ViewHolder> {

    List<ListViewResponseObject> listViewResponseObjects= new ArrayList<>();
    List<ItemResponseObject> _responseObjects = new ArrayList<>();

    Context mContext;
    Callback mCallback;

    public ItemListViewAdapter(Context mainActivity, List<ListViewResponseObject> _lVResponseObject,List<ItemResponseObject> _responseObjects){
        this.mContext = mainActivity;
        this.listViewResponseObjects = _lVResponseObject;
        this._responseObjects = _responseObjects;
    }

    @NonNull
    @Override
    public ItemListViewAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_add_item_adapter,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemListViewAdapter.ViewHolder holder, @SuppressLint("RecyclerView")int position) {

            ItemResponseObject object = _responseObjects.get(position);
            holder.itemCode.setText(object.getItemCode());
            holder.itemName.setText(object.getItemName());
            holder.price.setText(object.getPrice());
            holder.qty.setText(object.getQty()+"");
            Log.e("Tag_Qty1",object.getQty()+"");
            holder.lineTotal.setText(object.getLineTotal());
            holder.edit_btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mCallback.onItemClicked(position,_responseObjects.get(position));
                }
            });
            holder.delete_btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mCallback.onItemDelete(position,_responseObjects.get(position));
                }
            });
    }



    @Override
    public int getItemCount() {
        return _responseObjects.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView itemCode,itemName,price,qty,lineTotal;
        ImageView edit_btn,delete_btn;
        public ViewHolder(@NonNull View itemView) {
            super(itemView.getRootView());
            itemCode = itemView.findViewById(R.id.item_code);
            itemName = itemView.findViewById(R.id.item_name);
            price = itemView.findViewById(R.id.price);
            qty = itemView.findViewById(R.id.qty);
            lineTotal = itemView.findViewById(R.id.tv_LineTotal);
            edit_btn = itemView.findViewById(R.id.edit_icon);
            delete_btn = itemView.findViewById(R.id.delete_icon);
        }
    }

    public interface Callback {
        void onItemClicked(int position,ItemResponseObject _ListViewResponseObject);
        void onItemDelete(int position, ItemResponseObject _itemResponseObject);
    }

    public void setOnClick(Callback callback) {
        mCallback = callback;
    }

    public void setList(List<ItemResponseObject> _responseObjectList) {
        this._responseObjects = _responseObjectList;
    }
}

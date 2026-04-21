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

import com.cov.orderbooking.Model.item.ResponseObject;
import com.cov.orderbooking.R;
import com.cov.orderbooking.RoomDb.ItemResponseObject;

import java.util.ArrayList;
import java.util.List;



public class ListViewAdapter extends RecyclerView.Adapter<ListViewAdapter.ViewHolder> {

    List<ItemResponseObject> itemResponseObjectArrayList = new ArrayList<>();
    List<ResponseObject> responseObjects = new ArrayList<>();

    Context mContext;
    Callback mCallback;

    public ListViewAdapter(Context mainActivity, List<ItemResponseObject> responseObjectList) {
        this.mContext = mainActivity;
        this.itemResponseObjectArrayList = responseObjectList;
    }

    @NonNull
    @Override
    public ListViewAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_add_item_adapter,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ListViewAdapter.ViewHolder holder, @SuppressLint("RecyclerView")int position) {
            ItemResponseObject object = itemResponseObjectArrayList.get(position);
            Log.e("Tag_position",position+"");
            holder.itemCode.setText(object.getItemCode());
            holder.itemName.setText(object.getItemName());
            holder.price.setText(object.getPrice());
            holder.qty.setText(object.getQty());
            holder.lineTotal.setText(object.getLineTotal());

            holder.edit_btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mCallback.onClickEdit(position,object);
                    Log.e("Tag_position",object.getId()+"");
                }
            });
        holder.delete_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCallback.onClickDelete(position, itemResponseObjectArrayList.get(position));
            }
        });
    }

    public interface Callback{
        void onClickEdit(int position, ItemResponseObject model);
        void onClickDelete(int position, ItemResponseObject model);
    }

    public void setOnClick(Callback callback){
        this.mCallback = callback;
    }

    @Override
    public int getItemCount() {
        return itemResponseObjectArrayList.size();
    }

    public void setList(List<ItemResponseObject> responseObjectList) {
        this.itemResponseObjectArrayList = responseObjectList;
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
}

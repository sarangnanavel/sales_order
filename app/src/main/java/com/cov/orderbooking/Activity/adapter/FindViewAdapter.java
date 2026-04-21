package com.cov.orderbooking.Activity.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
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

public class FindViewAdapter extends RecyclerView.Adapter<FindViewAdapter.ViewHolder> {

    List<FindResponseObject> findResponseObjectList = new ArrayList<>();
    List<ItemResponseObject> itemResponseObjectList = new ArrayList<>();
    List<ListViewResponseObject> listViewResponseObjectList = new ArrayList<>();

    Context mContext;
    Callback mCallback;

    public FindViewAdapter (Context mainActivity, List<FindResponseObject> responseObjects){
        this.mContext = mainActivity;
        this.findResponseObjectList = responseObjects;
    }

    @NonNull
    @Override
    public FindViewAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.find_customer_adapter,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FindViewAdapter.ViewHolder holder, @SuppressLint("RecyclerView")int position) {
        FindResponseObject object = findResponseObjectList.get(position);
        holder.docNum.setText(object.getDocNum());
        holder.docDate.setText(object.getDocDate());
        holder.cusCode.setText(object.getCustomerCode());
        holder.cusName.setText(object.getCustomerName());
        holder.docTotal.setText(object.getDocTotal());
        holder.remarks.setText(object.getRemarks());
        holder.edit_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCallback.onItemClicked(position,findResponseObjectList.get(position));
            }
        });
        holder.pdf_View.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCallback.onItemView(position, findResponseObjectList.get(position));
            }
        });
    }

    @Override
    public int getItemCount() {
        return findResponseObjectList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView cusCode,cusName,docTotal,remarks,docDate,docNum;
        ImageView edit_btn,pdf_View;
        public ViewHolder(@NonNull View itemView) {
            super(itemView.getRootView());
            docNum = itemView.findViewById(R.id.doc_Num);
            docDate = itemView.findViewById(R.id.doc_date);
            cusCode = itemView.findViewById(R.id.item_code);
            cusName = itemView.findViewById(R.id.item_name);
            docTotal = itemView.findViewById(R.id.tv_LineTotal);
            remarks = itemView.findViewById(R.id.tv_Remarks);
            edit_btn = itemView.findViewById(R.id.edit_icon);
            pdf_View = itemView.findViewById(R.id.pdf_icon);
        }
    }
    public interface Callback {
        void onItemClicked(int position,FindResponseObject _findModel);

        void onItemView(int position, FindResponseObject findResponseObject);
    }

    public void setOnClick(Callback callback) {
        mCallback = callback;
    }

    public void setList(List<FindResponseObject> responseObjectList) {
        this.findResponseObjectList = responseObjectList;
    }
}

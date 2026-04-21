package com.cov.orderbooking.Activity.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.cov.orderbooking.Model.customer.Response;
import com.cov.orderbooking.R;

import java.util.ArrayList;
import java.util.List;

public class CustomerDataAdapter extends ArrayAdapter<Response> {

    private List<Response> responseLiveData;

    private final Filter itemFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            FilterResults results = new FilterResults();
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            clear();
            notifyDataSetChanged();
        }

        @Override
        public CharSequence convertResultToString(Object resultValue) {
            return ((Response) resultValue).getCustomerName();
        }
    };

    public CustomerDataAdapter(@NonNull Context context, int resource, List<Response> list) {
        super(context, resource,list);
        responseLiveData =new ArrayList<>(list);
        notifyDataSetChanged();
    }


    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.spinner_customer_layout, parent, false);
        }

        TextView text = convertView.findViewById(R.id.spinner_cus_layout_tv_text);

        Response spinnerItem = getItem(position);
        if (spinnerItem != null) {
            text.setText(spinnerItem.getCustomerName());
        }
        return convertView;
    }

    @NonNull
    @Override
    public Filter getFilter() {
        return itemFilter;
    }
}

package com.cov.orderbooking.Activity.screen;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cov.orderbooking.Activity.adapter.ItemDataAdapter;
import com.cov.orderbooking.Activity.adapter.ItemListViewAdapter;
import com.cov.orderbooking.Config.DateUtils;
import com.cov.orderbooking.Model.Find.FindResponseObject;
import com.cov.orderbooking.Model.customer.Response;
import com.cov.orderbooking.Model.item.ResponseObject;
import com.cov.orderbooking.Model.listView.ListViewResponseObject;
import com.cov.orderbooking.Model.post.HeaderModel;
import com.cov.orderbooking.Model.post.LineModel;
import com.cov.orderbooking.R;
import com.cov.orderbooking.Repository.AppRepository;
import com.cov.orderbooking.RoomDb.ItemResponseObject;
import com.cov.orderbooking.RoomDb.LocalDataBase;
import com.cov.orderbooking.Service.ApiService;
import com.cov.orderbooking.Service.ApiUtils;
import com.cov.orderbooking.ViewModel.AppViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ItemListActivity extends AppCompatActivity implements ItemListViewAdapter.Callback {

    MaterialAutoCompleteTextView etItemCode,up_item_code;
    String myPreference = "myPref";
    TextInputEditText tvCustomerName,tvDate,tvRemarks,etItemName,etPrice,etTotal,etQty,up_item_name,up_price,up_qty,up_line_total;
    MaterialButton btnAdd,btnUpdate,btnLoad,up_item;
    AppViewModel appViewModel;
    AppRepository appRepository;
    Context context;
    ApiService apiService;
    List<FindResponseObject> _responseObjectList;
    List<ListViewResponseObject> _listViewResponseObjectList;
    ArrayList<ResponseObject> itemModelList;
    List<ItemResponseObject> responseObjects;
    List<ItemResponseObject> responseObjects1;
    ArrayList<Response> customerModelList;
    List<LineModel> lineModels;
    SharedPreferences sharedPreferences;
    ItemListViewAdapter _listViewAdapter;
    LinearLayoutManager _linearLayoutManager;
    ItemDataAdapter itemDataAdapter;
    RecyclerView _recyclerView;
    int sl_No;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_item);
        sharedPreferences  = getApplicationContext().getSharedPreferences(myPreference, Context.MODE_PRIVATE);
        tvCustomerName = findViewById(R.id.set_Customer);
        tvDate = findViewById(R.id.getDate);
        tvRemarks = findViewById(R.id.up_Remarks);
        btnUpdate = findViewById(R.id.btn_Update);
        btnAdd = findViewById(R.id.up_Add);
       /* btnLoad = findViewById(R.id.up_Load);*/
        apiService = ApiUtils.getApiService(this);
        appViewModel = new AppViewModel(getApplication(),this);
        initPage();
       // backPressedKey();
    }

    private void initPage() {
        Intent intent = getIntent();
        String customerName = intent.getStringExtra("customerName");
        Log.e("Tag_customerName",customerName+"");
        String docDate = intent.getStringExtra("docDate");
        String docEntry = intent.getStringExtra("docEntry");
        Log.e("Tag_docEntry1",docEntry+"");
        tvCustomerName.setText(customerName);
        tvCustomerName.setEnabled(false);
        tvDate.setText(docDate);
        tvDate.setEnabled(false);
        _recyclerView = findViewById(R.id.re_ListItem);

        /*tvDate.setOnClickListener(view -> {
            datePicker();
        });*/
        responseObjects1 = new ArrayList<>();
        customerModelList = new ArrayList<>();
        _listViewResponseObjectList = new ArrayList<>();
        _linearLayoutManager = new LinearLayoutManager(this);
        _recyclerView.setLayoutManager(_linearLayoutManager);
        _listViewAdapter = new ItemListViewAdapter(context,_listViewResponseObjectList,responseObjects1);
        _recyclerView.setAdapter(_listViewAdapter);

        _listViewAdapter.setOnClick(this);
        ListItems(docEntry);
        newItemMethod();
        UpdateCustomerMethod();
    }

    private void UpdateCustomerMethod() {
        btnUpdate.setOnClickListener(view -> {
            String remarks = tvRemarks.getText().toString();
            String date = tvDate.getText().toString();
            String customer = tvCustomerName.getText().toString();

            if (remarks.isEmpty()){
                Toast.makeText(getApplicationContext(),"Please Enter Remarks",Toast.LENGTH_SHORT).show();
            }else {
                postDetails(remarks,date,customer);
            }
        });
    }

    private void postDetails(String remarks, String date, String customer) {
        Intent i = getIntent();
        String customerCode = i.getStringExtra("customerCode");
        String docEntry = i.getStringExtra("docEntry");
        Log.e("Tag_docEntry12",docEntry);
        responseObjects1 = LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().getTask();
        lineModels = new ArrayList<>();
        Double doc_Total = 0.0;
        for (ItemResponseObject object : responseObjects1){
            LineModel lineModel = new LineModel();
            lineModel.setItemCode(object.getItemCode());
            lineModel.setItemName(object.getItemName());
            lineModel.setQty(object.getQty());
            lineModel.setPrice(object.getPrice());
            lineModel.setLineTotal(object.getLineTotal());
            doc_Total += Double.parseDouble(object.getLineTotal());
            lineModels.add(lineModel);
        }
        HeaderModel headerModel = new HeaderModel();
        headerModel.setRemarks(remarks);
        headerModel.setDocDate(DateUtils.convertDateFormat10(date));
        headerModel.setCustomerCode(customerCode);
        headerModel.setCustomerName(customer);
        headerModel.setLine(lineModels);
        headerModel.setDocNum(0);
        headerModel.setDocEntry(docEntry);
        headerModel.setLoggedUser(sharedPreferences.getString("LoggedUser",""));
        headerModel.setDocTotal(doc_Total+"");
        headerModel.setCreatedDate(DateUtils.currentDateYYYY());
        headerModel.setUpdatedDate(DateUtils.currentDateYYYY());
        appViewModel.updateOrder();
        appViewModel.updateOrderData(headerModel);
    }

    private void ListItems(String docEntry) {
        appViewModel.fetchListViewData(docEntry);
        appViewModel.listItem().observe(this,listViewResponse -> {
            _listViewResponseObjectList = listViewResponse.getResponseObject();
            responseObjects1 = new ArrayList<>();
            LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().deleteAll();
            for (ListViewResponseObject listViewResponseObject : _listViewResponseObjectList){
                ItemResponseObject _itemResponseObject = new ItemResponseObject(0,listViewResponseObject.getItemCode(),listViewResponseObject.getItemName(),listViewResponseObject.getPrice(),listViewResponseObject.getQty(),listViewResponseObject.getLineTotal(),"");
                LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().insertTask(_itemResponseObject);
            }
            responseObjects = LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().getTask();
            for (ItemResponseObject itemResponseObject : responseObjects){
                //ItemResponseObject object = new ItemResponseObject(itemResponseObject.getId(),itemResponseObject.getItemCode(),itemResponseObject.getItemName(),itemResponseObject.getPrice(),itemResponseObject.getQty(),itemResponseObject.getLineTotal());
                responseObjects1.add(itemResponseObject);
            }
            _listViewAdapter.setList(responseObjects1);
            _listViewAdapter.notifyDataSetChanged();
        });
    }

    // Date Picker Method
   /* private void datePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, monthOfYear, dayOfMonth) -> {
            tvDate.setText(String.format("%02d", dayOfMonth) + "-" + String.format("%02d", (monthOfYear + 1)) + "-" + year1);
        }, year, month, day);
        Log.e("TAG_etDate",tvDate+"");
        datePickerDialog.show();
    }*/

    private void newItemMethod() {
        btnAdd.setOnClickListener(view -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            View dialogView = getLayoutInflater().inflate(R.layout.add_item, null);

            etItemCode = dialogView.findViewById(R.id.item_code);
            etItemName = dialogView.findViewById(R.id.item_name);
            etPrice = dialogView.findViewById(R.id.price);
            etQty = dialogView.findViewById(R.id.qty);
            etTotal = dialogView.findViewById(R.id.line_total);
            btnUpdate = dialogView.findViewById(R.id.btn_item);

            appViewModel.fetchItemData();
            itemModelList = new ArrayList<>();
            appViewModel.getItemData().observe(this,itemModel -> {
                itemModelList.clear();
                itemModelList.addAll(itemModel.getResponseObject());
                itemDataAdapter = new ItemDataAdapter(this,R.layout.spinner_item_layout,itemModelList);
                etItemCode.setAdapter(itemDataAdapter);
                itemDataAdapter.notifyDataSetChanged();
            });

            etItemCode.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    etItemName.setText(itemModelList.get(position).getItemName());
                    Log.e("TAG_etItemName",etItemName.getText().toString());
                    etPrice.setText(itemModelList.get(position).getPrice());
                    Log.e("TAG_etPrice",etPrice.getText().toString());
                    etItemName.setClickable(false);
                    etPrice.setClickable(false);
                }
            });

            etQty.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String priceText = etPrice.getText().toString();
                    Log.e("Tag_etPrice",etPrice+"");
                    String qtyText = etQty.getText().toString();
                    Log.e("Tag_etQty",etQty+"");
                    if (!priceText.isEmpty() && !qtyText.isEmpty()) {
                        double price = Double.parseDouble(priceText);
                        int qty = Integer.parseInt(qtyText);
                        etTotal.setText(String.valueOf(price * qty));
                        Log.e("Tag_etLineTotal",etTotal+"");
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {

                }
            });

            builder.setView(dialogView);
            AlertDialog dialog = builder.create();
            dialog.show();

            btnUpdate.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String et_ItemCode = etItemCode.getText().toString();
                    String et_Item = etItemName.getText().toString();
                    String et_Price = etPrice.getText().toString();
                    String et_Qty = etQty.getText().toString();
                    String et_LineTotal = etTotal.getText().toString();

                    if (TextUtils.isEmpty(et_ItemCode)){
                        etItemCode.setError("Select the ItemCode");
                        return;
                    }
                    if (TextUtils.isEmpty(et_Item)){
                        etItemName.setError("Select the ItemName");
                        return;
                    }
                    if (TextUtils.isEmpty(et_Price)){
                        etPrice.setError("Enter the Price");
                        return;
                    }
                    if (TextUtils.isEmpty(et_Qty)){
                        etQty.setError("Enter the Qty");
                        return;
                    }
                    if (TextUtils.isEmpty(et_LineTotal)){
                        etTotal.setError("Enter the LineTotal");
                        return;
                    }
                    moveDatabaseFrom1(0,et_ItemCode,et_Item,et_Price,et_Qty,et_LineTotal);
                    Toast.makeText(getApplicationContext(),"Item Added Successfully",Toast.LENGTH_SHORT).show();

                    dialog.dismiss();
                    responseObjects1 = new ArrayList<>();
                    responseObjects = LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().getTask();
                    for (ItemResponseObject itemResponseObject : responseObjects){
                        ItemResponseObject object = new ItemResponseObject(itemResponseObject.getId(),itemResponseObject.getItemCode(),itemResponseObject.getItemName(),itemResponseObject.getPrice(),itemResponseObject.getQty(),itemResponseObject.getLineTotal(),"");
                        responseObjects1.add(object);
                    }
                    _listViewAdapter.setList(responseObjects1);
                    _listViewAdapter.notifyDataSetChanged();
                }
            });

        });
    }

    private void moveDatabaseFrom1(int id,String etItemCode, String etItem, String etPrice, String etQty, String etLineTotal) {
        ItemResponseObject itemResponseObject = new ItemResponseObject(id,etItemCode,etItem,etPrice,etQty,etLineTotal,"");
        LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().insertTask(itemResponseObject);
    }

    @Override
    public void onItemClicked(int position, ItemResponseObject _model) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.update_item, null);

        up_item_code = dialogView.findViewById(R.id.update_item_code);
        up_item_name = dialogView.findViewById(R.id.update_item_name);
        up_price = dialogView.findViewById(R.id.update_price);
        up_qty = dialogView.findViewById(R.id.update_qty);
        up_line_total = dialogView.findViewById(R.id.update_line_total);
        up_item = dialogView.findViewById(R.id.update_Item);

        up_item_code.setText(_model.getItemCode());
        up_item_name.setText(_model.getItemName());
        up_price.setText(_model.getPrice());
        up_qty.setText(_model.getQty());
        up_line_total.setText(_model.getLineTotal());
        up_item_code.setEnabled(false);
        up_item_name.setEnabled(false);
        up_price.setEnabled(false);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        dialog.show();

        appViewModel.fetchItemData();
        itemModelList = new ArrayList<>();
        appViewModel.getItemData().observe(this,itemModel -> {
            itemModelList.clear();
            itemModelList.addAll(itemModel.getResponseObject());
            itemDataAdapter = new ItemDataAdapter(this,R.layout.spinner_item_layout,itemModelList);
            up_item_code.setAdapter(itemDataAdapter);
            itemDataAdapter.notifyDataSetChanged();
        });

        up_item_code.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                up_item_name.setText(itemModelList.get(position).getItemName());
                up_item_name.setEnabled(false);
                up_price.setEnabled(false);
                Log.e("TAG_etItemName",up_item_name.getText().toString());
                up_price.setText(itemModelList.get(position).getPrice());
                Log.e("TAG_etPrice",up_price.getText().toString());
                up_item_name.setClickable(false);
                up_price.setClickable(false);
            }
        });

        up_qty.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String priceText = up_price.getText().toString();
                Log.e("Tag_etPrice",up_price+"");
                String qtyText = up_qty.getText().toString();
                Log.e("Tag_etQty",up_qty+"");
                if (!priceText.isEmpty() && !qtyText.isEmpty()) {
                    double price = Double.parseDouble(priceText);
                    int qty = Integer.parseInt(qtyText);
                    up_line_total.setText(String.valueOf(price * qty));
                    Log.e("Tag_etLineTotal",up_line_total+"");
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        up_item.setOnClickListener(view -> {
            String et_ItemCode = up_item_code.getText().toString();
            String et_Item = up_item_name.getText().toString();
            String et_Price = up_price.getText().toString();
            String et_Qty = up_qty.getText().toString();
            String et_LineTotal = up_line_total.getText().toString();

            if (TextUtils.isEmpty(et_ItemCode)){
                up_item_code.setError("Select the ItemCode");
                return;
            }
            if (TextUtils.isEmpty(et_Item)){
                up_item_name.setError("Select the ItemName");
                return;
            }
            if (TextUtils.isEmpty(et_Price)){
                up_price.setError("Enter the Price");
                return;
            }
            if (TextUtils.isEmpty(et_Qty)){
                up_qty.setError("Enter the Qty");
                return;
            }
            if (TextUtils.isEmpty(et_LineTotal)){
                up_line_total.setError("Enter the LineTotal");
                return;
            }
            updateDetails(_model.getId(),et_Item,et_ItemCode,et_Price,et_Qty,et_LineTotal);
            /*Log.e("TAG_etItemCode",et_ItemCode+"");
            Log.e("TAG_etItem",et_Item+"");
            Log.e("TAG_etPrice",et_Price+"");
            Log.e("TAG_etQty",et_Qty+"");
            Log.e("TAG_etLineTotal",et_LineTotal+"");*/
            dialog.dismiss();
        });
    }

    private void updateDetails(int sl_No, String etItem, String etItemCode, String etPrice, String etQty, String etLineTotal) {
        LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().updateItem(etItemCode,etItem,etPrice,etQty,etLineTotal,sl_No);
        responseObjects1 = new ArrayList<>();
        responseObjects = LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().getTask();
        for (ItemResponseObject itemResponseObject : responseObjects){
            ItemResponseObject object = new ItemResponseObject(itemResponseObject.getId(),itemResponseObject.getItemCode(),itemResponseObject.getItemName(),itemResponseObject.getPrice(),itemResponseObject.getQty(),itemResponseObject.getLineTotal(),"");
            responseObjects1.add(object);
        }
        _listViewAdapter.setList(responseObjects1);
        _listViewAdapter.notifyDataSetChanged();
    }

    @Override
    public void onItemDelete(int position, ItemResponseObject _itemViewResponseObject) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Item Delete");
        builder.setMessage("Are you Sure Delete");
        builder.setPositiveButton("Yes", (dialog, which) -> {
            deleteDetails(_itemViewResponseObject);
            dialog.dismiss();
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Toast.makeText(getApplicationContext(),"Cancel The Item",Toast.LENGTH_LONG).show();
                dialog.dismiss();
            }
        });
        builder.show();
    }

    private void deleteDetails(ItemResponseObject listViewResponseObject) {
        LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().deleteItem(listViewResponseObject.getId());
        responseObjects1 = new ArrayList<>();
        responseObjects = LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().getTask();
        for (ItemResponseObject itemResponseObject : responseObjects){
            ItemResponseObject object = new ItemResponseObject(itemResponseObject.getId(),itemResponseObject.getItemCode(),itemResponseObject.getItemName(),itemResponseObject.getPrice(),itemResponseObject.getQty(),itemResponseObject.getLineTotal(),"");
            responseObjects1.add(object);
        }
        _listViewAdapter.setList(responseObjects1);
        _listViewAdapter.notifyDataSetChanged();
    }

    public void OnGetSuccess(String statusMessage, Context context) {
        Toast.makeText(context, statusMessage, Toast.LENGTH_SHORT).show();
    }

    public void postSuccess(String statusMessage, Context context) {
        Toast.makeText(context, statusMessage, Toast.LENGTH_SHORT).show();
        Intent i = new Intent(context, FindActivity.class);
        context.startActivity(i);
        finish();
    }

    public void postFailed(String string, Context context) {
        Toast.makeText(context, string, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        Intent i = new Intent(ItemListActivity.this,FindActivity.class);
        startActivity(i);
        finish();
        super.onBackPressed();
    }
}

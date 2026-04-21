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
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.cov.orderbooking.Activity.adapter.CustomerDataAdapter;
import com.cov.orderbooking.Activity.adapter.FindViewAdapter;
import com.cov.orderbooking.Activity.adapter.ItemDataAdapter;
import com.cov.orderbooking.Activity.adapter.ListViewAdapter;
import com.cov.orderbooking.Config.DateUtils;
import com.cov.orderbooking.Model.customer.Response;
import com.cov.orderbooking.Model.item.ResponseObject;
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

public class MainActivity extends AppCompatActivity implements ListViewAdapter.Callback {

    String myPreference = "myPref";
    SharedPreferences sharedPreferences;
    MaterialButton btn_Add, btn_NewItem,btn_List,up_item,btn_Find;
    ImageView  _logOut;
    TextInputEditText etRemarks,etDate,etPrice,etQty,etItemName,etLineTotal,up_price,up_qty,up_item_name,up_line_total,find_etDate;
    RecyclerView recyclerView,cus_RecyclerView;
    LinearLayoutManager linearLayoutManager;
    MaterialAutoCompleteTextView atCustomer,atItem,up_item_code;
    AppViewModel appViewModel;
    AppRepository appRepository;
    private static MainActivity instance;
    Context context;
    ApiService apiService;
    ArrayList<Response> customerModelList;
    ArrayList<ResponseObject> itemModelList;
    List<ItemResponseObject> responseObjects;
    List<ItemResponseObject> responseObjects1;
    List<LineModel> lineModels;
    List<HeaderModel> headerModels;
    CustomerDataAdapter customerDataAdapter;
    ItemDataAdapter itemDataAdapter;
    ListViewAdapter listViewAdapter;
    FindViewAdapter findViewAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        sharedPreferences  = getApplicationContext().getSharedPreferences(myPreference, Context.MODE_PRIVATE);
        // atCustomer.set
        apiService = ApiUtils.getApiService(this);
        appViewModel = new AppViewModel(getApplication(),this);

        btn_Add = findViewById(R.id.btn_approve);
        btn_NewItem = findViewById(R.id.btn_add);
        btn_Find = findViewById(R.id.btn_find);
        etRemarks = findViewById(R.id.remarks_edit);
        etDate = findViewById(R.id.currentDate);
        recyclerView = findViewById(R.id.document_list1);
        atCustomer = findViewById(R.id.set_cnp);
        _logOut = findViewById(R.id.logout);

        linearLayoutManager = new LinearLayoutManager(getApplicationContext());
        recyclerView.setLayoutManager(linearLayoutManager);
        listViewAdapter = new ListViewAdapter(this,new ArrayList<>());
        recyclerView.setAdapter(listViewAdapter);
        listViewAdapter.setOnClick(this);
        responseObjects1 = new ArrayList<>();
        LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().deleteAll();
        responseObjects = LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().getTask();
        for (ItemResponseObject itemResponseObject : responseObjects){
                //ItemResponseObject object = new ItemResponseObject(itemResponseObject.getId(),itemResponseObject.getItemCode(),itemResponseObject.getItemName(),itemResponseObject.getPrice(),itemResponseObject.getQty(),itemResponseObject.getLineTotal());
                responseObjects1.add(itemResponseObject);
        }

        listViewAdapter.setList(responseObjects1);
        listViewAdapter.notifyDataSetChanged();
        // Room DataBase
        RoomDatabase.Callback callback = new RoomDatabase.Callback() {
            @Override
            public void onCreate(@NonNull SupportSQLiteDatabase db) {
                super.onCreate(db);
            }

            @Override
            public void onOpen(@NonNull SupportSQLiteDatabase db) {
                super.onOpen(db);
            }
        };

        // Initialize Page
        initPage();
    }

    private void initPage() {
        newItemMethod();
        postMethod();
        appViewModel.fetchCustomerData();
        customerModelList = new ArrayList<>();
        appViewModel.getCustomerData().observe(this, customerModel -> {
            customerModelList.clear();
            customerModelList.addAll(customerModel.getResponseObject());
            customerDataAdapter = new CustomerDataAdapter(this,R.layout.spinner_customer_layout,customerModelList);
            atCustomer.setAdapter(customerDataAdapter);
            customerDataAdapter.notifyDataSetChanged();
        });

        etDate.setOnClickListener(view -> {
            datePicker();
        });

        btn_Find.setOnClickListener(view -> {
            findScreenNavigate();
        });

        _logOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });
    }

    private void logout() {
        new AlertDialog.Builder(this)
                .setMessage("Are you sure you want to exit?")
                .setCancelable(false)
                .setPositiveButton("Yes", (dialog, id) -> {
                    Intent i = new Intent(MainActivity.this, LoginActivity.class);
                    sharedPreferences.edit().clear().apply();
                    LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().deleteAll();
                    startActivity(i);
                    finish();
                    finish();
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void findScreenNavigate() {
        Intent i = new Intent(MainActivity.this, FindActivity.class);
        startActivity(i);
        finish();
    }

    // Date Picker Method
    private void datePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, monthOfYear, dayOfMonth) -> {
            etDate.setText(String.format("%02d", dayOfMonth) + "-" + String.format("%02d", (monthOfYear + 1)) + "-" + year1);
        }, year, month, day);
        Log.e("TAG_etDate",etDate+"");
        datePickerDialog.show();
    }

    private void postMethod() {
        btn_Add.setOnClickListener(view -> {
            String remarks = etRemarks.getText().toString();
            String date = etDate.getText().toString();
            String customer = atCustomer.getText().toString();
            String customerCode = "";
            for(Response response: customerModelList){
                if(response.getCustomerName().equals(customer)){
                    customerCode = response.getCustomerCode();
                }
            }

            if (TextUtils.isEmpty(remarks)){
                etRemarks.setError("Remarks is Required");
                return;
            }
            if (TextUtils.isEmpty(date)){
                etDate.setError("Date is Required");
                return;
            }
            if (TextUtils.isEmpty(customer)){
                atCustomer.setError("select the customer");
                return;
            }
            postDetails(remarks,date,customer, customerCode);
        });
    }

    private void postDetails(String remarks, String date, String customer, String customerCode) {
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
        Log.e("Date",DateUtils.convertDateFormat10(date)+"");
        headerModel.setCustomerCode(customerCode);
        headerModel.setCustomerName(customer);
        headerModel.setLine(lineModels);
        headerModel.setDocNum(0);
        headerModel.setDocEntry("");
        headerModel.setLoggedUser(sharedPreferences.getString("LoggedUser",""));
        headerModel.setDocTotal(doc_Total+"");
        headerModel.setCreatedDate(DateUtils.currentDateYYYY());
        headerModel.setUpdatedDate(DateUtils.currentDateYYYY());
        appViewModel.postOrder();
        appViewModel.postOrderData(headerModel);
    }

    private void newItemMethod() {
        btn_NewItem.setOnClickListener(view -> {
            String atCustomer1 = atCustomer.getText().toString();
            String et_Date = etDate.getText().toString();
            if (TextUtils.isEmpty(atCustomer1)){
                atCustomer.setError("Please select the Customer");
                return;
            }
            if (TextUtils.isEmpty(et_Date)){
                etDate.setError("Please select the Date");
                return;
            }
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            View dialogView = getLayoutInflater().inflate(R.layout.add_item, null);

            atItem = dialogView.findViewById(R.id.item_code);
            etItemName = dialogView.findViewById(R.id.item_name);
            etPrice = dialogView.findViewById(R.id.price);
            etQty = dialogView.findViewById(R.id.qty);
            etLineTotal = dialogView.findViewById(R.id.line_total);
            btn_List = dialogView.findViewById(R.id.btn_item);

            appViewModel.fetchItemData();
            itemModelList = new ArrayList<>();
            appViewModel.getItemData().observe(this,itemModel -> {
                itemModelList.clear();
                itemModelList.addAll(itemModel.getResponseObject());
                itemDataAdapter = new ItemDataAdapter(this,R.layout.spinner_item_layout,itemModelList);
                atItem.setAdapter(itemDataAdapter);
                itemDataAdapter.notifyDataSetChanged();
            });

            atItem.setOnItemClickListener(new AdapterView.OnItemClickListener() {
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
                        etLineTotal.setText(String.valueOf(price * qty));
                        Log.e("Tag_etLineTotal",etLineTotal+"");
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {

                }
            });

            builder.setView(dialogView);
            AlertDialog dialog = builder.create();
            dialog.show();

            btn_List.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                        String et_ItemCode = atItem.getText().toString();
                        String et_Item = etItemName.getText().toString();
                        String et_Price = etPrice.getText().toString();
                        String et_Qty = etQty.getText().toString();
                        String et_LineTotal = etLineTotal.getText().toString();

                    if (TextUtils.isEmpty(et_ItemCode)){
                        atItem.setError("Select the ItemCode");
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
                        etLineTotal.setError("Enter the LineTotal");
                        return;
                    }
                    saveDetails(0,et_ItemCode,et_Item,et_Price,et_Qty,et_LineTotal);
                    Toast.makeText(getApplicationContext(),"Item Added Successfully",Toast.LENGTH_SHORT).show();

                    dialog.dismiss();
                    responseObjects1 = new ArrayList<>();
                    responseObjects = LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().getTask();
                    for (ItemResponseObject itemResponseObject : responseObjects){
                        ItemResponseObject object = new ItemResponseObject(itemResponseObject.getId(),itemResponseObject.getItemCode(),itemResponseObject.getItemName(),itemResponseObject.getPrice(),itemResponseObject.getQty(),itemResponseObject.getLineTotal(),"");
                        responseObjects1.add(object);
                    }
                    listViewAdapter.setList(responseObjects1);
                    listViewAdapter.notifyDataSetChanged();
                }
            });

        });
    }

    public static  MainActivity getInstance(){
        return instance;
    }

    private void saveDetails(int id,String etItemCode, String etItem, String etPrice, String etQty, String etLineTotal) {
        ItemResponseObject itemResponseObject = new ItemResponseObject(id,etItemCode,etItem,etPrice,etQty,etLineTotal,"");
        LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().insertTask(itemResponseObject);
    }

    public void postSuccess(String statusMessage, Context context) {
        Toast.makeText(context, statusMessage, Toast.LENGTH_SHORT).show();
        Intent int_ = new Intent(context, MainActivity.class);
        context.startActivity(int_);
        finish();
    }



    @Override
    public void onClickEdit(int position, ItemResponseObject model) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.update_item,null);

        up_item_code = dialogView.findViewById(R.id.update_item_code);
        up_item_name = dialogView.findViewById(R.id.update_item_name);
        up_price = dialogView.findViewById(R.id.update_price);
        up_qty = dialogView.findViewById(R.id.update_qty);
        up_line_total = dialogView.findViewById(R.id.update_line_total);
        up_item = dialogView.findViewById(R.id.update_Item);

        up_item_code.setText(model.getItemCode());
        up_item_name.setText(model.getItemName());
        up_price.setText(model.getPrice());
        up_qty.setText(model.getQty());
        up_line_total.setText(model.getLineTotal());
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

        up_item.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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
                updateDetails(model.getId(),et_Item,et_ItemCode,et_Price,et_Qty,et_LineTotal);
                Log.e("TAG_etItemCode1",et_ItemCode+"");
                Log.e("TAG_etItem",et_Item+"");
                Log.e("TAG_etPrice",et_Price+"");
                Log.e("TAG_etLineTotal",et_LineTotal+"");
                Toast.makeText(getApplicationContext(),"Item Updated Successfully",Toast.LENGTH_SHORT).show();
                dialog.dismiss();

            }
        });

    }

    private void updateDetails(int sl_No1,String etItem, String etItemCode, String etPrice, String etQty,String etLineTotal) {
        LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().updateItem(etItemCode,etItem,etPrice,etQty,etLineTotal,sl_No1);
        responseObjects1 = new ArrayList<>();
        responseObjects = LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().getTask();
        for (ItemResponseObject itemResponseObject : responseObjects){
            ItemResponseObject object = new ItemResponseObject(itemResponseObject.getId(),itemResponseObject.getItemCode(),itemResponseObject.getItemName(),itemResponseObject.getPrice(),itemResponseObject.getQty(),itemResponseObject.getLineTotal(),"");
            responseObjects1.add(object);
        }
        listViewAdapter.setList(responseObjects1);
        listViewAdapter.notifyDataSetChanged();
    }

    @Override
    public void onClickDelete(int position, ItemResponseObject model) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Item Delete");
        builder.setMessage("Are you Sure Delete");
        builder.setPositiveButton("Yes", (dialog, which) -> {
            deleteDetails(model);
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

    private void deleteDetails(ItemResponseObject model) {
        LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().deleteItem(model.getId());
        responseObjects1 = new ArrayList<>();
        responseObjects = LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().getTask();
        for (ItemResponseObject itemResponseObject : responseObjects){
            ItemResponseObject object = new ItemResponseObject(itemResponseObject.getId(),itemResponseObject.getItemCode(),itemResponseObject.getItemName(),itemResponseObject.getPrice(),itemResponseObject.getQty(),itemResponseObject.getLineTotal(),"");
            responseObjects1.add(object);
        }
        listViewAdapter.setList(responseObjects1);
        listViewAdapter.notifyDataSetChanged();
    }

    public void postFailed(String string, Context context) {
        Toast.makeText(context, string, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        Intent I = new Intent(MainActivity.this,LoginActivity.class);
        LocalDataBase.getInstance(getApplicationContext()).getLocalSaveDao().deleteAll();
        startActivity(I);
        finish();
        super.onBackPressed();
    }
}
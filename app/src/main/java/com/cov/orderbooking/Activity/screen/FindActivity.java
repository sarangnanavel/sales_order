package com.cov.orderbooking.Activity.screen;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.cov.orderbooking.Activity.adapter.FindViewAdapter;
import com.cov.orderbooking.Config.DateUtils;
import com.cov.orderbooking.Model.Find.FindResponse;
import com.cov.orderbooking.Model.Find.FindResponseObject;
import com.cov.orderbooking.Model.listView.ListViewResponseObject;
import com.cov.orderbooking.R;
import com.cov.orderbooking.RoomDb.ItemResponseObject;
import com.cov.orderbooking.RoomDb.LocalDataBase;
import com.cov.orderbooking.Service.ApiService;
import com.cov.orderbooking.Service.ApiUtils;
import com.cov.orderbooking.Utils.PdfGenerator;
import com.cov.orderbooking.Utils.PdfViewer;
import com.cov.orderbooking.ViewModel.AppViewModel;
import com.google.android.material.textfield.TextInputEditText;
import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class FindActivity extends AppCompatActivity implements FindViewAdapter.Callback {

    TextInputEditText  etDate;
    SharedPreferences sharedPreferences;
    Button btn_Load;
    RecyclerView cus_RecyclerView;
    AppViewModel appViewModel;
    ApiService apiService;
    LinearLayoutManager linearLayoutManager;
    FindViewAdapter findViewAdapter;
    List<FindResponseObject> responseObjects = new ArrayList<>();
    FindResponseObject _findResponse;
    List<ListViewResponseObject>  _listViewResponseObjectList = new ArrayList<>();
    List<ItemResponseObject> responseObjects1;
    File _pdfFile;
    private static final int STORAGE_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_list);
        appViewModel = new AppViewModel(getApplication(),this);

        // TextField Calling
        etDate = findViewById(R.id.datePicker);
        btn_Load = findViewById(R.id.btn_loadList);
        cus_RecyclerView = findViewById(R.id.cus_List);

        // Layout DataSet
        linearLayoutManager = new LinearLayoutManager(this);
        cus_RecyclerView.setLayoutManager(linearLayoutManager);
        findViewAdapter = new FindViewAdapter(this,new ArrayList<>());
        cus_RecyclerView.setAdapter(findViewAdapter);
        findViewAdapter.setOnClick(this);
        findViewAdapter.notifyDataSetChanged();

        // Initialize Page
        initPage();

    }

    private void initPage() {
        etDate.setOnClickListener(view -> {
            datePicker();
        });
        etDate.requestFocus();
        btn_Load.setOnClickListener(view -> {
            if (String.valueOf(etDate.getText()).isEmpty()){
                Toast.makeText(this, "Please Select Date", Toast.LENGTH_SHORT).show();
            }else {
                appViewModel.fetchFindData(DateUtils.convertDateFormat10(etDate.getText().toString()));
                appViewModel.findOrder().observe(this,findResponse -> {
                    responseObjects = findResponse.getResponseObject();
                    findViewAdapter.setList(responseObjects);
                    findViewAdapter.notifyDataSetChanged();
                });
            }
        });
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

    public void OnGetSuccess(String statusMessage, Context context) {
        Toast.makeText(context, statusMessage, Toast.LENGTH_SHORT).show();
    }

    public void OnGetFailed(String message, Context context) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onItemClicked(int position, FindResponseObject _findModel) {
            Intent intent = new Intent(FindActivity.this, ItemListActivity.class);
            intent.putExtra("docEntry",_findModel.getDocEntry().toString());
            intent.putExtra("customerCode",_findModel.getCustomerCode());
            intent.putExtra("docNum",_findModel.getDocNum());
            intent.putExtra("customerName",_findModel.getCustomerName());
            intent.putExtra("docDate",_findModel.getDocDate());
            startActivity(intent);
            finish();
    }

    @Override
    public void onItemView(int position, FindResponseObject __findResponseObject) {
        appViewModel.fetchPDFViewData(__findResponseObject.getDocEntry().toString(),__findResponseObject);
        Log.e("Find_docEntry",__findResponseObject.getDocEntry()+"");
    }

    @Override
    public void onBackPressed() {
        Intent i = new Intent(FindActivity.this,MainActivity.class);
        startActivity(i);
        finish();
        super.onBackPressed();
    }

    public void OnGetPdfSuccess(List<ListViewResponseObject> _listViewResponseObject, FindResponseObject _find, Context context) {
        _pdfFile = PdfGenerator.generatePdf(context, _find,_listViewResponseObject,"salesOrder.pdf");
        Intent _intent = new Intent(context, PdfViewer.class);
        _intent.putExtra("pdfFile", _pdfFile);
        context.startActivity(_intent);
        /*finish();*/
    }
}

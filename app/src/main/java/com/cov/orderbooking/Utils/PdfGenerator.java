package com.cov.orderbooking.Utils;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;

import androidx.core.content.FileProvider;

import com.cov.orderbooking.Model.Find.FindResponseObject;
import com.cov.orderbooking.Model.listView.ListViewResponseObject;
import com.cov.orderbooking.RoomDb.ItemResponseObject;
import com.cov.orderbooking.RoomDb.LocalDataBase;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class PdfGenerator {
    public static File generatePdf(Context context, FindResponseObject _findResponseObject,List<ListViewResponseObject> _listViewResponseObjectList, String fileName){

        File pdfFile = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "SalesOrder.pdf");
        try {
            PdfWriter _pdfWriter = new PdfWriter(pdfFile);
            PdfDocument _pdfDocument = new PdfDocument(_pdfWriter);
            Document _document = new Document(_pdfDocument);

            // Title
            _document.add(new Paragraph("Sales Order").setFontSize(40).setBold().setTextAlignment(TextAlignment.CENTER).setFontColor(ColorConstants.BLUE));

            float[] _columnWidths = {250F, 250f};
            Table __table = new Table(_columnWidths);
            // Header Info
            __table.addCell(new Cell().add(new Paragraph("Customer Code: " + _findResponseObject.getCustomerCode()))
                    .setBorder(null).setFontSize(15)); // Left side

            __table.addCell(new Cell().add(new Paragraph("Customer Name: " + _findResponseObject.getCustomerName()))
                    .setBorder(null).setFontSize(15).setTextAlignment(TextAlignment.RIGHT)); // Right Side
            _document.add(__table);
            _document.add(new Paragraph("Document Date: " + _findResponseObject.getDocDate()).setFontSize(15).setTextAlignment(TextAlignment.CENTER));
            _document.add(new Paragraph("\n"));

            // Create Table with Column Widths
            float[] columnWidths = {50f,100f, 150f, 50f, 75f, 75f};
            Table _table = new Table(columnWidths);

            // Table Header Row
            _table.addCell(new Cell().add(new Paragraph("S.No").setBold()).setTextAlignment(TextAlignment.CENTER).setBackgroundColor(ColorConstants.LIGHT_GRAY));
            _table.addCell(new Cell().add(new Paragraph("Item Code").setBold()).setTextAlignment(TextAlignment.CENTER).setBackgroundColor(ColorConstants.LIGHT_GRAY));
            _table.addCell(new Cell().add(new Paragraph("Item Name").setTextAlignment(TextAlignment.CENTER).setBold()).setBackgroundColor(ColorConstants.LIGHT_GRAY));
            _table.addCell(new Cell().add(new Paragraph("Price").setTextAlignment(TextAlignment.CENTER).setBold()).setBackgroundColor(ColorConstants.LIGHT_GRAY));
            _table.addCell(new Cell().add(new Paragraph("Qty").setTextAlignment(TextAlignment.CENTER).setBold()).setBackgroundColor(ColorConstants.LIGHT_GRAY));
            _table.addCell(new Cell().add(new Paragraph("Line Total").setTextAlignment(TextAlignment.CENTER).setBold()).setBackgroundColor(ColorConstants.LIGHT_GRAY));

            // Line Items Data
            int count = 1;
            for( ListViewResponseObject __findResponseObject :  _listViewResponseObjectList){
                ItemResponseObject itemResponseObject = new ItemResponseObject(0,__findResponseObject.getItemCode(),__findResponseObject.getItemName(),__findResponseObject.getQty(),__findResponseObject.getPrice(),__findResponseObject.getLineTotal(),"");
                LocalDataBase.getInstance(context).getLocalSaveDao().getTask();
                _table.addCell(new Cell().add(new Paragraph(count+"").setTextAlignment(TextAlignment.CENTER).setBold()));
                _table.addCell(new Cell().add(new Paragraph(itemResponseObject.getItemCode()).setTextAlignment(TextAlignment.CENTER)));
                _table.addCell(new Cell().add(new Paragraph(itemResponseObject.getItemName()).setTextAlignment(TextAlignment.CENTER)));
                _table.addCell(new Cell().add(new Paragraph(String.valueOf(itemResponseObject.getQty())).setTextAlignment(TextAlignment.CENTER)));
                _table.addCell(new Cell().add(new Paragraph(String.valueOf(itemResponseObject.getPrice())).setTextAlignment(TextAlignment.CENTER)));
                _table.addCell(new Cell().add(new Paragraph(String.valueOf(itemResponseObject.getLineTotal())).setTextAlignment(TextAlignment.CENTER)));
                _document.add(new Paragraph("\n"));
                count++;
            }
            _table.addCell(new Cell(1,4).add(new Paragraph("")).setBorder(null));
            _table.addCell(new Cell(1,5).add(new Paragraph("Total :" + _findResponseObject.getDocTotal())).setBold().setTextAlignment(TextAlignment.CENTER));
           // _table.addCell(new Cell(1,6).add(new Paragraph(String.valueOf(_findResponseObject.getDocTotal()))).setBold().setTextAlignment(TextAlignment.JUSTIFIED));
            _document.add(_table);
            _document.close();
            return pdfFile;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}

package com.example.tichdiemnhathuoc;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.icu.text.SimpleDateFormat;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.MenuItemCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.database.sqlite.SQLiteDatabase;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.tichdiemnhathuoc.Object.DanhSachDonHang;
import com.example.tichdiemnhathuoc.Object.DonHang;
import com.example.tichdiemnhathuoc.Object.KhachHang;
import com.example.tichdiemnhathuoc.Object.LichSuDungDiem;

import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import android.widget.AdapterView;
import android.widget.SimpleAdapter;
//import android.widget.Toolbar;
import androidx.appcompat.widget.Toolbar;


public class MainActivity extends AppCompatActivity {
    private DBHandler dbHandler;
//    private Toolbar toolbar;
    private SQLiteDatabase database;
    TextView textViewTongDiemKH, textViewTongDiem;
    EditText editTextSDT, editTextTenKH, editTextLoaiThuoc, editTextSoTienDongHang, editTextDiemTruLuu;
    CheckBox checkBoxDungDiem, checkBoxDungDiemLuu;
    ListView listViewKhachHang;
    ArrayAdapter mAdapter;
    EditText editTextSDTTK;
    EditText editTextTenKHTK;
    boolean updateKH = false;
    long idKhachHang = 0;
    long diemTruMax = 0;
    Integer[] danhSachDiem = { 1000, 2000, 3000, 4000, 5000, 6000, 7000, 8000, 9000, 10000};
    private InputStream inputStream;

//    @Override
//    public boolean onOptionsItemSelected(MenuItem item) {
//        // Handle item selection
//        switch (item.getItemId()) {
//            case R.id.item1:
//                //addSomething();
//                return true;
//            case R.id.item2:
//                //startSettings();
//                return true;
//            default:
//                return super.onOptionsItemSelected(item);
//        }
//    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        try {
            super.onCreate(savedInstanceState);
//            setContentView(R.layout.main);

//            Toolbar myToolbar = (Toolbar) findViewById(R.id.my_toolbar);
//            setSupportActionBar(myToolbar);
//            myToolbar.showOverflowMenu();

            pickFileLauncher = registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    new ActivityResultCallback<Uri>() {
                        @Override
                        public void onActivityResult(Uri uri) {
                            // Handle the returned Uri here
                            if (uri != null) {
                                handleSelectedFileUri(uri);
                            }
                        }
                    }
            );

            dbHandler = new DBHandler(this);
            database = dbHandler.getWritableDatabase();
//            dbHandler.onCreate(database);
//            dbHandler.onUpgrade(database, 1, 2);
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_main);
//            setContentView(R.layout.main);

            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });

            editTextSDTTK  = findViewById(R.id.editTextSDT);
            editTextTenKHTK = findViewById(R.id.editTextTenKH);
            textViewTongDiemKH = findViewById(R.id.textViewTongDiemKH);
            textViewTongDiem = findViewById(R.id.textViewTongDiem);
            checkBoxDungDiem = findViewById(R.id.checkBoxDungDiem);
            listViewKhachHang  = (ListView) findViewById(R.id.listViewKhachHang);


            Spinner spin = (Spinner) findViewById(R.id.spinner);
            ArrayAdapter<Integer> dataAdapter = new ArrayAdapter<Integer>(this, R.layout.spinner_list, danhSachDiem);
            dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spin.setAdapter(dataAdapter);
//            getAllDonHang();
//            getAllKH();

            getAllKhachHang();

            checkBoxDungDiem.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
//                    if(b){
//                        editTextDiemTru.setEnabled(b);
//                        Toast.makeText(MainActivity.this, "checkBoxDungDiem true", Toast.LENGTH_SHORT).show();
//                    }
//                    else{
//                        editTextDiemTru.setEnabled(b);
//                        Toast.makeText(MainActivity.this, "checkBoxDungDiem false", Toast.LENGTH_SHORT).show();
//                    }
                }
            });
            editTextSDTTK.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    System.out.printf("onFocusChange: ");
                    if (!hasFocus) {
                        String SDT = editTextSDTTK.getText().toString().trim();
                        System.out.printf("editTextSDTTK: " + SDT);
                        List<KhachHang> listKH = dbHandler.getKhachHangSDT(SDT);
//                        Toast.makeText(MainActivity.this, listKH.toString(), Toast.LENGTH_SHORT).show();
                        if(listKH.size() != 0){
                            getAllDonHang();
                            updateKH = true;
                            String TenKH = listKH.get(0).getTen();
                            idKhachHang= listKH.get(0).getId();
                            editTextTenKHTK.setText(TenKH);

                            long diemKhachHang = dbHandler.tinhDiemKhachHang(idKhachHang);
//                            textViewTongDiemKH.setText("Tổng điểm: " + String.valueOf(diemKhachHang));
                            textViewTongDiem.setText(String.valueOf(diemKhachHang));
                            setMauDiem(diemKhachHang);
                            diemTruMax = diemKhachHang;

                        }
                        else{
                            updateKH = false;
                            editTextTenKHTK.setText("");
                        }
                    }
                    else{
                    }
                }
            });

        } catch (Exception ex){
            System.out.println(ex);
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.option_menu, menu);
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle item selection
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            // Handle search action
            return true;
        } else if (id == R.id.action_search) {
            // Handle settings action
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void alertDialogBackup() {
        AlertDialog.Builder dialog=new AlertDialog.Builder(this);
        dialog.setMessage("Bạn có chắc chắn muốn thực hiện?");
        dialog.setTitle("Sao lưu dữ liệu");
        dialog.setPositiveButton("Có",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int which) {
//                        Toast.makeText(getApplicationContext(),"Yes is clicked",Toast.LENGTH_LONG).show();
                        exportDB();
//                        Toast.makeText(getApplicationContext(),"Yes is clicked",Toast.LENGTH_LONG).show();
                    }
                });
        dialog.setNegativeButton("Không",new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
//                Toast.makeText(getApplicationContext(),"cancel is clicked",Toast.LENGTH_LONG).show();
            }
        });
        AlertDialog alertDialog=dialog.create();
        alertDialog.show();
    }


    private void alertDialogRestore() {
        AlertDialog.Builder dialog=new AlertDialog.Builder(this);
        dialog.setMessage("Bạn có chắc chắn muốn phục hồi dữ liệu? Nếu thực hiện dữ liệu hiện tại của bạn sẽ bị mất");
        dialog.setTitle("Phục hồi dữ liệu");
        dialog.setPositiveButton("Có",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int which) {
                        chooseFile();
                    }
                });
        dialog.setNegativeButton("Không",new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
//                Toast.makeText(getApplicationContext(),"cancel is clicked",Toast.LENGTH_LONG).show();
            }
        });
        AlertDialog alertDialog=dialog.create();
        alertDialog.show();
    }

    private void setMauDiem(long diemKhachHang){
        if (diemKhachHang > 1000){
            textViewTongDiem.setTextColor(Color.RED);
        }
        else{
            textViewTongDiem.setTextColor(Color.BLACK);
        }
    }

    private long addKhacHang(KhachHang kh){
        try {
           long idKhachHang = dbHandler.addKhachHang(kh);
           return idKhachHang;
        } catch (Exception ex)
        {
            System.out.println(ex);
            return 0;
        }
    }

//    private void getAllKH(){
//        List<KhachHang> listKH = dbHandler.getAllKhachHangs();
//        final ArrayList<String> list = new ArrayList<String>();
//
//        for (KhachHang e : listKH) {
//            list.add(e.getTen());
//        }
//        mAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, list);
//        listViewKhachHang.setAdapter(mAdapter);
//    }
//
    private void getAllDonHang(){
        System.out.printf("listDonHang DanhSachDonHang 1: ");
//        ArrayAdapter mAdapter1;
//        ArrayAdapter mAdapter2;
        try {
            String SDT = editTextSDTTK.getText().toString().trim();
            List<DanhSachDonHang> listDonHang = dbHandler.getDonHangSDT(SDT);
//            List<DanhSachDonHang> listDonHang = dbHandler.getDonHang();
            System.out.printf("listDonHang DanhSachDonHang: " + listDonHang);
            final ArrayList<String> list = new ArrayList<String>();

//            for (DanhSachDonHang e : listDonHang) {
//                list.add(e.getGiaTri1());
//            }
//            mAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, list);
//            listViewKhachHang.setAdapter(mAdapter);


            List<Map<String, String>> data = new ArrayList<Map<String, String>>();
            for (DanhSachDonHang e : listDonHang) {
                Map<String, String> datum = new HashMap<String, String>(2);
//                double amount = Double.parseDouble(e.getGiaTri2());
                datum.put("giaTri1", e.getGiaTri1());
//                datum.put("giaTri2", "Tổng tiền: " + String.format("%,.0f", amount));
                datum.put("giaTri2", e.getGiaTri2());
                data.add(datum);
            }
            SimpleAdapter adapter = new SimpleAdapter(this, data,
                    android.R.layout.simple_list_item_2,
                    new String[] {"giaTri1", "giaTri2"},
                    new int[] {android.R.id.text1,
                            android.R.id.text2});
            listViewKhachHang.setAdapter(adapter);
        }
        catch (Exception ex){
            Toast.makeText(this, ex.getMessage().toString(), Toast.LENGTH_SHORT).show();
            System.out.println(ex);
        }
    }

    private void getAllKhachHang(){
        try {
            List<DanhSachDonHang> listDonHang = dbHandler.getAllKhachHang();
            final ArrayList<String> list = new ArrayList<String>();

            List<Map<String, String>> data = new ArrayList<Map<String, String>>();
            for (DanhSachDonHang e : listDonHang) {
                Map<String, String> datum = new HashMap<String, String>(2);
                datum.put("giaTri1", e.getGiaTri1());
                datum.put("giaTri2", e.getGiaTri2());
                data.add(datum);
            }
            SimpleAdapter adapter = new SimpleAdapter(this, data,
                    android.R.layout.simple_list_item_2,
                    new String[] {"giaTri1", "giaTri2"},
                    new int[] {android.R.id.text1,
                            android.R.id.text2});
            listViewKhachHang.setAdapter(adapter);
        }
        catch (Exception ex){
            System.out.println(ex);
        }
    }

    public void buttonLuu(View view){
        String noiDungGuiZalo = "";
        editTextSDT  = (EditText) findViewById(R.id.editTextSDT);
        editTextTenKH  = (EditText) findViewById(R.id.editTextTenKH);
        editTextSoTienDongHang  = (EditText) findViewById(R.id.editTextSoTienDongHang);
        editTextLoaiThuoc  = (EditText) findViewById(R.id.editTextLoaiThuoc);
        checkBoxDungDiemLuu = findViewById(R.id.checkBoxDungDiem);
        Spinner mySpinner = (Spinner) findViewById(R.id.spinner);
//        String text = mySpinner.getSelectedItem().toString();

        String SDT = editTextSDT.getText().toString();
        String TenKH = editTextTenKH.getText().toString();
        String strSoTienDongHang = editTextSoTienDongHang.getText().toString();
        String diemTru = mySpinner.getSelectedItem().toString();
        Integer SoTienDonHang = 0;
        if(!strSoTienDongHang.trim().isEmpty()){
            SoTienDonHang = Integer.parseInt(strSoTienDongHang);
//            Toast.makeText(this, "strSoTienDongHang: " + strSoTienDongHang, Toast.LENGTH_SHORT).show();
        }
        String LoaiThuoc = editTextLoaiThuoc.getText().toString();

        if(SDT.trim().isEmpty()){
            Toast.makeText(this, "Số điện thoại trống", Toast.LENGTH_SHORT).show();
            return;
        }
        if(TenKH.trim().isEmpty()){
            Toast.makeText(this, "Tên khách hàng trống", Toast.LENGTH_SHORT).show();
            return;
        }
        if(strSoTienDongHang.trim().isEmpty()){
            Toast.makeText(this, "Tổng tiền đơn hàng trống", Toast.LENGTH_SHORT).show();
            return;
        }

        if(checkBoxDungDiem.isChecked() && diemTru.trim().isEmpty()){
            Toast.makeText(this, "Chưa nhập số điểm dùng", Toast.LENGTH_SHORT).show();
            return;
        }

        if(checkBoxDungDiem.isChecked()){
            long diemDung = Long.parseLong(diemTru);
            if(diemDung > diemTruMax){
                Toast.makeText(this, "Điểm trừ không được lớn hơn " + diemTruMax, Toast.LENGTH_SHORT).show();
                return;
            }
        }

        KhachHang kh = new KhachHang(1, TenKH, SDT);
        if(!updateKH){
            idKhachHang = addKhacHang(kh);
        }

        int soDiem = TinhDiem(SoTienDonHang);
        DonHang dh = new DonHang(1, (int)idKhachHang, new Date(), SoTienDonHang, soDiem, LoaiThuoc);
        dbHandler.addDonHang(dh, idKhachHang);

        if(checkBoxDungDiem.isChecked()){
            LichSuDungDiem lichSuDungDiem = new LichSuDungDiem(1, (int)idKhachHang, new Date(), Integer.parseInt(diemTru));
            dbHandler.addLichSuDungDiem(lichSuDungDiem, idKhachHang);
//            getAllDonHang();
            long soDiemHienTai = dbHandler.tinhDiemKhachHang(idKhachHang);
            noiDungGuiZalo = "Quý khách vừa được trừ thành công " + String.format("%,.0f", (Double.parseDouble(diemTru) * 10))  + " đồng tương đương với " + diemTru + " điểm vào đơn hàng. Số điểm còn lại của quý khách là " + soDiemHienTai + " điểm";
        }
        else{
            long soDonHang = dbHandler.tinhSoDonHang(idKhachHang);

            long soDiemHienTai = dbHandler.tinhDiemKhachHang(idKhachHang);
            if(soDiemHienTai < 1000){
                if(soDonHang == 1){
                    noiDungGuiZalo = "Quý khách " + SDT + " vừa tích thành công "+ soDiem +" điểm. Số điểm hiện tại của quý khách là "+ soDiemHienTai +" điểm. Khi tích đủ 1000 điểm quý khách sẽ được trừ 10.000 đồng vào đơn hàng tiếp theo";
                }
                else{
                    noiDungGuiZalo = "Quý khách vừa tích thành công "+ soDiem +" điểm. Số điểm hiện tại của quý khách là "+ soDiemHienTai +" điểm. Khi tích đủ 1000 điểm quý khách sẽ được trừ 10.000 đồng vào đơn hàng tiếp theo";
                }
            }
            else{
                if(soDonHang == 1){
                    noiDungGuiZalo = "Quý khách " + SDT + " vừa tích thành công "+ soDiem +" điểm. Số điểm hiện tại của quý khách là "+ soDiemHienTai +" điểm. Quý khách sẽ được trừ 10.000 đồng tương đương 1000 điểm vào đơn hàng tiếp theo";
                }
                else{
                    noiDungGuiZalo = "Quý khách vừa tích thành công "+ soDiem +" điểm. Số điểm hiện tại của quý khách là "+ soDiemHienTai +" điểm. Quý khách sẽ được trừ 10.000 đồng tương đương 1000 điểm vào đơn hàng tiếp theo";
                }
            }
        }


        copyToClipboard(noiDungGuiZalo);
        getAllDonHang();
        openZaloChatWithCustomer(SDT);
        editTextSDT.setText("");
        editTextTenKH.setText("");
        editTextSoTienDongHang.setText("");
        editTextLoaiThuoc.setText("");
//        textViewTongDiemKH.setText("Tổng điểm: ");
        checkBoxDungDiemLuu.setChecked(false);
        updateKH = false;

        getAllKhachHang();
    }

    public void buttonDSKH(View view){
        getAllKhachHang();
    }

    private int TinhDiem(int tienDonHang){
        int soDiem = tienDonHang;
        return soDiem;
    }

    private void openZaloChatWithCustomer(String sdt) {
        try{
//            String customerPhoneNumber = sdt; // Replace with actual number
//
//            // Create the Zalo deeplink
//            String zaloDeeplink = "https://zalo.me/" + customerPhoneNumber;
//
//            // Check if the Zalo app is installed
//            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(zaloDeeplink));
//            if (intent.resolveActivity(getPackageManager()) != null) {
//                startActivity(intent);
//            } else {
//                // Handle Zalo app not installed scenario
//                Toast.makeText(this, "Zalo app is not installed", Toast.LENGTH_SHORT).show();
//            }

            String url = "https://zalo.me/" + sdt;
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setData(Uri.parse(url));
            startActivity(i);
        }catch (Exception ex){

        }
    }

    private void copyToClipboard(String text){
        try{

            ClipboardManager clipboardManager = (ClipboardManager)
                    getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clipData = ClipData.newPlainText("nonsense_data", text);
            clipboardManager.setPrimaryClip(clipData);
        }catch (Exception ex){

        }
    }

    private final String folderSD = Environment.getExternalStorageDirectory() + "/Download";

    private final String dataName = "schoolManager";
    private final String dataPath = "//data//com.example.tichdiemnhathuoc//databases//";
    private final String data = dataPath + dataName;
    private void createFolder() {
        File sd = new File(folderSD);
        if (!sd.exists()) {
            sd.mkdir();
            System.out.println("create folder");
        } else {
            System.out.println("exits");
        }
    }

    /**
     * Copy database to sd card
     * name of file = database name + time when copy
     * When finish, we call onFinishExport method to send notify for activity
     */
    public void exportDB() {

        String error = null;
        try {

            createFolder();

            File sd = new File(folderSD);

            if (sd.canWrite()) {

                SimpleDateFormat formatTime = new SimpleDateFormat("yyyy_MM_dd__HH_mm_ss");
                String backupDBPath = dataName + "_" + formatTime.format(new Date());

                File currentDB = new File(Environment.getDataDirectory(), data);
                File backupDB = new File(sd, backupDBPath);

                if (currentDB.exists()) {
                    FileChannel src = new FileInputStream(currentDB).getChannel();
                    FileChannel dst = new FileOutputStream(backupDB).getChannel();
                    dst.transferFrom(src, 0, src.size());
                    src.close();
                    dst.close();
                    Toast.makeText(this, "Sao lưu dữ liệu thành công", Toast.LENGTH_SHORT).show();

                } else {
                    System.out.println("db not exist");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            error = "Error backup";
        }
    }

    private static final int PICK_FILE_REQUEST_CODE = 42;

    public void chooseFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*"); // Filter for all file types
        startActivityForResult(intent, PICK_FILE_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_FILE_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            if (data != null) {
                Uri uri = data.getData();
                // Use the uri to get the FileChannel (Step 3)
                openFileChannel(uri);
            }
        }
    }

    public void openFileChannel(Uri uri) {
        if (uri == null) return;

        try {
            // Use "rw" for read/write access, "r" for read-only
            ParcelFileDescriptor parcelFileDescriptor = getContentResolver().openFileDescriptor(uri, "rw");

            if (parcelFileDescriptor != null) {
                FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();
                // Create a FileInputStream (or FileOutputStream if writing)
                FileInputStream fileInputStream = new FileInputStream(fileDescriptor);
                FileChannel fileChannel = fileInputStream.getChannel();

                importDB(fileChannel);
                // Use the FileChannel for NIO operations
                // For example, reading into a ByteBuffer

                // IMPORTANT: The ParcelFileDescriptor must remain open as long as the FileChannel is in use.
                // Remember to close resources when finished:
                // fileChannel.close();
                // fileInputStream.close();
                // parcelFileDescriptor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private ActivityResultLauncher<String> pickFileLauncher;

    public void handleSelectedFileUri(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream != null) {
                //mportDB(inputStream);
                // Use the inputStream to read the file data
                // Example: read into a buffer, or process line by line
                // ... (e.g., copy to a local file or upload)
                inputStream.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("FilePicker", "Error reading file", e);
        }
    }

    public void importDB(FileChannel fileChannel) {

        try {
            File currentDB = new File(Environment.getDataDirectory(), data);//vi tri file database hien tai

            if (currentDB.exists()) {
                FileChannel dst = new FileOutputStream(currentDB).getChannel();
                dst.transferFrom(fileChannel, 0, fileChannel.size());
                fileChannel.close();
                dst.close();
                Toast.makeText(this, "Thêm dữ liệu thành công", Toast.LENGTH_SHORT).show();
            } else {
                System.out.println("db not exist");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void buttonBackup(View view){
//        exportDB();
        alertDialogBackup();
    }
    public void buttonRestore(View view){
//        chooseFile();
        alertDialogRestore();
    }

}
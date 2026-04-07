package com.example.myapplication;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Upload_page extends AppCompatActivity {

    Button select_button, save_button, return_button;
    EditText editText;
    TextView textView;
    String []file_content;
    String []text = {"**"};
    String paragraph = "";
    private int REQ_PDF = 21;
//    private String encodePDF;

    private final int CHOOSE_PDF_FROM_DEVICE = 1001;
    private static final String TAG = "Upload_page";
    String FILE_NAME = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_page);

        select_button = findViewById(R.id.select_button);
        save_button = findViewById(R.id.save_button);
        return_button = findViewById(R.id.return_button);
        editText = findViewById(R.id.edit_name);

        select_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                choosePdfFile();
                Intent chooseFile = new Intent(Intent.ACTION_GET_CONTENT);
                chooseFile.setType("application/pdf");
                chooseFile = Intent.createChooser(chooseFile, "choose a file");
                startActivityForResult(chooseFile, REQ_PDF);
                //System.out.println("hello!!! Look here");
            }
        });

        return_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Upload_page.this, Main_page.class));
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent resultData) {
        super.onActivityResult(requestCode, resultCode, resultData);
        extractTextPdfFile(resultData.getData());
    }

    InputStream inputStream;
    private void extractTextPdfFile(Uri uri){
        try{
            inputStream = Upload_page.this.getContentResolver().openInputStream(uri);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                StringBuilder stringBuilder = new StringBuilder();
                PdfReader pdfReader = null;
                try{
                    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP){
                        pdfReader = new PdfReader(inputStream);
                        int pages = pdfReader.getNumberOfPages();
                        Log.d(TAG, "pages :" + pages);
                        file_content = new String[pages];
                        //file_content = PdfTextExtractor.getTextFromPage(pdfReader, pages);
                        //editText.setText(file_content);
                        int i = 0, j = 1;
                        while (pages != 0){
                            file_content[i] = PdfTextExtractor.getTextFromPage(pdfReader, j);
                            i++;
                            j++;
                            pages--;
                        }
//                        for(int i = 1; i <= pages; i++){
//                            file_content[i] = PdfTextExtractor.getTextFromPage(pdfReader, i);
//                        }
//                        file_content[0] = PdfTextExtractor.getTextFromPage(pdfReader, 1);
//                        file_content[1] = PdfTextExtractor.getTextFromPage(pdfReader, 2);
                    }
                    pdfReader.close();
//                    StringBuffer sb = new StringBuffer();
//                    for(int i = 0; i < file_content.length; i++) {
//                        sb.append(file_content[i]);
//                    }
//                    str = sb.toString();
                    //runOnUiThread(() -> editText.setText(stringBuilder.toString()));
                } catch (IOException e) {
                    Log.d(TAG, "run :" + e.getMessage());
                }
            }
        }).start();
    }

    public void save(View view){
        String text = editText.getText().toString();
        FileOutputStream fileOutputStream = null;

        String book = text;
        String end = ".txt";
        FILE_NAME = text + end;

//        File dir = new File("/data/user/0/com.example.myapplication/files/");
//        File[] files = dir.listFiles();
//        int i = files.length;
//        String str = Integer.toString(i + 1);
//        for(int i = files.length; i > 0; i--){
//            if(files[i].isDirectory()) 判斷資料夾
//        }

        try {
            fileOutputStream = openFileOutput(FILE_NAME, MODE_PRIVATE);
//            ObjectOutputStream writeStream = new ObjectOutputStream(fileOutputStream);
//            writeStream.writeObject(file_content);
            for(String s : file_content){
                paragraph += s;
                fileOutputStream.write(s.getBytes());
            }
//            byte [] bytes = str.getBytes();
//            fileOutputStream.write(bytes);
            //textView.setText(file_content[0]);
            //fileOutputStream.write(file_content);
            editText.getText().clear();
            //Toast.makeText(this, "saved to " + getFilesDir() + "/" + FILE_NAME, Toast.LENGTH_LONG).show();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if(fileOutputStream != null){
                try {
                    fileOutputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        String email=((Globalclass)this.getApplication()).getEmail();
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(new Runnable() {
            String response = "";
            @Override
            public void run() {
                try {
                    URL url = new URL("http://10.0.2.2/big_project/save_book.php");
                    HttpURLConnection httpURLConnection = (HttpURLConnection)url.openConnection();
                    httpURLConnection.setRequestMethod("POST");
                    httpURLConnection.setDoOutput(true);
                    httpURLConnection.setDoInput(true);
                    OutputStream outputStream = httpURLConnection.getOutputStream();
                    BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(outputStream,"UTF-8"));
                    String data = URLEncoder.encode("email","UTF-8")+"="+URLEncoder.encode(email,"UTF-8")+"&"+
                            URLEncoder.encode("book","UTF-8")+"="+URLEncoder.encode(book,"UTF-8");
                    bufferedWriter.write(data);
                    bufferedWriter.flush();
                    bufferedWriter.close();
                    outputStream.close();
                    InputStream inputStream = httpURLConnection.getInputStream();
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream,"iso-8859-1"));
                    String responses = "";
                    String line ;
                    while ((line = bufferedReader.readLine())!=null)
                    {
                        responses+= line;
                    }
                    System.out.println(responses);
                    bufferedReader.close();
                    inputStream.close();
                    httpURLConnection.disconnect();
                    response =  responses;
                } catch (MalformedURLException e) {
                    e.printStackTrace();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if(response.equals("success")){
                            Toast.makeText(Upload_page.this, response, Toast.LENGTH_LONG).show();
                            startActivity(new Intent(Upload_page.this, Upload_page.class));
                        }
                        else{
                            Toast.makeText(Upload_page.this, response, Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }
        });
        ExecutorService executorService3 = Executors.newSingleThreadExecutor();
        executorService3.execute(new Runnable() {
            String response = "";
            @Override
            public void run() {
                URL url = null;
                try {
                    url = new URL("http://10.0.2.2/big_project/new_upload_string.php");
                    HttpURLConnection httpURLConnection = (HttpURLConnection)url.openConnection();
                    httpURLConnection.setRequestMethod("POST");
                    httpURLConnection.setDoOutput(true);
                    httpURLConnection.setDoInput(true);
                    OutputStream outputStream = httpURLConnection.getOutputStream();
                    BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(outputStream,"UTF-8"));
                    String data = URLEncoder.encode("email","UTF-8")+"="+URLEncoder.encode(email,"UTF-8")+"&"+
                            URLEncoder.encode("book","UTF-8")+"="+URLEncoder.encode(book,"UTF-8")+"&"+
                            URLEncoder.encode("paragraph","UTF-8")+"="+URLEncoder.encode(paragraph,"UTF-8");
                    Log.e("msg", data);
                    bufferedWriter.write(data);
                    bufferedWriter.flush();
                    bufferedWriter.close();
                    outputStream.close();
                    InputStream inputStream = httpURLConnection.getInputStream();
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream,"iso-8859-1"));
                    String responses = "";
                    String line ;
                    while ((line = bufferedReader.readLine())!=null)
                    {
                        responses+= line;
                    }
                    //System.out.println("lebron james"); 05/04
                    System.out.println(responses);
                    bufferedReader.close();
                    inputStream.close();
                    httpURLConnection.disconnect();
                    response =  responses;
                } catch (MalformedURLException | ProtocolException e) {
                    e.printStackTrace();
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if(response.equals("success")){
                            Log.e("msg", response);
                            startActivity(new Intent(Upload_page.this, Upload_page.class));
                        }
                        else{
                            Log.e("msg", response);
                        }
                    }
                });
            }
        });
        finish();
    }
}

package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Register_page extends AppCompatActivity {

    EditText enter_name, enter_email1, enter_password, enter_email2;
    Button back_button, register_button;
    String name, email, password, extra_email;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_page);

        enter_name = findViewById(R.id.name);
        enter_email1 = findViewById(R.id.email1);
        enter_password = findViewById(R.id.password);
        enter_email2 = findViewById(R.id.email2);
        back_button = findViewById(R.id.back_button);
        register_button = findViewById(R.id.register_button);

        back_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Register_page.this, Login_page.class));
            }
        });

        register_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(enter_name.getText().toString().isEmpty()){
                    enter_name.setError("不能為空");
                }
                if(enter_email1.getText().toString().isEmpty()){
                    enter_email1.setError("不能為空");
                }
                if(enter_password.getText().toString().isEmpty()){
                    enter_password.setError("不能為空");
                }
                else if(!enter_name.getText().toString().isEmpty()&&!enter_email1.getText().toString().isEmpty()&&!enter_password.getText().toString().isEmpty()){
                    Register(view);
                }
            }
        });
    }

    public void Register(View view){
        name = enter_name.getText().toString();
        email= enter_email1.getText().toString();
        password = enter_password.getText().toString();
        extra_email = enter_email2.getText().toString();
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(new Runnable() {
            String response = "";
            @Override
            public void run() {
                try {
                    URL url = new URL("http://10.0.2.2/big_project/register.php");
                    HttpURLConnection httpURLConnection = (HttpURLConnection)url.openConnection();
                    httpURLConnection.setRequestMethod("POST");
                    httpURLConnection.setDoOutput(true);
                    httpURLConnection.setDoInput(true);
                    OutputStream outputStream = httpURLConnection.getOutputStream();
                    BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(outputStream,"UTF-8"));
                    String data = URLEncoder.encode("name","UTF-8")+"="+URLEncoder.encode(name,"UTF-8")+"&"+
                            URLEncoder.encode("email","UTF-8")+"="+URLEncoder.encode(email,"UTF-8")+"&"+
                            URLEncoder.encode("password","UTF-8")+"="+URLEncoder.encode(password,"UTF-8")+"&"+
                            URLEncoder.encode("extra_email","UTF-8")+"="+URLEncoder.encode(extra_email,"UTF-8");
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
                    System.out.println("lebron james");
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
                        if(response .equals("register success")){
                            Toast.makeText(Register_page.this, response, Toast.LENGTH_LONG).show();
                            startActivity(new Intent(Register_page.this,Login_page.class));
                        }
                        else if(response .equals("account repeat")){
                            Toast.makeText(Register_page.this, response, Toast.LENGTH_LONG).show();
                            startActivity(new Intent(Register_page.this,Register_page.class));
                        }
                        else{
                            Toast.makeText(Register_page.this, response, Toast.LENGTH_LONG).show();
                            startActivity(new Intent(Register_page.this,Register_page.class));
                        }
                    }
                });
            }
        });
        finish();
    }
}
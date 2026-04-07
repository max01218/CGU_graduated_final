package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;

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

public class Login_page extends AppCompatActivity {

    EditText enter_email, enter_password;
    Button enter_button, google_button;
    TextView register_button;
    String email, password;
    GoogleSignInClient gsc;
    GoogleSignInOptions gso;

    private static int RC_SIGN_IN = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        enter_email = findViewById(R.id.enter_email);
        enter_password = findViewById(R.id.enter_password);
        enter_button = findViewById(R.id.enter_button);
        register_button = findViewById(R.id.register_textview);
        google_button = findViewById(R.id.google_button);

        register_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Login_page.this, Register_page.class));
            }
        });

        enter_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(enter_email.getText().toString().isEmpty()){
                    enter_email.setError("不能為空");
                }
                if(enter_password.getText().toString().isEmpty()){
                    enter_password.setError("不能為空");
                }
                else if(!enter_email.getText().toString().isEmpty()&&!enter_password.getText().toString().isEmpty()){
                    Login(view);
                }
            }
        });

        //-----------------------------google-----------------------------//
        gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();
        gsc = GoogleSignIn.getClient(this, gso);

        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);

        google_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Google_Login();
            }
        });
        //-----------------------------google-----------------------------//
    }

    public void Login(View view){
        email = enter_email.getText().toString();
        password = enter_password.getText().toString();
        ((Globalclass)this.getApplication()).setEmail(email);
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(new Runnable() {
            String response = "";
            @Override
            public void run() {
                try {
                    URL url = new URL("http://10.0.2.2/big_project/login.php");
                    HttpURLConnection httpURLConnection = (HttpURLConnection)url.openConnection();
                    httpURLConnection.setRequestMethod("POST");
                    httpURLConnection.setDoOutput(true);
                    httpURLConnection.setDoInput(true);
                    OutputStream outputStream = httpURLConnection.getOutputStream();
                    BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(outputStream,"UTF-8"));
                    String data = URLEncoder.encode("email","UTF-8")+"="+URLEncoder.encode(email,"UTF-8")+"&"+
                            URLEncoder.encode("password","UTF-8")+"="+URLEncoder.encode(password,"UTF-8");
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
                } catch (MalformedURLException e) {
                    e.printStackTrace();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if(response .equals("Login Success")){
                            Toast.makeText(Login_page.this, response, Toast.LENGTH_LONG).show();
                            startActivity(new Intent(Login_page.this,Main_page.class));
                        }
                        else{
                            Toast.makeText(Login_page.this, response, Toast.LENGTH_LONG).show();
                            startActivity(new Intent(Login_page.this,Login_page.class));
                        }
                    }
                });
            }
        });
        finish();
    }

    private void Google_Login() {
        Intent signInIntent = gsc.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            handleSignInResult(task);
        }
    }

    private void handleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);

            GoogleSignInAccount acct = GoogleSignIn.getLastSignedInAccount(this);
            if (acct != null) {
                String personName = acct.getDisplayName();
                String personGivenName = acct.getGivenName();
                String personFamilyName = acct.getFamilyName();
                String personEmail = acct.getEmail();
                String personId = acct.getId();
                Uri personPhoto = acct.getPhotoUrl();

                Toast.makeText(this, "User email: " + personEmail, Toast.LENGTH_SHORT).show();
            }
            startActivity(new Intent(Login_page.this, Main_page.class));

        } catch (ApiException e) {
            Log.d("Message", e.toString());
        }
    }
}

package com.example.myapplication;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.BackgroundColorSpan;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.Socket;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import android.text.style.ClickableSpan;
import android.widget.Toast;

import org.opencv.android.BaseLoaderCallback;
import org.opencv.android.CameraBridgeViewBase;
import org.opencv.android.LoaderCallbackInterface;
import org.opencv.android.OpenCVLoader;
import org.opencv.android.Utils;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.MatOfRect;
import org.opencv.core.Size;
import org.opencv.objdetect.CascadeClassifier;

import jp.wasabeef.blurry.Blurry;

public class book_content_page extends AppCompatActivity implements CameraBridgeViewBase.CvCameraViewListener2 {

    ImageView book_icon, click_image;
    TextView book_name, book_content, textViewSize, textViewSpacing;
    Button return1, return2;
    SeekBar seekBar1, seekBar2;

    int textSize = 0;
    int line_spacing = 0;

    String str_file_content;
    String bookName;
    String results;

    private static final String TAG = "book_content_page";
    private Mat mRGBA;
    private Mat mGray;
    private CameraBridgeViewBase cameraBridgeViewBase;
    private CascadeClassifier cascadeClassifier = null;
    private int absoluteFaceSize = 0;
    private Handler handler;

    BaseLoaderCallback baseLoaderCallback = new BaseLoaderCallback(this) {
        @Override
        public void onManagerConnected(int status) {
            switch (status){
                case LoaderCallbackInterface.SUCCESS:{
                    Log.i(TAG, "onManagerConnected: Opencv loaded");
                    initializeOpenCVDependencies();
                }
                default:{
                    super.onManagerConnected(status);
                }
                break;
            }
        }
    };

    private void initializeOpenCVDependencies(){
        try {
            InputStream is = getResources().openRawResource(R.raw.lbpcascade_frontalface_improved);
            File cascadeDir = getDir("cascade", Context.MODE_PRIVATE);
            File mCascadeFile = new File(cascadeDir, "lbpcasade_frontalface_improved.xml");
            FileOutputStream os = new FileOutputStream(mCascadeFile);
            byte[] buffer = new byte[65507];
            int bytesRead;
            while((bytesRead = is.read(buffer)) != -1){
                os.write(buffer, 0, bytesRead);
            }
            is.close();
            os.close();
            cascadeClassifier = new CascadeClassifier(mCascadeFile.getAbsolutePath());
        }
        catch (Exception e){
            Log.e(TAG, "Error loading cascade", e);
        }
        cameraBridgeViewBase.enableView();
    }


    @Override
    protected void onCreate(Bundle saveInstance) {
        super.onCreate(saveInstance);
        ActivityCompat.requestPermissions(book_content_page.this, new String[]{Manifest.permission.CAMERA}, 1);
        setContentView(R.layout.activity_book_content_page);


        handler = new Handler();

        cameraBridgeViewBase = (CameraBridgeViewBase) findViewById(R.id.camera_surface);
        cameraBridgeViewBase.setVisibility(SurfaceView.VISIBLE);
        cameraBridgeViewBase.setCameraIndex(1);
        cameraBridgeViewBase.enableFpsMeter();
        cameraBridgeViewBase.setCvCameraViewListener(this);
        cameraBridgeViewBase.setAlpha(0);

        book_icon = findViewById(R.id.book_icon);
        book_name = findViewById(R.id.book_name);
        book_content = findViewById(R.id.book_content);
        seekBar1 = findViewById(R.id.seekBar1);
        //seekBar2 = findViewById(R.id.seekBar2);
        return1 = findViewById(R.id.return1);
        return2 = findViewById(R.id.return2);
        click_image = findViewById(R.id.image);
        textViewSize = findViewById(R.id.TextSize);
        //textViewSpacing = findViewById(R.id.TextSpacing);


        book item = (book) getIntent().getExtras().getSerializable("bookObject");

        bookName = item.getBook_name();

        loadBookData(item);
        click();

        return1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(book_content_page.this, book_page.class));
            }
        });

        return2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(book_content_page.this, Main_page.class));
            }
        });

//        seekBar1.setMax((max_size - min_size) / step);
        textViewSize.setText(seekBar1.getProgress() + "/" + seekBar1.getMax());
        seekBar1.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            int progressNew1 = 0;
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean b) {
                textSize = textSize + (progress - progressNew1);
                progressNew1 = progress;
                book_content.setText(ToDBC(str_file_content));
                click();
                book_content.setTextSize(textSize);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
//                String temp = "處理中";
//                book_content.setText(temp);
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                textViewSize.setText(progressNew1 + "/" + seekBar1.getMax());
            }
        });

        //seekBar2.setMax((max_line - min_line) / step);
//        textViewSpacing.setText(seekBar2.getProgress() + "/" + seekBar2.getMax());
//        seekBar2.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
//            int progressNew2 = 0;
//            @Override
//            public void onProgressChanged(SeekBar seekBar, int progress, boolean b) {
//                line_spacing = line_spacing + (progress - progressNew2);
//                progressNew2 = progress;
//                book_content.setText(ToDBC(str_file_content));
//                click();
//                book_content.setLineSpacing(line_spacing, 0);
//            }
//
//            @Override
//            public void onStartTrackingTouch(SeekBar seekBar) {
//
//            }
//
//            @Override
//            public void onStopTrackingTouch(SeekBar seekBar) {
//                textViewSpacing.setText(progressNew2 + "/" + seekBar2.getMax());
//            }
//        });

        click_image.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                blur_off();
                click_image.setVisibility(View.INVISIBLE);
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        switch(requestCode){
            case 1 : {
                if(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                    cameraBridgeViewBase.setCameraPermissionGranted();
                }
                else{

                }
                return;
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if(!OpenCVLoader.initDebug()){
            Log.d(TAG, "OpenCV init error");
            //baseLoaderCallback.onManagerConnected(LoaderCallbackInterface.SUCCESS);
        }
        initializeOpenCVDependencies();
//        else{
//            Log.d(TAG, "onResume: Opencv not initialized");
//            OpenCVLoader.initAsync(OpenCVLoader.OPENCV_VERSION, this, baseLoaderCallback);
//        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if(cameraBridgeViewBase != null){
            cameraBridgeViewBase.disableView();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if(cameraBridgeViewBase != null){
            cameraBridgeViewBase.disableView();
        }
    }

    @Override
    public void onCameraViewStopped() {
        mRGBA.release();
        mGray.release();
    }

    @Override
    public void onCameraViewStarted(int width, int height) {
        mRGBA = new Mat(height, width, CvType.CV_8UC4);
        mGray = new Mat();
    }

    @Override
    public Mat onCameraFrame(CameraBridgeViewBase.CvCameraViewFrame inputFrame) {
        mRGBA = inputFrame.rgba();
        mGray = inputFrame.gray();
        UDP_Client Client = new UDP_Client();

        if (absoluteFaceSize == 0){
            int height = mGray.rows();
            if (Math.round(height * 0.2f) > 0){
                absoluteFaceSize = Math.round(height * 0.2f);
            }
        }

        MatOfRect faces = new MatOfRect();
        if (cascadeClassifier != null){
            cascadeClassifier.detectMultiScale(mGray, faces, 1.1, 2, 2, new Size(absoluteFaceSize, absoluteFaceSize), new Size());
        }
        //Rect[] facesArray = faces.toArray();
        //System.out.println("OK");
        //if (facesArray.length > 0){
        //for (int i = 0;i<facesArray.length;i++){
        //Imgproc.rectangle(mRGBA, facesArray[i].tl(), facesArray[i].br(), new Scalar(0, 255, 0, 255), 3);
        Client.NachrichtSenden(mRGBA);
        //}
        //}
        return mRGBA;
    }


    private void loadBookData(@NonNull book item){

        Glide.with(this).load(item.getBook_icon()).into(book_icon);
        book_name.setText(item.getBook_name());

        //Log.d("filenames", "filename :" + item.getBook_name());

        loadBookContent(item.getBook_name());

    }
    private void loadBookContent(String bookName){
        File dir = new File("/data/user/0/com.example.myapplication/files/");
        File[] files = dir.listFiles();

        ArrayList<String> file_name = new ArrayList<String>();
        String str;
        for (int i = 0; i < files.length; i++)
        {
            str = files[i].getName().substring(0, files[i].getName().indexOf("."));
            file_name.add(str);
        }
//        for (int i = 0; i < files.length ; i++)
//        {
//            if(!file_name.get(i).isEmpty()){
//                Log.d("filenames", "filename :" + file_name.get(i));
//            }
//        }

        for (int i = 0; i < files.length; i++)
        {
            if(bookName.equals(file_name.get(i))){
                String Book = bookName + ".txt";
                File filepath = getApplicationContext().getFilesDir();
                File file = new File(filepath, Book);
                byte [] file_content = new byte[(int) file.length()];

                for(int j = 0; j < file.length(); j++){
                    
                }

                try {
                    BufferedInputStream buf = new BufferedInputStream(new FileInputStream(file));
                    buf.read(file_content, 0, file_content.length);
                    str_file_content = new String(file_content, StandardCharsets.UTF_8);
                    str_file_content = str_file_content.replaceAll("\\n", "");
                    str_file_content = str_file_content.replaceAll("\\t", "\n\t");
                    book_content.setText(ToDBC(str_file_content));
                    Log.d("str_file_content", "loadBookContent: " + str_file_content);
                    buf.close();
                } catch (Exception e){
                    e.printStackTrace();
                }
            }
        }
    }

    //---------------------------------------點擊文章內容----------------------------------------------//
    public void click(){
        String text = book_content.getText().toString();
        SpannableString spannableString = new SpannableString(text);
        book_content.setMovementMethod(new LinkTouchMovementMethod());

        TouchableSpan t = new TouchableSpan() {
            public boolean onTouch(View widget, MotionEvent m) {
                TextView tv = (TextView) widget;
                Spanned s = (Spanned) tv.getText();
                int start = s.getSpanStart(this);
                int end = s.getSpanEnd(this);
                String clickword = s.subSequence(start, end).toString();
                int X = (int) m.getX();
                int Y = (int) m.getY();
                int offset = getOffsetForPosition(book_content, X, Y);
                ExecutorService executorService = Executors.newSingleThreadExecutor();
                executorService.execute(new Runnable() {
                    public void run() {
                        URL url = null;
                        try {
                            url = new URL("http://10.0.2.2/big_project/index_image.php");
                            HttpURLConnection httpURLConnection = (HttpURLConnection)url.openConnection();
                            httpURLConnection.setRequestMethod("POST");
                            httpURLConnection.setDoOutput(true);
                            httpURLConnection.setDoInput(true);
                            OutputStream outputStream = httpURLConnection.getOutputStream();
                            BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(outputStream,"UTF-8"));
                            String data = URLEncoder.encode("book","UTF-8")+"="+URLEncoder.encode(bookName,"UTF-8")+"&"+
                                          URLEncoder.encode("index","UTF-8")+"="+URLEncoder.encode(String.valueOf(offset),"UTF-8");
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
                            results = responses;
                            Log.d("url", "run: " + results);
                            bufferedReader.close();
                            inputStream.close();
                            httpURLConnection.disconnect();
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
                                if(results == ""){
                                    Toast.makeText(book_content_page.this, "No Picture!", Toast.LENGTH_SHORT).show();
                                }
                                else{
                                    setPosition(results, X, Y);
                                }
                            }
                        });
                    }
                });
                return false;
            }

            public void updateDrawState(TextPaint ds) {
                ds.setUnderlineText(false);
                ds.setAntiAlias(true);
                ds.setColor(Color.parseColor("#000000"));
            }
        };
        spannableString.setSpan(t, 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        book_content.setText(spannableString);
//        Thread t = new Thread(new Runnable() {
//            @Override
//            public void run() {
//                URL url = null;
//                try {
//                    url = new URL("http://10.0.2.2/big_project/token.php");
//                    HttpURLConnection httpURLConnection = (HttpURLConnection)url.openConnection();
//                    httpURLConnection.setRequestMethod("POST");
//                    httpURLConnection.setDoOutput(true);
//                    httpURLConnection.setDoInput(true);
//                    OutputStream outputStream = httpURLConnection.getOutputStream();
//                    BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(outputStream,"UTF-8"));
//                    String data = URLEncoder.encode("book","UTF-8")+"="+URLEncoder.encode(bookName,"UTF-8");
//                    Log.e("msg", data);
//                    bufferedWriter.write(data);
//                    bufferedWriter.flush();
//                    bufferedWriter.close();
//                    outputStream.close();
//                    InputStream inputStream = httpURLConnection.getInputStream();
//                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream,"iso-8859-1"));
//                    String responses = "";
//                    String line ;
//                    while ((line = bufferedReader.readLine())!=null)
//                    {
//                        responses+= line;
//                    }
//                    results = responses;
//                    bufferedReader.close();
//                    inputStream.close();
//                    httpURLConnection.disconnect();
//                } catch (MalformedURLException | ProtocolException e) {
//                    e.printStackTrace();
//                } catch (UnsupportedEncodingException e) {
//                    e.printStackTrace();
//                } catch (IOException e) {
//                    e.printStackTrace();
//                }
//                System.out.println(results);
//            }
//        });
//        t.start();
//        try {
//            t.join();
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        ClickableSpan clickableSpan = new ClickableSpan() {
//            @Override
//            public void onClick(@NonNull View view) {
//                Toast.makeText(book_content_page.this, "hi", Toast.LENGTH_SHORT);
//            }
//        };
//
//        Map<String, Integer> properties = new HashMap<String, Integer>();
//        System.out.print(results);
//        results = results.substring(1, results.length() - 1);
//        String[] pairs = results.split(", ");
//        for (int i = 0; i < pairs.length; i++) {
//            String pair = pairs[i];
//            String[] keyValue = pair.split(": ");
//            properties.put(keyValue[0], Integer.valueOf(keyValue[1]));
//        }

//        for (Map.Entry<String, Integer> set : properties.entrySet()) {
//            String s = set.getKey();
//            String index = s.substring(1, s.length() - 1);
//            spannableString.setSpan(touchableSpan, Integer. valueOf(index) , Integer. valueOf(index) + set.getValue(), 0);
//            System.out.println(Integer. valueOf(index));
//            System.out.println(Integer. valueOf(index) + set.getValue());
//        }

//        spannableString.setSpan(new BackgroundColorSpan(Color.YELLOW), 0, 7, 0);
//        book_content.setText(spannableString);
    }

    public int getOffsetForPosition(TextView textView, float x, float y) {
        if (textView.getLayout() == null) {
            return -1;
        }
        final int line = getLineAtCoordinate(textView, y);
        final int offset = getOffsetAtCoordinate(textView, line, x);
        return offset;
    }

    private int getOffsetAtCoordinate(TextView textView2, int line, float x) {
        x = convertToLocalHorizontalCoordinate(textView2, x);
        return textView2.getLayout().getOffsetForHorizontal(line, x);
    }

    private float convertToLocalHorizontalCoordinate(TextView textView2, float x) {
        x -= textView2.getTotalPaddingLeft();
        // Clamp the position to inside of the view.
        x = Math.max(0.0f, x);
        x = Math.min(textView2.getWidth() - textView2.getTotalPaddingRight() - 1, x);
        x += textView2.getScrollX();
        return x;
    }

    private int getLineAtCoordinate(TextView textView2, float y) {
        y -= textView2.getTotalPaddingTop();
        // Clamp the position to inside of the view.
        y = Math.max(0.0f, y);
        y = Math.min(textView2.getHeight() - textView2.getTotalPaddingBottom() - 1, y);
        y += textView2.getScrollY();
        return textView2.getLayout().getLineForVertical((int) y);
    }

    //---------------------------------------點擊文章內容----------------------------------------------//

    public void setPosition(String url, float X, float Y){
        click_image.setVisibility(View.VISIBLE);
        blur_on();
        url = url.replaceAll("\\s+","");
        String image = url.substring(1, url.length() - 1);
        Log.d("p", "setPosition: " + image);
        Glide.with(this).load(image).into(click_image);
        moveImageView(click_image, X - 550, Y + 450, 0);
    }

    public void moveImageView(View view, float toX, float toY, int duration){
        view.animate()
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .translationX(toX)
                .translationY(toY)
                .setDuration(duration);
    }

    public void blur_on(){
        if (Build.VERSION.SDK_INT >= 11) {
            book_content.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }
        float radius = book_content.getTextSize() / 5;
        BlurMaskFilter filter = new BlurMaskFilter(radius, BlurMaskFilter.Blur.NORMAL);
        book_content.getPaint().setMaskFilter(filter);
    }
    public void blur_off(){
        if (Build.VERSION.SDK_INT >= 11) {
            book_content.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }
        float radius = book_content.getTextSize() / 5;
        BlurMaskFilter filter = new BlurMaskFilter(radius, BlurMaskFilter.Blur.NORMAL);
        book_content.getPaint().setMaskFilter(filter);
        book_content.getPaint().setMaskFilter(null);
    }

    public static String ToDBC(String str) {
        char[] c = str.toCharArray();
        for (int i = 0; i < c.length; i++) {
            if (c[i] == 12288) {
                c[i] = (char) 32;
                continue;
            }
            if (c[i] > 65280 && c[i] < 65375)
                c[i] = (char) (c[i] - 65248);
        }
        return new String(c);
    }

    public class UDP_Client
    {
        private AsyncTask<Void, Void, Void> async_cient;

        @SuppressLint("NewApi")
        public void NachrichtSenden(Mat pic)
        {
            int width = pic.cols();
            int height = pic.rows();
            int dims = pic.channels();
            byte[] data = new byte[width*height*dims];
            pic.get(0, 0, data);
            async_cient = new AsyncTask<Void, Void, Void>()
            {
                @Override
                protected Void doInBackground(Void... params)
                {
                    DatagramSocket ds = null;

                    try
                    {
                        //String msg = "123";
                        //byte[] ipAddr = new byte[]{ (byte) 192, (byte) 168,68, (byte) 103};
                        InetAddress addr = InetAddress.getByName("192.168.0.123");
                        ds = new DatagramSocket(60001);
                        DatagramPacket dp;
                        dp = new DatagramPacket(data, data.length, addr, 60001);
                        //dp = new DatagramPacket(msg.getBytes(), msg.length(), addr, 60001);
                        ds.setBroadcast(true);
                        ds.send(dp);
                    }
                    catch (Exception e)
                    {
                        e.printStackTrace();
                    }
                    finally
                    {
                        if (ds != null)
                        {
                            ds.close();
                        }
                    }
                    return null;
                }

                protected void onPostExecute(Void result)
                {
                    super.onPostExecute(result);
                }
            };

            if (Build.VERSION.SDK_INT >= 11) async_cient.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
            else async_cient.execute();
        }
    }

}

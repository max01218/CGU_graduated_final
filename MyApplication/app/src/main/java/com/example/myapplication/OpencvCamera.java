package com.example.myapplication;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.PatternMatcher;
import android.util.Log;
import android.view.SurfaceView;

import org.opencv.android.BaseLoaderCallback;
import org.opencv.android.CameraBridgeViewBase;
import org.opencv.android.OpenCVLoader;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.android.LoaderCallbackInterface;
import org.opencv.core.MatOfRect;
import org.opencv.core.Rect;
import org.opencv.core.Scalar;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class OpencvCamera extends Activity implements CameraBridgeViewBase.CvCameraViewListener2 {
    private static final String TAG = "MainActivity";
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
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityCompat.requestPermissions(OpencvCamera.this, new String[]{Manifest.permission.CAMERA}, 1);
        setContentView(R.layout.activity_opencv_camera);

        //new GetRunAuthorityUtil().getRunAuthority(this,this);

        handler = new Handler();

        cameraBridgeViewBase.setVisibility(SurfaceView.VISIBLE);
        cameraBridgeViewBase.setCameraIndex(1);
        cameraBridgeViewBase.enableFpsMeter();
        cameraBridgeViewBase.setCvCameraViewListener(this);
        cameraBridgeViewBase.setAlpha(0);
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
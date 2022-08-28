package vn.sun.studio.face.diagnose;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.hardware.Camera;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CameraMetadata;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.Task;
import com.google.firebase.ml.vision.FirebaseVision;
import com.google.firebase.ml.vision.common.FirebaseVisionImage;
import com.google.firebase.ml.vision.face.FirebaseVisionFace;
import com.google.firebase.ml.vision.face.FirebaseVisionFaceDetector;
import com.google.firebase.ml.vision.face.FirebaseVisionFaceDetectorOptions;
import com.startapp.sdk.adsbase.StartAppAd;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {
    Camera camera;
    FrameLayout frameLayout;
    ShowCamera showCamera;
    ImageView imageView;
    int serverResponseCode = 0;
    int serverResponseCode2 = 0;
    ProgressDialog dialog = null;
    Button chupanh;
    Button btn_xoay;
    Button btn_gallery;
    int camera_now = 1 ;
   // String upLoadServerFace = null;
    String json_result = "";
    String json_result_acne = "";

    /**********  File Path *************/
    public String uploadFilePath = "";
    //Server du phong https://webapp-faceida.herokuapp.com/uploadgetresults
    String upLoadServerAnalytics = "https://devgoapps.azurewebsites.net/uploadgetresults";
    String upLoadServerCheckAcne = "https://devgoapps.azurewebsites.net/getcheckacne";
    //int face_count = 0;
    TextView guide_taken;
    @Deprecated
    public static final int CAMERA_FACING_FRONT = 1;
    public static final int CAMERA_FACING_BACK = 0;
    int PICK_IMAGE = 100;
    int source_img = 0; //mac dinh la camera
    String source_img_url = "";
    boolean open_gallery = false;
    private long pressedTime;


    private  boolean hasface = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);

        frameLayout = findViewById(R.id.frameLayout);
        imageView = findViewById(R.id.face_front);

        chupanh = findViewById(R.id.takepicture);
        btn_xoay = findViewById(R.id.btn_xoay);
        btn_xoay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                xoayCamera();
            }
        });
        btn_gallery = findViewById(R.id.btn_gallery);
        btn_gallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGallery();
            }
        });

        //Khoi tao camera
        initCamera();


        //Lay link anh tai len
        File filept = new File(getExternalFilesDir(null).getAbsolutePath()  + "/temp/face.jpg");
        uploadFilePath = filept.getAbsolutePath();

        //Hieu ung button

        final Animation myAnim = AnimationUtils.loadAnimation(this, R.anim.bounce);

        // Use bounce interpolator with amplitude 0.2 and frequency 20
        MyBounceInterpolator interpolator = new MyBounceInterpolator(0.2, 20);
        myAnim.setInterpolator(interpolator);
        chupanh.startAnimation(myAnim);

        guide_taken = findViewById(R.id.guide_taken);

        dismissWithCheck(dialog);



    }
    public void initCamera() {
        //Check co camera hay khong
        boolean backCameraId = false;
        boolean frontCameraId = false ;
        if (hasCamera(this)) { //Neu co camere va khong chon thu vien
            CameraManager manager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
            try {
                for (String cameraId : manager.getCameraIdList()) {
                    CameraCharacteristics cameraCharacteristics = manager.getCameraCharacteristics(cameraId);
                    Integer facing = cameraCharacteristics.get(CameraCharacteristics.LENS_FACING);
                    if (facing == CameraMetadata.LENS_FACING_BACK)
                        backCameraId = true; //co camera sau
                    if ( facing == CameraMetadata.LENS_FACING_FRONT)
                        frontCameraId = true; //co camera truoc
                    // break; //ngung vong lap
                }
            } catch (CameraAccessException e) {
                e.printStackTrace();
            }
            try {
            if ((frontCameraId ) && (backCameraId )) { //co ca 2 camera
                camera = Camera.open(Camera.CameraInfo.CAMERA_FACING_FRONT); //sau nay them check camera sau!
                showCamera = new ShowCamera(this, camera, CAMERA_FACING_FRONT);
            }
            if (!(backCameraId) && (frontCameraId)) { //chi co camera truoc
                camera = Camera.open(Camera.CameraInfo.CAMERA_FACING_FRONT); //sau nay them check camera sau!
                showCamera = new ShowCamera(this, camera, CAMERA_FACING_FRONT);
                btn_xoay.setVisibility(View.INVISIBLE);
            }
            if (!(frontCameraId) && (backCameraId)) { //chi co camera sau
                camera = Camera.open(Camera.CameraInfo.CAMERA_FACING_BACK); //sau nay them check camera sau!
                showCamera = new ShowCamera(this, camera, CAMERA_FACING_BACK);
                btn_xoay.setVisibility(View.INVISIBLE);
            }

                frameLayout.addView(showCamera);

            } catch (Exception e) {
                Toast.makeText(this, getString(R.string.failloadcamera), Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }


        } else {
            //Neu khong co camera
            Toast.makeText(this, getString(R.string.nocamera), Toast.LENGTH_SHORT).show();
            btn_xoay.setVisibility(View.INVISIBLE);
            chupanh.setVisibility(View.INVISIBLE);
        }
    }
    //Check co camera hay khong
    public static boolean hasCamera(Context context) {
        return context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY);
    }
    //Chon anh tu thu vien
    private void openGallery() {
        try {
            releaseCameraAndPreview();
            if (!open_gallery) {
                open_gallery = true;
                source_img = 1;
                    //Dung chon anh thu vien moi
                // create an instance of the
                // intent of the type image
                Intent i = new Intent();
                i.setType("image/*");
                i.setAction(Intent.ACTION_GET_CONTENT);

                // pass the constant to compare it
                // with the returned requestCode
                startActivityForResult(Intent.createChooser(i, "Select Picture"), PICK_IMAGE);

                //Ket thuc cho anh

                    frameLayout.setVisibility(View.INVISIBLE);
                    imageView.setVisibility(View.INVISIBLE);
            } else {
                Log.i("Thongbao: ","Thu vien da duoc mo roi!");
            }
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.loithuvien), Toast.LENGTH_SHORT).show();
            callBackCamera();
            open_gallery = false;

        }

    }
    public void callBackCamera() {
        try {
            if (camera == null) {
            } else {
                camera.release();
                camera = null;
            }
            camera = Camera.open(Camera.CameraInfo.CAMERA_FACING_FRONT); //sau nay them check camera sau!
            showCamera = new ShowCamera(this,camera, CAMERA_FACING_FRONT);
            imageView.setVisibility(View.INVISIBLE);
            frameLayout.setVisibility(View.VISIBLE);
            frameLayout.addView(showCamera);
        } catch (Exception e) {
            runOnUiThread(() -> Toast.makeText(MainActivity.this, getString(R.string.loithuvien), Toast.LENGTH_SHORT).show());
            open_gallery = false;
        }
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data){
        try {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE) {
            if (resultCode != Activity.RESULT_OK) {
                Toast.makeText(this, getString(R.string.empty_cs_img), Toast.LENGTH_SHORT).show();
                frameLayout.setVisibility(View.VISIBLE);
                imageView.setVisibility(View.VISIBLE);
                callBackCamera();
                open_gallery = false;
            }
            if ( data == null) {
                Toast.makeText(this, getString(R.string.empty_cs_img), Toast.LENGTH_SHORT).show();
                frameLayout.setVisibility(View.VISIBLE);
                imageView.setVisibility(View.VISIBLE);
                callBackCamera();
                open_gallery = false;
            } else {
                if (requestCode == PICK_IMAGE) { //Da chon duoc anh
                    Uri imageUri = data.getData();
                    if (imageUri != null) {

                        imageView.setVisibility(View.VISIBLE);
                        imageView.setImageURI(imageUri);

                        uploadFilePath = getPathGallery(imageUri).toString();
                        source_img_url = getPathGallery(imageUri).toString();
                        callDiaImage(1, Uri.parse("file:///" + getPathGallery(imageUri)));
                        // todo do something with file
                    }
                } else {
                    Toast.makeText(this, getString(R.string.empty_cs_img), Toast.LENGTH_SHORT).show();
                    imageView.setVisibility(View.INVISIBLE);
                    frameLayout.setVisibility(View.VISIBLE);
                    open_gallery = false;
                }
            }


        }
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.loithuvien), Toast.LENGTH_SHORT).show();
            imageView.setVisibility(View.INVISIBLE);
            frameLayout.setVisibility(View.VISIBLE);
            open_gallery = false;
        }

    }
    public Uri getPathGallery(Uri uri) {
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        cursor.moveToFirst();
        String document_id = cursor.getString(0);
        document_id = document_id.substring(document_id.lastIndexOf(":") + 1);
        cursor.close();

        cursor = getContentResolver().query(
                android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                null, MediaStore.Images.Media._ID + " = ? ", new String[]{document_id}, null);
        cursor.moveToFirst();
        String path = cursor.getString(cursor.getColumnIndex(MediaStore.Images.Media.DATA));
        cursor.close();

        return Uri.parse(path);
    }
    public void callDiaImage(int act, Uri img) {

        //Bat dau chan doan tai anh len
        //Server du phong https://webapp-faceida.herokuapp.com/
       // upLoadServerAnalytics = "https://devgoapps.azurewebsites.net/uploadgetresults";

        //Nhan dien khuon mat voi ML KIT

        FirebaseVisionImage image;
        try {
            File filept = new File(getExternalFilesDir(null).getAbsolutePath()  + "/temp/face.jpg");

            //Lay anh tu thu vien
            if (act == 1) {
                image = FirebaseVisionImage.fromFilePath(MainActivity.this, img);
                // Check brightness and detect Face.
                alreadyDetectFace(image);

            } else {
                source_img = 0;
                imageView.setVisibility(View.INVISIBLE);
                //Dung xem camera
                camera.stopPreview();
                // Check brightness and detect Face.
                image = FirebaseVisionImage.fromFilePath(MainActivity.this, Uri.fromFile(filept));
                alreadyDetectFace(image);
            }

        } catch (IOException e) {
            e.printStackTrace();
             }


        //Ket thuc nhan dien
    }

    //Ket thuc chon anh
    public void xoayCamera() {
        try {
            camera.stopPreview();
            camera.release();
            if (camera_now == 1) {
                camera = Camera.open(Camera.CameraInfo.CAMERA_FACING_BACK);
                showCamera = new ShowCamera(this,camera, CAMERA_FACING_BACK);
                camera_now = 0;
            } else {
                camera = Camera.open(Camera.CameraInfo.CAMERA_FACING_FRONT);
                showCamera = new ShowCamera(this,camera, CAMERA_FACING_FRONT);
                camera_now = 1;
            }
            frameLayout.addView(showCamera);

        } catch(NullPointerException e) {
            Log.e("NullPointerException","Lỗi xoay camera - NullPointerException; ", e);
            runOnUiThread(() -> Toast.makeText(MainActivity.this,getString(R.string.lb_err_xoaycamera),
                    Toast.LENGTH_LONG).show());
        } catch (Exception e) {
            Log.e("Exception","ErrorXoayCamera; ", e);
            runOnUiThread(() -> Toast.makeText(MainActivity.this,getString(R.string.lb_err_xoaycamera),
                    Toast.LENGTH_LONG).show());
        }


    }

    Camera.PictureCallback mPictureCallBack = new Camera.PictureCallback() {
        @Override
        public void onPictureTaken(byte[] data, Camera camera) {
            File pic_file = getOutputMediaFile();
            if(pic_file == null)
            {
                return;
            }
            else
            {
                try {
                    FileOutputStream fos = new FileOutputStream(pic_file);
                    fos.write(data);
                    fos.close();

                    callDiaImage(0, null); //Goi mac dinh


                    //Ket thuc

                }  catch (IOException e) {
                    e.printStackTrace();
                }

            }
        }



        private File getOutputMediaFile() {
            String state = Environment.getExternalStorageState();
            if(!state.equals(Environment.MEDIA_MOUNTED))
            {
                return null;
            }
            else
            {
                File folder_sv = new File(getExternalFilesDir(null).getAbsolutePath()  + "/temp"); //+ File.separator
                if(!folder_sv.exists()) {
                    folder_sv.mkdirs();
                }

                File outputFile = new File(folder_sv, "face.jpg");
                return outputFile;
            }
        }
    };

    public void captureSelfi(View v) {
        if (camera!=null)
        {
            if(isNetworkAvailable()) {
                try {
                    if(guide_taken.getText().toString().contains(getString(R.string.wait_dia))) {
                        Log.e("ClickTakeCamera", getString(R.string.wait_dia) );
                    } else {
                        camera.takePicture(null, null, mPictureCallBack);
                    }
                } catch (Exception e) {
                    callBackCamera();
                }

            } else {
                Toast.makeText(MainActivity.this, getString(R.string.lb_need_Intenet),
                  Toast.LENGTH_LONG).show();
            }


        }
    }


    private int uploadFileAzure(String sourceFileUri) {

        String fileName = sourceFileUri;

        HttpURLConnection conn = null;
        DataOutputStream dos = null;
        String lineEnd = "\r\n";
        String twoHyphens = "--";
        String boundary = "*****";
        int bytesRead, bytesAvailable, bufferSize;
        byte[] buffer;
        int maxBufferSize =  1024 * 1024;
        File sourceFile = new File(sourceFileUri);

        if (!sourceFile.isFile()) {

            dismissWithCheck(dialog);


            Log.e("uploadFile", "Source File not exist :"
                    +uploadFilePath );


            return 0;

        }
        else
        {
            try {

                // open a URL connection to the Servlet
                FileInputStream fileInputStream = new FileInputStream(sourceFile);
                 int randomz = new Random().nextInt(61) + 20;
                //Server phan tich
                URL url = new URL(upLoadServerAnalytics);
                // Open a HTTP  connection to  the URL
                conn = (HttpURLConnection) url.openConnection();
                conn.setDoInput(true); // Allow Inputs
                conn.setDoOutput(true); // Allow Outputs
                conn.setUseCaches(false); // Don't use a Cached Copy
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Connection", "Keep-Alive");
                conn.setRequestProperty("ENCTYPE", "multipart/form-data");
                conn.setRequestProperty("Content-Type", "multipart/form-data;boundary=" + boundary);
                conn.setRequestProperty("uploaded_file", fileName);
                conn.setConnectTimeout(30000); //set timeout to 30 seconds
                //Cua server phan tich
                dos = new DataOutputStream(conn.getOutputStream());

                dos.writeBytes(twoHyphens + boundary + lineEnd);
                dos.writeBytes("Content-Disposition: form-data; name=uploaded_file;filename=face" + String.valueOf(randomz) + ".jpg" + lineEnd);

                   dos.writeBytes(lineEnd);

                   // create a buffer of  maximum size
                   bytesAvailable = fileInputStream.available();

                   bufferSize = Math.min(bytesAvailable, maxBufferSize);
                   buffer = new byte[bufferSize];

                   // read file and write it into form...
                   bytesRead = fileInputStream.read(buffer, 0, bufferSize);

                   while (bytesRead > 0) {

                     dos.write(buffer, 0, bufferSize);
                     bytesAvailable = fileInputStream.available();
                     bufferSize = Math.min(bytesAvailable, maxBufferSize);
                     bytesRead = fileInputStream.read(buffer, 0, bufferSize);

                    }

                   // send multipart form data necesssary after file data...
                   dos.writeBytes(lineEnd);
                   dos.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd);

                                       // Responses from the server (code and message)
                   serverResponseCode = conn.getResponseCode();
                  // String serverResponseMessage = conn.getResponseMessage(); //getResponseMessage

                   //Ket thuc phan tich mun
                   if(serverResponseCode == 200){
                       //Lay ket qua cua Phan tich mun
                       BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                       String inputLine;
                       StringBuffer response = new StringBuffer();
                       while ((inputLine = in.readLine()) != null) {response.append(inputLine); }
                       in.close();
                       json_result = response.toString();

                       if(isJSONValid(json_result)) {
                           //neu ko co ads, move to kq luon. Neu co ads thi doi tat ads moi move qua

                           uploadFileAzureCheckAcne(sourceFileUri);

                           // }
                       } else {
                           dismissWithCheck(dialog);

                           runOnUiThread(() -> {
                               Toast.makeText(MainActivity.this,getString(R.string.lb_err_rq),
                                       Toast.LENGTH_LONG).show();
                                   callBackCamera();

                           });
                       }

                   } else {
                       dismissWithCheck(dialog);
                       runOnUiThread(() -> {
                           Toast.makeText(MainActivity.this,getString(R.string.lb_err_rq),
                                   Toast.LENGTH_LONG).show();
                               callBackCamera();
                       });

                       Log.e("SERVER ERROR", "NOT RESPOND 200 - CODE RESOND: " + serverResponseCode);

                   }

                   //close the streams //
                   fileInputStream.close();
                   dos.flush();
                   dos.close();


              } catch (MalformedURLException ex) {

                dismissWithCheck(dialog);

                ex.printStackTrace();

                  Log.e("Upload file error",  ex.getMessage(), ex);
              } catch (java.net.SocketTimeoutException e) {
                if (dialog != null) {
                    dialog.dismiss();
                }
                e.printStackTrace();
            }  catch (Exception e) {

                dismissWithCheck(dialog);

                e.printStackTrace();

                  runOnUiThread(() -> {
                     Log.i("Err: ", "Got Exception : see logcat ");
                     // Toast.makeText(MainActivity.this, "Không thể thực hiện yêu cầu, vui lòng thử lại!",
                     //         Toast.LENGTH_SHORT).show();

                  });
                  Log.e("UploadErr2021", "Exception : "
                                                   + e.getMessage(), e);
              }

            return serverResponseCode;

           } // End else block
         }

    private int uploadFileAzureCheckAcne(String sourceFileUri) {

        String fileName = sourceFileUri;

        HttpURLConnection conn = null;
        DataOutputStream dos = null;
        String lineEnd = "\r\n";
        String twoHyphens = "--";
        String boundary = "*****";
        int bytesRead, bytesAvailable, bufferSize;
        byte[] buffer;
        int maxBufferSize =  1024 * 1024;
        File sourceFile = new File(sourceFileUri);

        if (!sourceFile.isFile()) {

            dismissWithCheck(dialog);


            Log.e("uploadFile", "Source File not exist :"
                    +uploadFilePath );


            return 0;

        }
        else
        {
            try {

                // open a URL connection to the Servlet
                FileInputStream fileInputStream = new FileInputStream(sourceFile);
                int randomz = new Random().nextInt(61) + 20;
                //Server phan tich
                URL url = new URL(upLoadServerCheckAcne);
                // Open a HTTP  connection to  the URL
                conn = (HttpURLConnection) url.openConnection();
                conn.setDoInput(true); // Allow Inputs
                conn.setDoOutput(true); // Allow Outputs
                conn.setUseCaches(false); // Don't use a Cached Copy
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Connection", "Keep-Alive");
                conn.setRequestProperty("ENCTYPE", "multipart/form-data");
                conn.setRequestProperty("Content-Type", "multipart/form-data;boundary=" + boundary);
                conn.setRequestProperty("uploaded_file", fileName);
                conn.setConnectTimeout(30000); //set timeout to 30 seconds
                //Cua server phan tich
                dos = new DataOutputStream(conn.getOutputStream());

                dos.writeBytes(twoHyphens + boundary + lineEnd);
                dos.writeBytes("Content-Disposition: form-data; name=uploaded_file;filename=face" + String.valueOf(randomz) + ".jpg" + lineEnd);

                dos.writeBytes(lineEnd);

                // create a buffer of  maximum size
                bytesAvailable = fileInputStream.available();

                bufferSize = Math.min(bytesAvailable, maxBufferSize);
                buffer = new byte[bufferSize];

                // read file and write it into form...
                bytesRead = fileInputStream.read(buffer, 0, bufferSize);

                while (bytesRead > 0) {

                    dos.write(buffer, 0, bufferSize);
                    bytesAvailable = fileInputStream.available();
                    bufferSize = Math.min(bytesAvailable, maxBufferSize);
                    bytesRead = fileInputStream.read(buffer, 0, bufferSize);

                }
                dos.writeBytes(lineEnd);
                dos.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd);
                // Responses from the server (code and message)
                serverResponseCode = conn.getResponseCode();

                if(serverResponseCode == 200){
                    //Lay ket qua cua Phan tich mun
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String inputLine;
                    StringBuffer response = new StringBuffer();
                    while ((inputLine = in.readLine()) != null) {response.append(inputLine); }
                    in.close();
                    json_result_acne = response.toString();

                    if(isJSONValid(json_result_acne)) {

                        dismissWithCheck(dialog);

                        Intent intent = new Intent(MainActivity.this, viewResult.class);
                        intent.putExtra("results", json_result);
                        intent.putExtra("results_check", json_result_acne);
                        intent.putExtra("source", source_img); //
                        intent.putExtra("source_path", source_img_url);


                        startActivity(intent);


                          finish();

                        // }
                    } else {
                        dismissWithCheck(dialog);

                        runOnUiThread(() -> {
                            Toast.makeText(MainActivity.this,getString(R.string.lb_err_rq),
                                    Toast.LENGTH_LONG).show();
                            callBackCamera();

                        });
                    }

                } else {
                    dismissWithCheck(dialog);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this,getString(R.string.lb_err_rq),
                                    Toast.LENGTH_LONG).show();
                            callBackCamera();
                        }
                    });

                    Log.e("SERVER ERROR", "NOT RESPOND 200 - CODE RESOND: " + serverResponseCode);

                }

                //close the streams //
                fileInputStream.close();
                dos.flush();
                dos.close();


            } catch (MalformedURLException ex) {

                dismissWithCheck(dialog);

                ex.printStackTrace();

                Log.e("Upload file error",  ex.getMessage(), ex);
            } catch (java.net.SocketTimeoutException e) {
                if (dialog != null) {
                    dialog.dismiss();
                }
                e.printStackTrace();
            }  catch (Exception e) {

                dismissWithCheck(dialog);

                e.printStackTrace();

                runOnUiThread(new Runnable() {
                    public void run() {
                        Log.i("Err: ", "Got Exception : see logcat ");
                        // Toast.makeText(MainActivity.this, "Không thể thực hiện yêu cầu, vui lòng thử lại!",
                        //         Toast.LENGTH_SHORT).show();

                    }
                });
                Log.e("UploadErr2021", "Exception : "
                        + e.getMessage(), e);
            }

            return serverResponseCode;

        } // End else block
    }


    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager
                = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    // Check do sang hinh anh.
    private int calculateBrightnessEstimate(android.graphics.Bitmap bitmap, int pixelSpacing) {
        int R = 0; int G = 0; int B = 0;
        int height = bitmap.getHeight();
        int width = bitmap.getWidth();
        int n = 0;
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        for (int i = 0; i < pixels.length; i += pixelSpacing) {
            int color = pixels[i];
            R += Color.red(color);
            G += Color.green(color);
            B += Color.blue(color);
            n++;
        }
        return (R + B + G) / (n * 3);
    }

    private int calculateBrightness(android.graphics.Bitmap bitmap) {
        return calculateBrightnessEstimate(bitmap, 1);
    }

    @SuppressLint("ResourceType")
    private void alreadyDetectFace(FirebaseVisionImage image){

        Bitmap getBitmap = image.getBitmap();
        int rgbBrightness = calculateBrightness(getBitmap);
        Log.i("Brightness Image:", String.valueOf(rgbBrightness));
        // Khong du sang.
        if(rgbBrightness < 60) {
            Toast.makeText(MainActivity.this, R.string.msg_image_not_brightness,
                    Toast.LENGTH_SHORT).show();
            dismissWithCheck(dialog);
            guide_taken.setText(R.string.lb_image_not_brightness);
            imageView.setVisibility(View.VISIBLE);
            callBackCamera();

            if (open_gallery) {
                open_gallery = false;
                frameLayout.setVisibility(View.VISIBLE);
                imageView.setImageResource(R.raw.yourface);
            }

        } else if (rgbBrightness > 127) {
            Toast.makeText(MainActivity.this, R.string.msg_image_brightness,
                    Toast.LENGTH_SHORT).show();
            dismissWithCheck(dialog);
            guide_taken.setText(R.string.lb_image_brightness);
            imageView.setVisibility(View.VISIBLE);
            callBackCamera();

            if (open_gallery) {
                open_gallery = false;
                frameLayout.setVisibility(View.VISIBLE);
                imageView.setImageResource(R.raw.yourface);
            }

        } else {
            try {
                // guide_taken.setText(R.string.wait_dia);
                runOnUiThread(() -> {
                    if (dialog == null) {
                        dialog = ProgressDialog.show(MainActivity.this, "", getString(R.string.wait_dia), true);
                    } else {
                        Toast.makeText(MainActivity.this, getString(R.string.wait_dia), Toast.LENGTH_LONG).show();
                    }
                });
            } catch(Exception e){
                Log.e("Dialog Wait","Can't show");
            }
            // Check face.
            detectFaces(image);
        }


    }

    //Nhan dien khuon mat
    private void detectFaces(FirebaseVisionImage image) {
        // [START set_detector_options]
        FirebaseVisionFaceDetectorOptions options =
                new FirebaseVisionFaceDetectorOptions.Builder()
                        .setClassificationMode(FirebaseVisionFaceDetectorOptions.ACCURATE)
                        .setLandmarkMode(FirebaseVisionFaceDetectorOptions.ALL_LANDMARKS)
                        .setClassificationMode(FirebaseVisionFaceDetectorOptions.ALL_CLASSIFICATIONS)
                        .setMinFaceSize(0.15f)
                        .enableTracking()
                        .build();
        // [END set_detector_options]

        // [START get_detector]
        FirebaseVisionFaceDetector detector = FirebaseVision.getInstance()
                .getVisionFaceDetector(options);
        // [END get_detector]

        // [START run_detector]
        @SuppressLint("ResourceType") Task<List<FirebaseVisionFace>> result =
                detector.detectInImage(image)
                        .addOnSuccessListener(
                                faces -> {
                                    // Check có khuôn mặt hay không nên mình chỉ check faces > 0 là lụm

                                    if (faces.size() > 0) {
                                        new Thread(() -> {
                                            runOnUiThread(() -> {
                                            });
                                            StartAppAd.showAd(MainActivity.this);
                                            hasface = true;
                                            //Ads
                                            //Check dialog
                                            if (dialog == null) {
                                                guide_taken.setText(R.string.wait_dia);
                                            }
                                            uploadFileAzure(uploadFilePath);

                                        }).start();

                                    } else {
                                        //Noface
                                        hasface = false;
                                        //Khong co thi yeu cau chup lai anh
                                        Toast.makeText(MainActivity.this, R.string.no_face,
                                          Toast.LENGTH_SHORT).show();
                                        dismissWithCheck(dialog);
                                        guide_taken.setText(R.string.no_face);
                                        imageView.setVisibility(View.VISIBLE);
                                            callBackCamera();

                                        if (open_gallery) {
                                            open_gallery = false;
                                            frameLayout.setVisibility(View.VISIBLE);
                                            imageView.setImageResource(R.raw.yourface);
                                        }
                                    }

                                })
                        .addOnFailureListener(
                                e -> {

                                    // Task failed with an exception
                                    // Cannot check face
                                    StartAppAd.showAd(this);
                                    Toast.makeText(MainActivity.this, getString(R.string.cannotcheckface), Toast.LENGTH_LONG).show();
                                    // Continue without check face
                                    new Thread(() -> {
                                        runOnUiThread(() -> {
                                        });
                                        hasface = true;
                                        //Ads
                                        //Check dialog
                                        if (dialog == null) {
                                            guide_taken.setText(R.string.wait_dia);
                                        }
                                        uploadFileAzure(uploadFilePath);

                                    }).start();
                                    // ...
                                });

        // [END run_detector]
    }
        //Ket thuc nhan dien


    @Override
    public void onResume() {
        super.onResume();
        try{

           // callBackCamera();
          //  imageView.setVisibility(View.INVISIBLE);
          //  frameLayout.setVisibility(View.VISIBLE);
                initCamera();
        }catch (RuntimeException ex){
           // callBackCamera();
        }
    }



    @Override
    public void onBackPressed() {
        // Intent intent = new Intent(viewResult.this, MainActivity.class);
        // startActivity(intent);

        if (pressedTime + 2000 > System.currentTimeMillis()) {
            super.onBackPressed();
            finish();
        } else {
            Toast.makeText(getBaseContext(), getString(R.string.lb_back_exit), Toast.LENGTH_SHORT).show();
        }
        pressedTime = System.currentTimeMillis();
    }


    @Override
    protected void onStop() {
        super.onStop();
        releaseCameraAndPreview();
    }

    @Override
    protected void onDestroy(){
        super.onDestroy();
        releaseCameraAndPreview();
    }

    private void releaseCameraAndPreview() {
        try {
            if (camera != null) {
                camera.stopPreview();
                camera.release();
                camera = null;
            }
        } catch (Exception ignored) {
            camera = null;
        }
    }


   public boolean isJSONValid(String test) {
       try {
           new JSONObject(test);
       } catch (JSONException ex) {
           // edited, to include @Arthur's comment
           // e.g. in case JSONArray is valid as well...
           try {
               new JSONArray(test);
           } catch (JSONException ex1) {
               return false;
           }
       }
       return true;
   }

    public void dismissWithCheck(Dialog dialog) {
        if (dialog != null) {
            if (dialog.isShowing()) {

                //get the Context object that was used to great the dialog
                Context context = ((ContextWrapper) dialog.getContext()).getBaseContext();

                // if the Context used here was an activity AND it hasn't been finished or destroyed
                // then dismiss it
                if (context instanceof Activity) {

                    // Api >=17
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        if (!((Activity) context).isFinishing() && !((Activity) context).isDestroyed()) {
                            dismissWithTryCatch(dialog);
                        }
                    } else {

                        // Api < 17. Unfortunately cannot check for isDestroyed()
                        if (!((Activity) context).isFinishing()) {
                            dismissWithTryCatch(dialog);
                        }
                    }
                } else
                    // if the Context used wasn't an Activity, then dismiss it too
                    dismissWithTryCatch(dialog);
            }
            dialog = null;
        }
    }

    public void dismissWithTryCatch(Dialog dialog) {
        try {
            dialog.dismiss();
        } catch (final Exception e) {
            // Do nothing.
        } finally {
            dialog = null;
        }
    }

}
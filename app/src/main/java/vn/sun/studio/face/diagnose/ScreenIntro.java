package vn.sun.studio.face.diagnose;

import android.Manifest;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;


public class ScreenIntro extends AppCompatActivity {
    //TextView intro;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
         //       WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_screen_intro);
        //intro = findViewById(R.id.txtIntro);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);

        checkRedict();


    }


    private void checkRedict() {
        Thread myThread = new Thread(){
            @Override
            public void run() {
                try {
                    sleep(1000);
                    if(ContextCompat.checkSelfPermission(ScreenIntro.this, Manifest.permission.CAMERA)
                            + ContextCompat.checkSelfPermission(
                            ScreenIntro.this,Manifest.permission.READ_EXTERNAL_STORAGE)
                            + ContextCompat.checkSelfPermission(
                            ScreenIntro.this,Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            != PackageManager.PERMISSION_GRANTED){

                        Intent intent2 = new Intent(getApplicationContext(), CapQuyen.class);
                        startActivity(intent2);
                        // Do something, when permissions not granted
                        if(ActivityCompat.shouldShowRequestPermissionRationale(
                                ScreenIntro.this,Manifest.permission.CAMERA)
                                || ActivityCompat.shouldShowRequestPermissionRationale(
                                ScreenIntro.this,Manifest.permission.READ_EXTERNAL_STORAGE)
                                || ActivityCompat.shouldShowRequestPermissionRationale(
                                ScreenIntro.this,Manifest.permission.WRITE_EXTERNAL_STORAGE)){

                            Intent intent = new Intent(getApplicationContext(), CapQuyen.class);
                            startActivity(intent);

                        }
                    }else {
                        // Do something, when permissions are already granted
                        // Toast.makeText(this,"Quyền đã được cấp, đang khởi tạo ứng dụng...",Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                        startActivity(intent);
                    }


                    finish();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        };
        myThread.start();
    }
}
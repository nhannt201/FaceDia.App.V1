package vn.sun.studio.face.diagnose;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import com.startapp.sdk.adsbase.StartAppAd;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


public class viewResult extends AppCompatActivity {
     WebView webView;
     String main_result = null;
    String script_interface;
    String about_app;
    ProgressDialog dialog = null;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_result);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);


        //runOnUiThread(() -> {
                    // if (!load_first) {
                    try {
                      //  if (dialog == null) {
                            dialog = ProgressDialog.show(viewResult.this, "", getString(R.string.wait_res), true);
                            dialog.show();
                            // dialog.setIndeterminate(false);
                            // dialog.setCancelable(false);
                      //  }
                        //  load_first = true;
                    } catch (Exception e) {
                        // load_first = false;
                        Log.e("OnCreate", "First dialog error");

                    }
               // });
      //  }

        Bundle bundle = getIntent().getExtras();
        String json_result = bundle.getString("results");
        String json_result_acne = bundle.getString("results_check");
        int source = bundle.getInt("source");
        String source_path = bundle.getString("source_path");
      //  Log.i("json_check", json_result_acne);
        webView = findViewById(R.id.webview);
        webView.requestFocus();
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setAllowFileAccessFromFileURLs(false);
        //Them may dong nay de cho phep load fiile tu may
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setAllowContentAccess(true);
        webView.setEnabled(false);

       // dung ma mau co  # se bi loi
        webView.addJavascriptInterface(new WebAppInterface(this), "FaceDia");
        //Xu ly json
        int idClick = 0;
        JSONObject mainObject = null;
        JSONObject mainObject2 = null;
        try {
            mainObject = new JSONObject(json_result);
            mainObject2 = new JSONObject(json_result_acne);
            String  acneLabel = mainObject2.getString("acneLabel");
            String  acneScore = mainObject2.getString("score");
        if (acneLabel.equals("acne")) {
            if (roundNumber(acneScore) > 95) {
                acneLabel = "<center><h1>" + getString(R.string.lb_have_acne)  + "</h1>";
            } else if (roundNumber(acneScore) < 50) {
                acneLabel = "<center><h1>" + getString(R.string.lb_have_acne) + "</h1>";
            } else {
                acneLabel = "<center><h1>" + getString(R.string.lb_have_acne) + " - " + roundNumber(acneScore) + "%</h1>";
            }
            acneLabel += "<h3>" + getString(R.string.lb_checkhave_acne)+ "</h3></center>";
        }
        if (acneLabel.equals("no_acne")) {
            acneLabel = "<center><h1>" +getString(R.string.lb_no_acne) + "</h1>";
            acneLabel += "<h3>" + getString(R.string.lb_checkno_acne)+ "</h3></center>";

        }


        //Them button
            String mainResult = getString(R.string.lb_ana_details);
          //  mainResult = "<p onClick='nextTo("+idClick+");'>" +  mainResult + " (<span style=\"color: blue;\">?</span>)</p>";
            // End button
            String expResultMore = "";
            String expResultMoreCan = "";
            String expResultMoreCanLittle = "<h3>"+getString(R.string.vacoit)+"</h3><table width=\"100%\">\n";
            boolean c1 = false;
            boolean c2 = false;
            JSONArray jsonArray = mainObject.getJSONArray("probability");
            for (int i = 0; i < jsonArray.length(); i++) {
               //Lay array theo dong roi lay them 1 lan nua cua Object
                 String[] arrNe = jsonArray.getString(i).replace("[", "").replace("]", "").replace("\"", "").split(",");
                 if (roundNumber(arrNe[1]) > 10) {
                     expResultMore += "<tr><td width=\"70%\">" + changeNumtoName(Integer.parseInt(arrNe[0])) + "</td><td width=\"30%\"> <b>" + roundNumber(arrNe[1]) + "%</b></td></tr>";
                 } else if (roundNumber(arrNe[1]) > 5) {
                     expResultMoreCan += "<tr><td width=\"70%\">" + changeNumtoName(Integer.parseInt(arrNe[0])) + "</td><td width=\"30%\"> <b>" + roundNumber(arrNe[1]) + "%</b></td></tr>";
                     c1 = true;
                 } else if (roundNumber(arrNe[1]) > 0) {
                     expResultMoreCanLittle += "<tr><td width=\"70%\">" + changeNumtoName(Integer.parseInt(arrNe[0])) + "</td><td width=\"30%\"> <b>" + roundNumber(arrNe[1]) + "%</b></td></tr>";
                     c2 = true;
                 }
               // Log.i("Kq_Json", arrNe[0]);


            }
            if (c1) {
                expResultMoreCan = "<h3>"+getString(R.string.khanangcothem)+"</h3><table width=\"100%\">\n" + expResultMoreCan + "</table>";
            }
            if (c2) {
                expResultMoreCanLittle += "</table>";
            }

        /**String expResultMore = "Mụn cám, mụn bã nhờn: " + roundNumber(uniObject.getString("munCam_MunBaNhon")) + "%<br>";
            expResultMore+= "Mụn đầu đen: "+ roundNumber(uniObject.getString("munDauDen")) +"%<br>";
            expResultMore+= "Mụn đầu trắng: "+ roundNumber(uniObject.getString("munDauTrang")) +"%<br>";
            expResultMore+= "Mụn đinh râu, đầu Đinh: "+ roundNumber(uniObject.getString("munDinhRau_DauDinh")) +"%<br>";
            expResultMore+= "Mụn mủ: "+ roundNumber(uniObject.getString("munMu")) +"%<br>";
            expResultMore+= "Mụn nốt nang, mụn bọc: "+ roundNumber(uniObject.getString("munNotNang_MunBoc")) +"%<br>";
            expResultMore+= "Mụn thịt: "+ roundNumber(uniObject.getString("munThit")) +"%<br>";
            expResultMore+= "Mụn trứng cá: "+ roundNumber(uniObject.getString("munTrungCa")) +"%<br>";**/
            //for (int i = 0; i < 8; i++)
            //{
               // expResultMore += mainObject.getString("0");
            //}

            File yourface;
            String img_xb;
            if(Build.VERSION.SDK_INT <= 23) {
                img_xb = "<br><center>"+getString(R.string.lbnotsuppotavt)+"</center>";
            } else {
                // Support Ljava/nio/file/ from v26 >
                if(Build.VERSION.SDK_INT >= 26) {
                    if (source == 1) {
                        yourface = new File(source_path);
                        Path pathImage = yourface.toPath();
                        byte[] imageData = Files.readAllBytes(pathImage);
                        String encodedImage = Base64.encodeArray(imageData);
                        img_xb = "<img src='data:image/png;base64," + encodedImage + "' />";

                        // Log.i("Path: ", (source_path) );
                    }  else {
                        yourface = new File(getExternalFilesDir(null).getAbsolutePath()  + "/temp/face.jpg");
                        byte[] imageData = Files.readAllBytes(yourface.toPath());
                        String encodedImage = Base64.encodeArray(imageData);
                        img_xb = "<img src='data:image/png;base64,"+encodedImage+"' />";
                        // class="rotateimg90"
                    }
                } else {
                    img_xb = "<br><center>"+getString(R.string.minversiontopaht)+"</center>";
                }

            }


            script_interface =   " <script>\n" +
                    "function nextTo(idd)\n" +
                    "{\n" +
                    "    FaceDia.nextAction(idd);\n" +
                    "}</script>";
            String viewDetails = "<p>"  + getString(R.string.lb_view_details).replace("(?)", "(<span style=\"color: blue;\">?</span>)") + ".</p><p>"+getString(R.string.lb_only_ref)+".</p>";

            about_app = "<div class=\"aboutapp\"><button class=\"btnpd\" type=\"button\" onClick=\"nextTo(11)\" style=\"color: white; width: 100%; border: 1px;padding: 10px; font-size: 20px;\">"+getString(R.string.chandoanmoi)+"</button>"+
                    "<button class=\"btnpd\" type=\"button\" onClick=\"nextTo(12)\" style=\"color: white; width: 100%; border: 1px;padding: 10px; font-size: 20px;\">"+getString(R.string.spanear)+"</button>"+
                    "<button class=\"btnpd\" type=\"button\" onClick=\"nextTo(13)\" style=\"color: white; width: 100%; border: 1px;padding: 10px; font-size: 20px;\">"+getString(R.string.lb_rate_app)+"</button>"+
                    "<button class=\"btnpd\" type=\"button\" onClick=\"nextTo(10)\" style=\"color: white; width: 100%;border: 1px;padding: 10px; font-size: 20px;\">"+getString(R.string.thongtinungdung)+"</button></div>" ;


            main_result = "<html><head><title>FaceDia - Results</title><style>\n" +
                    "table, th, td {\n" +
                    "  border: 1px solid black;\n" +
                    "  border-collapse: collapse;\n" +
                    "  padding: 10px;\n" +
                    "}\n" +
                   // ".rotateimg90 {\n" +
                   // " -webkit-transform: scaleX(-1);\n" +
                   // "  transform: scaleX(-1);\n" +
                   // "}" +
                    ".vienden {" +
                    "  border: 2px solid #000;\n" +
                    "}.bovien {\n" +
                    "  border-radius: 25px;\n" +
                    "  border: 2px solid #000;\n" +
                    "  padding: 20px; \n" +
                    "}" +
                    ".hopchunhat {\n" +
                    "background-color: #000;\n" +
                    "padding:15px;   font-weight: bold;\n \n" +
                    "text-align: center;\n" +
                    "color: white;\n" +
                    "font-size: 25px;" +
                    "}\n" +
                    "\timg {\n" +
                    "\t\tpadding: 15px 0px 15px 0px;\t\t\t display: block;\n" +
                    "  margin-left: auto;\n" +
                    "  margin-right: auto;" +
                   // "  border-radius: 10%;\n" +
                    "  width: 70%;" +
                    "\t}\n" +
                    ".canbang {\n" +
                    "\t\tmargin-left: 10px;\n" +
                  "\t\tmargin-right: 10px;\n" +
                    "\t}" +
                    ".btnpd {\n" +
                    "margin-bottom: 10px;\n" +
                    "background-color: #000;" +
                    "\t}" +
                    ".aboutapp {" +
                    "padding-bottom: 30px;}" +
                    "body {\n" +
                    "\t\tfont-family: 'Lato', sans-serif;\n" +
                 //  "\t\tmargin:0;\n" +
                  //  "\t\tpadding:0;\n" +
                    "\t}p{  text-align: justify;\n" +
                    "  text-justify: inter-word;}</style></head><body><div class=\"vienden\"><div class=\"hopchunhat\">"+getString(R.string.kqchandoan)+"</div><div class=\"canbang\">" +
                    img_xb +acneLabel +
                    "</div></div><div class=\"hopchunhat\">"+mainResult+"</div>" +
                    "<div class=\"vienden\"><div class=\"canbang\"><h3>"+getString(R.string.cdchitiet)+"</h3><table width=\"100%\">\n" +
                    "  \n" + expResultMore + "</table>" +
                    "  \n" + expResultMoreCan +
                    "  \n" + expResultMoreCanLittle + viewDetails + script_interface + about_app +
                    "</div></div></body></html>";

        webView.loadDataWithBaseURL("file:///android_res/drawable/", main_result, "text/html", "UTF-8", "");
//        webView.loadDataWithBaseURL("file:///storage/emulated/0/", main_result, "text/html", "UTF-8", "");
            dismissProgressDialog();
        } catch (JSONException | IOException e) {
            e.printStackTrace();
        }
    }

    private void dismissProgressDialog() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }
    @Override
    protected void onDestroy() {
        dismissProgressDialog();
        super.onDestroy();
    }

    @Override
    public void onResume() {
        super.onResume();
        try{
            dismissProgressDialog();
        }catch (RuntimeException ex){

        }
    }

    public String changeNumtoName(int num) {
        String s= "";
        switch (num) {
            case 0:
                s = getString(R.string.muncam_banhon);//""MunCam_MunBaNhon";
                break;
            case 1:
                s =  getString(R.string.mundauden);
                break;
            case 2:
                s = getString(R.string.mundautrang);
                break;
            case 3:
                s = getString(R.string.mundinhrau);
                break;
            case 4:
                s = getString(R.string.munmu);
                break;
            case 5:
                s = getString(R.string.munnotnang);
                break;
            case 6:
                s = getString(R.string.munthit);
                break;
            case 7:
                s = getString(R.string.muntrungca);
                break;
        }
        s = "<p onClick='nextTo("+num+");'>" +  s + " (<span style=\"color: blue;\">?</span>)</p>";
        return s;
    }
    public double roundNumber(String number) {
        return (double) Math.round(Double.parseDouble(number) * 100 * 10) / 10 ;
    }

    @Override
    public void onBackPressed() {
      //  StartAppAd.onBackPressed(this);

        Intent intent = new Intent(viewResult.this, MainActivity.class);
        startActivity(intent);
        StartAppAd.showAd(viewResult.this);

        //  super.onBackPressed();
     //   finish();
    }

    public class WebAppInterface {

        Context mContext;

        /** Instantiate the interface and set the context */
        WebAppInterface(Context c) {
            mContext = c;
        }

        /** Show a toast from the web page */
        @JavascriptInterface
        public void nextAction(int actID) {
          //  Toast.makeText(viewResult.this, getString(R.string.wait_res),
                      //Toast.LENGTH_LONG).show();
            if (actID ==11) {
                dialog = ProgressDialog.show(viewResult.this, "",  getString(R.string.newchandoan), true);
            } else {
                dialog = ProgressDialog.show(viewResult.this, "",  getString(R.string.wait_res), true);
            }
            String button_back = "</div><div id=\"mybutton\"><button class=\"bacbb\" type=\"button\" onClick=\"nextTo(8)\" >"+getString(R.string.return_result)+"</button></div>";
                switch (actID) {
                    case 0:
                        callWebAct(getString(R.string.ct_muncam) +
                                button_back);
                        break;
                    case 1:
                        callWebAct(getString(R.string.ct_mundauden) +
                                button_back);
                        break;
                    case 2:
                        callWebAct(getString(R.string.ct_mundautrang) +
                                button_back);
                        break;
                    case 3:
                        callWebAct(getString(R.string.ct_mundinhrau)+
                                button_back);
                        break;
                    case 4:
                        callWebAct(getString(R.string.ct_munmu) +
                                button_back);
                        break;
                    case 5:
                        callWebAct(getString(R.string.ct_munnotnang )+
                                button_back);
                        break;
                    case 6:
                        callWebAct(getString(R.string.ct_munthit) +
                                button_back);
                        break;
                    case 7:
                        callWebAct(getString(R.string.ct_muntrungca) +
                                button_back);
                        break;
                    case 8:
                      //  ProgressDialog dialog;
                       // dialog = ProgressDialog.show(viewResult.this, "", "Đang tải lại kết quả..Xin chờ!", true);
                       // StartAppAd.onBackPressed(viewResult.this);
                        callWebAct(main_result);
                        StartAppAd.showAd(viewResult.this);

                        // dialog.dismiss();
                        break;
                    case 10:
                        String versionName = "v"+ BuildConfig.VERSION_NAME;
                        callWebAct("<div class=\"vienden\"><div class=\"hopchunhat\">"+getString(R.string.ttungdung)+"</div>\n" +
                                "<div class=\"canbang\"><h2>FaceDia - "+versionName+"</h2>\n" +
                               getString(R.string.about_app_web));
                        break;
                    case 11:
                        onBackPressed();
                        break;
                    case 12:
                        Uri gmmIntentUri = Uri.parse("geo:0,0?q=spa");
                        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                        mapIntent.setPackage("com.google.android.apps.maps");
                        startActivity(mapIntent);
                        break;
                    case 13:
                        rateApp();
                        break;
                }

            // startActivity(new Intent(mContext,
            //      MainActivity.class));
            //Toast.makeText(mContext, "Next Screen " + pro_cat_id, Toast.LENGTH_SHORT).show();
        }

        public void callWebAct(String content) {
            webView = findViewById(R.id.webview);
            webView.requestFocus();
            String css_add = "<style>\n" +
                    "body {padding-bottom: 40px;} img {" +
                    "border-radius: 15px; padding-top: 10px;}" +
                    ".bacbb {\n" +
                    "  background-color: #000;\n" +
                    "  width: 100%;" +
                    "color: white;" +
                    "font-size: 20px;" +
                    "   border: 1px;" +
                    "  padding: 10px 20px;\n" +
                    "}\n" +
                    "\n" +
                    ".vienden {" +
                    "  border: 2px solid #000;\n" +
                    "}.bovien {\n" +
                    "  border-radius: 25px;\n" +
                    "  border: 2px solid #000;\n" +
                    "  padding: 20px; \n" +
                    "}" +
                    ".canbang {" +
                    "                  margin-left: 10px;" +
                    "                  margin-right: 10px;" +
                    "                 }" +
                    ".hopchunhat {\n" +
                    "background-color: #000;\n" +
                    "padding:15px;   font-weight: bold;\n \n" +
                    "text-align: center;\n" +
                    "color: white;\n" +
                    "font-size: 25px;" +
                    "}\n" +
                    "#mybutton {\n" +
                    "  position: fixed;" +
                    " \n" +
                    "  bottom:60px;\n" +
                    "  right: 10px;" +
                    " left: 10px;\n" +
                    "}" +
                    ".khnugrap {" +
                    "padding-bottom: 40px;}" +
                    ".candeuzz{  text-align: justify;\n" +
                    "  text-justify: inter-word;}</style>";
            script_interface =   " <script>\n" +
                    "function nextTo(idd)\n" +
                    "{\n" +
                    "    FaceDia.nextAction(idd);\n" +
                    "}</script>";
            webView.post(() -> {
                webView.loadDataWithBaseURL("file:///android_res/drawable/", css_add+ "<div class=\"khnugrap\">" +content + "</div>" +script_interface, "text/html", "UTF-8", "");
                if (dialog != null && dialog.isShowing()) {
                    //is running
                    dialog.dismiss();
                }
            });

        }


    }


    /*
     * Start with rating the app
     * Determine if the Play Store is installed on the device
     *
     * */
    public void rateApp()
    {
        try
        {
            Intent rateIntent = rateIntentForUrl("market://details");
            startActivity(rateIntent);
        }
        catch (ActivityNotFoundException e)
        {
            Intent rateIntent = rateIntentForUrl("https://play.google.com/store/apps/details");
            startActivity(rateIntent);
        }
    }

    private Intent rateIntentForUrl(String url)
    {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(String.format("%s?id=%s", url, getPackageName())));
        int flags = Intent.FLAG_ACTIVITY_NO_HISTORY | Intent.FLAG_ACTIVITY_MULTIPLE_TASK;
        if (Build.VERSION.SDK_INT >= 21)
        {
            flags |= Intent.FLAG_ACTIVITY_NEW_DOCUMENT;
        }
        else
        {
            //noinspection deprecation
            flags |= Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET;
        }
        intent.addFlags(flags);
        return intent;
    }

}
package com.example.androidlabs;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    ImageView catImageView;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        catImageView = findViewById(R.id.catImageView);
        progressBar = findViewById(R.id.progressBar);

        new CatImages().execute();
    }

    class CatImages extends AsyncTask<String, Integer, String> {

        Bitmap currentBitmap;

        @Override
        protected String doInBackground(String... params) {
            while (true) {
                try {

                    URL jsonUrl = new URL("https://cataas.com/cat?json=true");
                    HttpURLConnection jsonConn = (HttpURLConnection) jsonUrl.openConnection();
                    jsonConn.setConnectTimeout(5000);
                    jsonConn.setReadTimeout(5000);
                    jsonConn.setRequestMethod("GET");
                    InputStream jsonStream = jsonConn.getInputStream();
                    String jsonText = new String(jsonStream.readAllBytes());
                    jsonConn.disconnect();
                    Log.d("CatImages", "JSON response: " + jsonText);

                    JSONObject jsonObject = new JSONObject(jsonText);
                    String catId = jsonObject.getString("id");
                    String catUrl = jsonObject.getString("url"); // already full URL

                    File catFile = new File(getFilesDir(), catId + ".jpg");


                    if (catFile.exists()) {
                        Log.d("CatImages", "Loading from cache: " + catId);
                        FileInputStream fis = new FileInputStream(catFile);
                        currentBitmap = BitmapFactory.decodeStream(fis);
                        fis.close();
                    } else {
                        Log.d("CatImages", "Downloading: " + catUrl);
                        URL imageUrl = new URL(catUrl);
                        HttpURLConnection imageConn = (HttpURLConnection) imageUrl.openConnection();
                        imageConn.setConnectTimeout(5000);
                        imageConn.setReadTimeout(5000);
                        InputStream imageStream = imageConn.getInputStream();
                        currentBitmap = BitmapFactory.decodeStream(imageStream);
                        imageConn.disconnect();

                        if (currentBitmap != null) {
                            FileOutputStream fos = new FileOutputStream(catFile);
                            currentBitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
                            fos.close();
                            Log.d("CatImages", "Saved to cache: " + catId);
                        }
                    }


                    publishProgress(-1);


                    for (int i = 0; i <= 100; i++) {
                        publishProgress(i);
                        Thread.sleep(30);
                    }

                } catch (Exception e) {
                    Log.e("CatImages", "EXCEPTION: " + e.getMessage(), e);
                    try { Thread.sleep(2000); } catch (Exception ignored) {}
                }
            }
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            if (values[0] == -1) {

                if (currentBitmap != null) {
                    catImageView.setImageBitmap(currentBitmap);
                    Log.d("CatImages", "Image set on ImageView");
                }
                progressBar.setProgress(0);
            } else {
                progressBar.setProgress(values[0]);
            }
        }
    }
}
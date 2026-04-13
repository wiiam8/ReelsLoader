package com.example.reelsloader;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private TextView txtStatus, tvPercent, tvViews, tvLikes, tvQuality;
    private TextView tvReelTitle, tvReelAuthor;
    private ProgressBar progressBar;
    private ImageView imgReel;
    private Handler mainHandler;

    private String[] reelTitles = {
            "Summer Vibes 🌊",
            "City Nights 🌃",
            "Dance Challenge 💃",
            "Cooking Time 🍳",
            "Travel Diaries ✈️"
    };

    private String[] reelAuthors = {
            "@sarah.vibes",
            "@night.owl",
            "@dancer.pro",
            "@chef.daily",
            "@world.traveler"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtStatus = findViewById(R.id.txtStatus);
        progressBar = findViewById(R.id.progressBar);
        imgReel = findViewById(R.id.imgReel);
        tvPercent = findViewById(R.id.tvPercent);
        tvViews = findViewById(R.id.tvViews);
        tvLikes = findViewById(R.id.tvLikes);
        tvQuality = findViewById(R.id.tvQuality);
        tvReelTitle = findViewById(R.id.tvReelTitle);
        tvReelAuthor = findViewById(R.id.tvReelAuthor);

        Button btnLoadThread = findViewById(R.id.btnLoadThread);
        Button btnCalcAsync = findViewById(R.id.btnCalcAsync);
        Button btnToast = findViewById(R.id.btnToast);

        mainHandler = new Handler(Looper.getMainLooper());

        btnToast.setOnClickListener(v ->
                Toast.makeText(getApplicationContext(), "UI is responsive! ✅", Toast.LENGTH_SHORT).show()
        );

        btnLoadThread.setOnClickListener(v -> loadReelWithThread());
        btnCalcAsync.setOnClickListener(v -> new ReelAnalysisTask().execute());
    }

    private void loadReelWithThread() {
        progressBar.setVisibility(View.VISIBLE);
        progressBar.setProgress(0);
        tvPercent.setText("0%");
        txtStatus.setText("Status: Loading reel...");

        Random rand = new Random();
        int index = rand.nextInt(reelTitles.length);

        new Thread(() -> {
            try {
                for (int i = 0; i <= 100; i += 5) {
                    int progress = i;
                    mainHandler.post(() -> {
                        progressBar.setProgress(progress);
                        tvPercent.setText(progress + "%");
                    });
                    Thread.sleep(80);
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            Bitmap bitmap = BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher);
            int views = rand.nextInt(900000) + 100000;
            int likes = rand.nextInt(50000) + 1000;

            mainHandler.post(() -> {
                imgReel.setImageBitmap(bitmap);
                progressBar.setVisibility(View.INVISIBLE);
                tvPercent.setText("");
                txtStatus.setText("Status: Reel loaded! 🎬");
                tvReelTitle.setText(reelTitles[index]);
                tvReelAuthor.setText(reelAuthors[index]);
                tvViews.setText(formatNumber(views));
                tvLikes.setText(formatNumber(likes));
            });

        }).start();
    }

    private class ReelAnalysisTask extends AsyncTask<Void, Integer, String> {

        @Override
        protected void onPreExecute() {
            progressBar.setVisibility(View.VISIBLE);
            progressBar.setProgress(0);
            tvPercent.setText("0%");
            tvQuality.setText("--");
            txtStatus.setText("Status: Analyzing video quality...");
        }

        @Override
        protected String doInBackground(Void... voids) {
            long result = 0;
            for (int i = 1; i <= 100; i++) {
                for (int k = 0; k < 200000; k++) {
                    result += (i * k) % 7;
                }
                publishProgress(i);
            }
            if (result % 3 == 0) return "4K";
            else if (result % 2 == 0) return "1080p";
            else return "720p";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            progressBar.setProgress(values[0]);
            tvPercent.setText(values[0] + "%");
        }

        @Override
        protected void onPostExecute(String quality) {
            progressBar.setVisibility(View.INVISIBLE);
            tvPercent.setText("");
            tvQuality.setText(quality);
            txtStatus.setText("Status: Analysis complete! Quality = " + quality);
        }
    }

    private String formatNumber(int num) {
        if (num >= 1000000) return String.format("%.1fM", num / 1000000.0);
        else if (num >= 1000) return String.format("%.1fK", num / 1000.0);
        else return String.valueOf(num);
    }
}
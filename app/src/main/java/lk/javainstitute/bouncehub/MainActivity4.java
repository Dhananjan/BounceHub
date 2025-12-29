package lk.javainstitute.bouncehub;

import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.widget.MediaController;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity4 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main4);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        VideoView videoView1 = findViewById(R.id.videoView);

        MediaController mediaController = new MediaController(MainActivity4.this);
        mediaController.setMediaPlayer(videoView1);
        mediaController.setAnchorView(videoView1);

        videoView1.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                Intent intent = new Intent(MainActivity4.this, MainActivity.class);
                startActivity(intent);
            }
        });

        videoView1.setMediaController(mediaController);
        Uri uri =Uri.parse("https://firebasestorage.googleapis.com/v0/b/fir-app-23125.firebasestorage.app/o/bounce_hub.mp4?alt=media&token=58d69193-35cd-448a-a97d-da08085d8d51");
        videoView1.setVideoURI(uri);
        videoView1.start();

        //useing Webview
//        WebView webView1 = findViewById(R.id.WebView);
//        String video = "<iframe width=\"100%\" height=\"100%\" src=\"https://www.youtube.com/embed/EnkfV0lePvc?si=ttxe7hQrQY_qLijM\" title=\"YouTube video player\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share\" referrerpolicy=\"strict-origin-when-cross-origin\" allowfullscreen></iframe>";
//        webView1.loadData(video, "text/html","utf-8");
//        webView1.getSettings().setJavaScriptEnabled(true);
//        webView1.setWebChromeClient(new WebChromeClient());
    }
}
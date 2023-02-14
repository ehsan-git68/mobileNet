package ir.gict.payeshapp.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.MediaController;
import android.widget.Toast;
import android.widget.VideoView;

import ir.gict.payeshapp.R;


public class VideoPlayerActivity extends AppCompatActivity {
    VideoView vv_helpVideo ;
    MediaController mediaController ;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);
        vv_helpVideo = findViewById(R.id.vv_helpVideo);
        if(IsConnectedToInternet()){

            mediaController = new MediaController(this);
            vv_helpVideo.setVideoURI(Uri.parse("http://gict.ir/images/help_video.mp4"));
            mediaController.setAnchorView(vv_helpVideo);
            vv_helpVideo.setMediaController(mediaController);
            vv_helpVideo.start();

        }else {
            Toast.makeText(this, "باید به اینترنت متصل باشید", Toast.LENGTH_SHORT).show();
        }

    }

    @Override
    protected void onPause() {
        super.onPause();
        vv_helpVideo.stopPlayback();
    }

    public void finishActivity(View view) {
        vv_helpVideo.stopPlayback();
        finish();
    }
    public boolean IsConnectedToInternet() {

        ConnectivityManager cm = (ConnectivityManager)  getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo net = cm.getActiveNetworkInfo();
        if (net!=null && net.isAvailable() && net.isConnected()) {
            return true;
        } else {
            return false;
        }
    }
}
package com.example.musicplayerapp;

import androidx.appcompat.app.AppCompatActivity;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.io.IOException;

public class PlayerActivity extends AppCompatActivity {

    Button buttonPlay, buttonPause, buttonRewind, buttonForward;
    SeekBar seekBar;
    TextView textViewCurrentTime, textViewTotalTime;

    MediaPlayer mediaPlayer;
    Handler handler = new Handler();
    String musicUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);


        buttonPlay = findViewById(R.id.buttonPlay);
        buttonPause = findViewById(R.id.buttonPause);
        buttonRewind = findViewById(R.id.buttonRewind);
        buttonForward = findViewById(R.id.buttonForward);
        seekBar = findViewById(R.id.seekBar);
        textViewCurrentTime = findViewById(R.id.textViewCurrentTime);
        textViewTotalTime = findViewById(R.id.textViewTotalTime);

        musicUrl = getIntent().getStringExtra("MUSIC_URL");

        if (musicUrl == null || musicUrl.isEmpty()) {
            Toast.makeText(this, "آدرس موزیک معتبر نیست.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(musicUrl);

            mediaPlayer.prepareAsync();

            mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mp) {
                    seekBar.setMax(mediaPlayer.getDuration());
                    textViewTotalTime.setText(convertDurationToTime(mediaPlayer.getDuration()));

                    mediaPlayer.start();
                    updateSeekBar();
                }
            });

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "خطا در بارگذاری موزیک.", Toast.LENGTH_LONG).show();
            finish();
        }


        buttonPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!mediaPlayer.isPlaying()) {
                    mediaPlayer.start();
                    updateSeekBar();
                }
            }
        });

        buttonPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                }
            }
        });

        buttonRewind.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = mediaPlayer.getCurrentPosition();
                mediaPlayer.seekTo(currentPosition - 5000);
            }
        });

        buttonForward.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentPosition = mediaPlayer.getCurrentPosition();
                mediaPlayer.seekTo(currentPosition + 5000);
            }
        });


        // --- 5. مدیریت SeekBar ---
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    mediaPlayer.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });
    }


    private Runnable updateTime = new Runnable() {
        public void run() {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                int currentPosition = mediaPlayer.getCurrentPosition();
                seekBar.setProgress(currentPosition);
                textViewCurrentTime.setText(convertDurationToTime(currentPosition));

                handler.postDelayed(this, 1000);
            }
        }
    };

    private void updateSeekBar() {
        handler.post(updateTime);
    }


    private String convertDurationToTime(long duration) {
        long minutes = (duration / 1000) / 60;
        long seconds = (duration / 1000) % 60;

        return String.format("%d:%02d", minutes, seconds);
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        handler.removeCallbacks(updateTime);
    }
}
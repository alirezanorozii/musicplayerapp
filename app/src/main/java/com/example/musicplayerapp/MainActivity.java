package com.example.musicplayerapp;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    EditText editTextUrl;
    Button buttonSubmit;
    Button buttonClear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextUrl = findViewById(R.id.editTextUrl);
        buttonSubmit = findViewById(R.id.buttonSubmit);
        buttonClear = findViewById(R.id.buttonClear);

        editTextUrl.setText("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3");

        buttonClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editTextUrl.setText("");
                Toast.makeText(MainActivity.this, "فیلد URL پاک شد.", Toast.LENGTH_SHORT).show();
            }
        });


        buttonSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String musicUrl = editTextUrl.getText().toString().trim();

                if (musicUrl.isEmpty()) {
                    editTextUrl.setError("لطفا آدرس موزیک را وارد کنید");
                    return;
                }

                if (isNetworkConnected()) {
                    Toast.makeText(MainActivity.this, "اتصال اینترنت برقرار است.", Toast.LENGTH_LONG).show();

                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent intent = new Intent(MainActivity.this, PlayerActivity.class);
                            intent.putExtra("MUSIC_URL", musicUrl);
                            startActivity(intent);
                        }
                    }, 3000);
                } else {
                    Toast.makeText(MainActivity.this, "خطا: اتصال اینترنت برقرار نیست.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private boolean isNetworkConnected() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
        }
        return false;
    }
}
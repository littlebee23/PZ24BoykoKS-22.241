package com.example.pz24;

import androidx.appcompat.app.AppCompatActivity;

import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private SoundPool mSoundPool;
    private Map<String, Integer> soundPoolMap = new HashMap<>();
    private Map<String, Integer> streamIdMap = new HashMap<>(); // для SoundPool
    private Map<String, MediaPlayer> mediaPlayerMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        createSoundPool();

        // Короткие звуки через SoundPool
        soundPoolMap.put("cat", mSoundPool.load(this, R.raw.cat, 1));
        soundPoolMap.put("dog", mSoundPool.load(this, R.raw.dog, 1));

        // Длинные звуки через MediaPlayer
        loadMediaPlayer("cow", R.raw.cow);
        loadMediaPlayer("pig", R.raw.pig);

        // Кнопки
        ImageButton cat = findViewById(R.id.image_cat);
        ImageButton dog = findViewById(R.id.image_dog);
        ImageButton cow = findViewById(R.id.image_cow);
        ImageButton pig = findViewById(R.id.image_pig);

        cat.setTag("cat");
        dog.setTag("dog");
        cow.setTag("cow");
        pig.setTag("pig");

        cat.setOnClickListener(this);
        dog.setOnClickListener(this);
        cow.setOnClickListener(this);
        pig.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view.getTag() == null) return;
        String tag = view.getTag().toString();

        // SoundPool
        if (soundPoolMap.containsKey(tag)) {
            Integer streamId = streamIdMap.get(tag);
            // Если звук уже играет, не запускаем
            if (streamId == null || streamId == 0) {
                int soundId = soundPoolMap.get(tag);
                int newStreamId = mSoundPool.play(soundId, 1f, 1f, 1, 0, 1f);
                streamIdMap.put(tag, newStreamId);

                // Слушатель окончания звука, чтобы сбросить streamId
                mSoundPool.setOnLoadCompleteListener((soundPool, sampleId, status) -> {
                    // Пока ничего, SoundPool не даёт callback окончания, будем сбрасывать через delay
                });
            }
        }
        // MediaPlayer
        else if (mediaPlayerMap.containsKey(tag)) {
            MediaPlayer mp = mediaPlayerMap.get(tag);
            if (mp != null && !mp.isPlaying()) {
                mp.seekTo(0);
                mp.start();
            }
        }
    }

    private void createSoundPool() {
        if (mSoundPool != null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            AudioAttributes attributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            mSoundPool = new SoundPool.Builder()
                    .setAudioAttributes(attributes)
                    .setMaxStreams(4)
                    .build();
        } else {
            mSoundPool = new SoundPool(4, AudioManager.STREAM_MUSIC, 0);
        }
    }

    private void loadMediaPlayer(String tag, int resId) {
        MediaPlayer mp = MediaPlayer.create(this, resId);
        mediaPlayerMap.put(tag, mp);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mSoundPool != null) {
            mSoundPool.release();
            mSoundPool = null;
        }

        for (MediaPlayer mp : mediaPlayerMap.values()) {
            if (mp != null) {
                mp.release();
            }
        }
        mediaPlayerMap.clear();
    }
}

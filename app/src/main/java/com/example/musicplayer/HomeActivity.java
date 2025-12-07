package com.example.musicplayer;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.musicplayer.auth.LoginActivity;
import com.example.musicplayer.auth.SessionManager;
import com.example.musicplayer.auth.UserManager;
import com.example.musicplayer.music.*;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {
    private SessionManager sessionManager;
    private UserManager userManager;
    private MusicRepository musicRepository;
    private MusicPlayerService musicPlayer;
    private CompositeDisposable disposables;

    private TextView tvWelcome;
    private Button btnLogout;
    private EditText etSearch;
    private Button btnSearch;
    private RecyclerView rvTracks;
    private ProgressBar progressBar;
    private TextView tvNowPlaying;
    private Button btnPlayPause, btnStop;

    private TrackAdapter trackAdapter;
    private MusicTrack currentPlayingTrack;
    private MusicPlayerService.PlayerState currentPlayerState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        disposables = new CompositeDisposable();
        sessionManager = new SessionManager(this);
        userManager = new UserManager(this);
        musicRepository = new MusicRepository(this);
        musicPlayer = new MusicPlayerService(this);

        initViews();
        setupUserInfo();
        setupRecyclerView();
        setupClickListeners();
        setupPlayerObservers();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        btnLogout = findViewById(R.id.btnLogout);
        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        rvTracks = findViewById(R.id.rvTracks);
        progressBar = findViewById(R.id.progressBar);
        tvNowPlaying = findViewById(R.id.tvNowPlaying);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnStop = findViewById(R.id.btnStop);
    }

    private void setupRecyclerView() {
        trackAdapter = new TrackAdapter(new ArrayList<>(), this::onTrackClicked);
        rvTracks.setLayoutManager(new LinearLayoutManager(this));
        rvTracks.setAdapter(trackAdapter);
    }

    private void setupPlayerObservers() {
        disposables.add(musicPlayer.getPlayerStateObservable()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(this::onPlayerStateChanged));

        disposables.add(musicPlayer.getProgressObservable()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(this::onProgressUpdate));
    }

    private void onPlayerStateChanged(MusicPlayerService.PlayerState state) {
        currentPlayerState = state;
        switch (state) {
            case PLAYING:
                btnPlayPause.setText("Пауза");
                if (currentPlayingTrack != null) {
                    trackAdapter.setCurrentPlayingTrack(currentPlayingTrack);
                    trackAdapter.setPlayingState(true);
                    tvNowPlaying.setText("Сейчас играет: " + currentPlayingTrack.getName());
                }
                break;
            case PAUSED:
                btnPlayPause.setText("Продолжить");
                if (currentPlayingTrack != null) {
                    trackAdapter.setPlayingState(false);
                }
                break;
            case STOPPED:
                btnPlayPause.setText("Воспроизвести");
                tvNowPlaying.setText("Музыка не играет");
                trackAdapter.clearPlayingState();
                currentPlayingTrack = null;
                break;
            case LOADING:
                tvNowPlaying.setText("Загрузка...");
                break;
            case ERROR:
                Toast.makeText(this, "Ошибка воспроизведения", Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private void onProgressUpdate(int progress) {
        if (currentPlayingTrack != null) {
            int minutes = progress / 60;
            int seconds = progress % 60;
            String text = String.format("%s - %02d:%02d",
                    currentPlayingTrack.getName(), minutes, seconds);
            tvNowPlaying.setText(text);
        }
    }

    private void onTrackClicked(MusicTrack track) {
        if (currentPlayingTrack != null && currentPlayingTrack.getId().equals(track.getId())) {
            if (currentPlayerState == MusicPlayerService.PlayerState.PLAYING) {
                musicPlayer.pauseTrack();
            } else {
                musicPlayer.resumeTrack();
            }
        } else {
            currentPlayingTrack = track;
            musicPlayer.playTrack(track);
            trackAdapter.setCurrentPlayingTrack(track);
        }
    }

    private void setupUserInfo() {
        String username = sessionManager.getCurrentUser();
        if (username != null) {
            com.example.musicplayer.auth.User user = userManager.getUser(username);
            if (user != null) {
                tvWelcome.setText("Добро пожаловать, " + user.getUsername() + "!");
            }
        }
    }

    private void setupClickListeners() {
        btnLogout.setOnClickListener(v -> logoutUser());
        btnSearch.setOnClickListener(v -> searchTracks());
        btnPlayPause.setOnClickListener(v -> togglePlayPause());
        btnStop.setOnClickListener(v -> musicPlayer.stopTrack());
    }

    private void searchTracks() {
        String query = etSearch.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(this, "Введите запрос для поиска", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        disposables.add(musicRepository.searchTracks(query)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(tracks -> {
                    progressBar.setVisibility(View.GONE);
                    trackAdapter.setTracks(tracks);
                    if (tracks.isEmpty()) {
                        Toast.makeText(this, "Треки не найдены", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Найдено треков: " + tracks.size(), Toast.LENGTH_SHORT).show();
                    }
                }, throwable -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Ошибка поиска: " + throwable.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("HomeActivity", "Search error", throwable);
                }));
    }

    private void togglePlayPause() {
        if (currentPlayingTrack == null) return;

        if (currentPlayerState == MusicPlayerService.PlayerState.PLAYING) {
            musicPlayer.pauseTrack();
        } else {
            musicPlayer.resumeTrack();
        }
    }

    private void logoutUser() {
        new AlertDialog.Builder(this)
                .setTitle("Выход")
                .setMessage("Вы уверены, что хотите выйти?")
                .setPositiveButton("Да", (dialog, which) -> {
                    musicPlayer.release();
                    disposables.dispose();
                    sessionManager.logoutUser();
                    startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        disposables.dispose();
        musicPlayer.release();
    }
}
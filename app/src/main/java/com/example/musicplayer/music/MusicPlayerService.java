package com.example.musicplayer.music;

import android.content.Context;
import android.media.MediaPlayer;
import android.util.Log;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import io.reactivex.rxjava3.subjects.PublishSubject;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class MusicPlayerService {
    private Context context;
    private MediaPlayer mediaPlayer;
    private MusicTrack currentTrack;
    private PublishSubject<PlayerState> playerStateSubject = PublishSubject.create();
    private PublishSubject<Integer> progressSubject = PublishSubject.create();
    private CompositeDisposable disposables = new CompositeDisposable();

    public enum PlayerState {
        IDLE, LOADING, PLAYING, PAUSED, STOPPED, ERROR
    }

    public MusicPlayerService(Context context) {
        this.context = context.getApplicationContext();
        this.mediaPlayer = new MediaPlayer();
        setupMediaPlayerListeners();
    }

    private void setupMediaPlayerListeners() {
        mediaPlayer.setOnPreparedListener(mp -> {
            playerStateSubject.onNext(PlayerState.PLAYING);
            mp.start();
            startProgressUpdates();
        });

        mediaPlayer.setOnCompletionListener(mp -> {
            playerStateSubject.onNext(PlayerState.STOPPED);
            stopProgressUpdates();
        });

        mediaPlayer.setOnErrorListener((mp, what, extra) -> {
            playerStateSubject.onNext(PlayerState.ERROR);
            stopProgressUpdates();
            return true;
        });
    }

    public Observable<PlayerState> getPlayerStateObservable() {
        return playerStateSubject;
    }

    public Observable<Integer> getProgressObservable() {
        return progressSubject;
    }

    public void playTrack(MusicTrack track) {
        currentTrack = track;

        if (track == null || track.getPreviewUrl() == null || track.getPreviewUrl().isEmpty()) {
            Log.e("MusicPlayerService", "No preview URL");
            playerStateSubject.onNext(PlayerState.ERROR);
            return;
        }

        try {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.reset();
            mediaPlayer.setDataSource(track.getPreviewUrl());
            mediaPlayer.prepareAsync();
            playerStateSubject.onNext(PlayerState.LOADING);
        } catch (IOException e) {
            Log.e("MusicPlayerService", "Error setting data source", e);
            playerStateSubject.onNext(PlayerState.ERROR);
        }
    }

    public void pauseTrack() {
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            playerStateSubject.onNext(PlayerState.PAUSED);
            stopProgressUpdates();
        }
    }

    public void resumeTrack() {
        if (!mediaPlayer.isPlaying() && currentTrack != null) {
            mediaPlayer.start();
            playerStateSubject.onNext(PlayerState.PLAYING);
            startProgressUpdates();
        }
    }

    public void stopTrack() {
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
            playerStateSubject.onNext(PlayerState.STOPPED);
            stopProgressUpdates();
        }
    }

    private void startProgressUpdates() {
        stopProgressUpdates();
        disposables.add(Observable.interval(1, TimeUnit.SECONDS, Schedulers.computation())
                .map(tick -> mediaPlayer.getCurrentPosition() / 1000)
                .takeWhile(progress -> mediaPlayer.isPlaying())
                .subscribe(
                        progressSubject::onNext,
                        error -> Log.e("MusicPlayerService", "Progress error", error)
                ));
    }

    private void stopProgressUpdates() {
        disposables.clear();
    }

    public void release() {
        if (mediaPlayer != null) {
            stopTrack();
            mediaPlayer.release();
        }
        disposables.dispose();
    }
}
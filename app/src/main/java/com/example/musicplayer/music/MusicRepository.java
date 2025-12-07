package com.example.musicplayer.music;

import android.content.Context;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.reactivex.rxjava3.core.Observable;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Query;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class MusicRepository {

    public interface DeezerApiService {
        @GET("search/track")
        Observable<DeezerApiModels.DeezerSearchResponse> searchTracks(
                @Query("q") String query,
                @Query("limit") int limit
        );
    }

    private DeezerApiService apiService;

    public MusicRepository(Context context) {
        Gson gson = new GsonBuilder().setLenient().create();

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BASIC);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.deezer.com/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
                .build();

        apiService = retrofit.create(DeezerApiService.class);
    }

    public Observable<List<MusicTrack>> searchTracks(String query) {
        return apiService.searchTracks(query, 20)
                .map(response -> {
                    List<MusicTrack> tracks = new ArrayList<>();

                    if (response != null && response.getData() != null) {
                        for (DeezerApiModels.DeezerTrack track : response.getData()) {
                            try {
                                String artistName = "Неизвестный исполнитель";
                                if (track.getArtist() != null && track.getArtist().getName() != null) {
                                    artistName = track.getArtist().getName();
                                }

                                String albumTitle = "Неизвестный альбом";
                                String imageUrl = "";

                                if (track.getAlbum() != null) {
                                    if (track.getAlbum().getTitle() != null) {
                                        albumTitle = track.getAlbum().getTitle();
                                    }
                                    if (track.getAlbum().getCoverMedium() != null) {
                                        imageUrl = track.getAlbum().getCoverMedium();
                                    }
                                }

                                String previewUrl = track.getPreview() != null ? track.getPreview() : "";

                                if (!previewUrl.isEmpty()) {
                                    MusicTrack musicTrack = new MusicTrack(
                                            String.valueOf(track.getId()),
                                            track.getTitle() != null ? track.getTitle() : "Без названия",
                                            artistName,
                                            albumTitle,
                                            previewUrl,
                                            imageUrl,
                                            track.getDuration()
                                    );
                                    tracks.add(musicTrack);
                                }
                            } catch (Exception e) {
                                Log.e("MusicRepository", "Error parsing track", e);
                            }
                        }
                    }

                    return tracks;
                })
                .onErrorReturn(throwable -> {
                    Log.e("MusicRepository", "Search error", throwable);
                    return new ArrayList<>();
                });
    }
}
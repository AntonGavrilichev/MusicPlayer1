package com.example.musicplayer.music;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class DeezerApiModels {

    public static class DeezerSearchResponse {
        @SerializedName("data")
        private List<DeezerTrack> data;

        public List<DeezerTrack> getData() { return data; }
    }

    public static class DeezerTrack {
        @SerializedName("id")
        private long id;

        @SerializedName("title")
        private String title;

        @SerializedName("duration")
        private int duration;

        @SerializedName("preview")
        private String preview;

        @SerializedName("artist")
        private Artist artist;

        @SerializedName("album")
        private Album album;

        public long getId() { return id; }
        public String getTitle() { return title; }
        public int getDuration() { return duration; }
        public String getPreview() { return preview; }
        public Artist getArtist() { return artist; }
        public Album getAlbum() { return album; }
    }

    public static class Artist {
        @SerializedName("name")
        private String name;

        public String getName() { return name; }
    }

    public static class Album {
        @SerializedName("title")
        private String title;

        @SerializedName("cover_medium")
        private String coverMedium;

        public String getTitle() { return title; }
        public String getCoverMedium() { return coverMedium; }
    }
}
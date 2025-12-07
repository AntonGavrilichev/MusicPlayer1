package com.example.musicplayer.music;

public class MusicTrack {
    private String id;
    private String name;
    private String artist;
    private String album;
    private String previewUrl;
    private String imageUrl;
    private int duration;

    public MusicTrack(String id, String name, String artist, String album,
                      String previewUrl, String imageUrl, int duration) {
        this.id = id;
        this.name = name;
        this.artist = artist;
        this.album = album;
        this.previewUrl = previewUrl;
        this.imageUrl = imageUrl;
        this.duration = duration;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getArtist() { return artist; }
    public String getAlbum() { return album; }
    public String getPreviewUrl() { return previewUrl; }
    public String getImageUrl() { return imageUrl; }
    public int getDuration() { return duration; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MusicTrack that = (MusicTrack) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
package com.example.musicplayer.music;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.musicplayer.R;
import java.util.List;
import java.util.function.Consumer;

public class TrackAdapter extends RecyclerView.Adapter<TrackAdapter.ViewHolder> {
    private List<MusicTrack> tracks;
    private Consumer<MusicTrack> onTrackClickListener;
    private MusicTrack currentPlayingTrack;
    private boolean isCurrentlyPlaying = false;

    public TrackAdapter(List<MusicTrack> tracks, Consumer<MusicTrack> onTrackClickListener) {
        this.tracks = tracks;
        this.onTrackClickListener = onTrackClickListener;
    }

    public void setTracks(List<MusicTrack> tracks) {
        this.tracks = tracks;
        notifyDataSetChanged();
    }

    public void setCurrentPlayingTrack(MusicTrack track) {
        this.currentPlayingTrack = track;
        this.isCurrentlyPlaying = (track != null);
        notifyDataSetChanged();
    }

    public void setPlayingState(boolean isPlaying) {
        this.isCurrentlyPlaying = isPlaying;
        if (currentPlayingTrack != null) {
            notifyDataSetChanged();
        }
    }

    public void clearPlayingState() {
        this.currentPlayingTrack = null;
        this.isCurrentlyPlaying = false;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_track, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MusicTrack track = tracks.get(position);
        boolean isCurrentTrack = currentPlayingTrack != null &&
                currentPlayingTrack.getId().equals(track.getId());
        holder.bind(track, isCurrentTrack, isCurrentlyPlaying);
    }

    @Override
    public int getItemCount() {
        return tracks != null ? tracks.size() : 0;
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTrackName, tvArtist, tvAlbum, tvDuration;
        private ImageView ivAlbumArt;
        private ImageButton btnPlay;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTrackName = itemView.findViewById(R.id.tvTrackName);
            tvArtist = itemView.findViewById(R.id.tvArtist);
            tvAlbum = itemView.findViewById(R.id.tvAlbum);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            ivAlbumArt = itemView.findViewById(R.id.ivAlbumArt);
            btnPlay = itemView.findViewById(R.id.btnPlay);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    onTrackClickListener.accept(tracks.get(position));
                }
            });

            btnPlay.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    onTrackClickListener.accept(tracks.get(position));
                }
            });
        }

        public void bind(MusicTrack track, boolean isCurrentTrack, boolean isPlaying) {
            tvTrackName.setText(track.getName());
            tvArtist.setText(track.getArtist());

            if (tvAlbum != null) {
                tvAlbum.setText(track.getAlbum());
            }

            if (tvDuration != null) {
                int minutes = track.getDuration() / 60;
                int seconds = track.getDuration() % 60;
                String durationText = String.format("%02d:%02d", minutes, seconds);
                tvDuration.setText(durationText);
            }

            if (isCurrentTrack && isPlaying) {
                btnPlay.setImageResource(R.drawable.ic_pause);
            } else {
                btnPlay.setImageResource(R.drawable.ic_play);
            }

            if (track.getImageUrl() != null && !track.getImageUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(track.getImageUrl())
                        .placeholder(R.drawable.ic_music_note)
                        .error(R.drawable.ic_music_note)
                        .centerCrop()
                        .into(ivAlbumArt);
            } else {
                ivAlbumArt.setImageResource(R.drawable.ic_music_note);
            }

            if (isCurrentTrack) {
                itemView.setBackgroundResource(R.color.selected_track);
            } else {
                itemView.setBackgroundResource(android.R.color.transparent);
            }
        }
    }
}
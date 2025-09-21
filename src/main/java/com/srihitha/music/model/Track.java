package com.srihitha.music.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tracks")
public class Track {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String title;
  private String artistName;
  private Integer duration; // seconds (optional)
  private String audioPath; // e.g., uploads/media/uuid.mp3
  private String coverPath;
  private Boolean isPublic = true;

  // --- Getters and Setters ---
  public Long getId() {
    return id;
  }
  public void setId(Long id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }
  public void setTitle(String title) {
    this.title = title;
  }

  public String getArtistName() {
    return artistName;
  }
  public void setArtistName(String artistName) {
    this.artistName = artistName;
  }

  public Integer getDuration() {
    return duration;
  }
  public void setDuration(Integer duration) {
    this.duration = duration;
  }

  public String getAudioPath() {
    return audioPath;
  }
  public void setAudioPath(String audioPath) {
    this.audioPath = audioPath;
  }

  public String getCoverPath() {
    return coverPath;
  }
  public void setCoverPath(String coverPath) {
    this.coverPath = coverPath;
  }

  public Boolean getIsPublic() {
    return isPublic;
  }
  public void setIsPublic(Boolean isPublic) {
    this.isPublic = isPublic;
  }
}

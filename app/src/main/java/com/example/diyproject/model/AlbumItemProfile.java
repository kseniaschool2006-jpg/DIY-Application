package com.example.diyproject.model;

public class AlbumItemProfile {

    public long id;
    public String title;
    public int count;
    public int cover1, cover2, cover3;
    public String coverUrl1, coverUrl2, coverUrl3;
    public boolean isAddButton;

    public AlbumItemProfile(long id, String title, int count, String coverUrl1, String coverUrl2, String coverUrl3) {
        this.id = id;
        this.title = title;
        this.count = count;
        this.coverUrl1 = coverUrl1;
        this.coverUrl2 = coverUrl2;
        this.coverUrl3 = coverUrl3;
    }

    public AlbumItemProfile(long id, String title, int count, int cover1, int cover2, int cover3) {
        this.id = id;
        this.title = title;
        this.count = count;
        this.cover1 = cover1;
        this.cover2 = cover2;
        this.cover3 = cover3;
    }

    public AlbumItemProfile(boolean isAddButton) {
        this.isAddButton = isAddButton;
    }

    public long getId() {
        return id;
    }
}

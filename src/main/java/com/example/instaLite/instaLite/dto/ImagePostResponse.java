package com.example.instaLite.instaLite.dto;

public class ImagePostResponse {
    private final String id;
    private final String imageUrl;
    private final String title;
    private final String tag;
    private final String createdAt;

    public ImagePostResponse(String id, String imageUrl, String title, String tag, String createdAt) {
        this.id = id;
        this.imageUrl = imageUrl;
        this.title = title;
        this.tag = tag;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getTitle() {
        return title;
    }

    public String getTag() {
        return tag;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}

package com.artsybysam.api.driveconfig.model;

import java.time.Instant;

/**
 * Represents an admin-managed Google Drive folder used by an Artsy By Sam gallery.
 *
 * <p>The Drive URL may point to a publicly shared folder owned by any Google account.
 * The folder ID is stored separately so integrations do not need to parse the URL
 * every time the gallery is read.</p>
 */
public class DriveConfiguration {

    private String id;
    private String galleryName;
    private String driveUrl;
    private String folderId;
    private GalleryType galleryType;
    private boolean active;
    private boolean published;
    private Instant createdAt;
    private Instant updatedAt;

    public DriveConfiguration() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getGalleryName() {
        return galleryName;
    }

    public void setGalleryName(String galleryName) {
        this.galleryName = galleryName;
    }

    public String getDriveUrl() {
        return driveUrl;
    }

    public void setDriveUrl(String driveUrl) {
        this.driveUrl = driveUrl;
    }

    public String getFolderId() {
        return folderId;
    }

    public void setFolderId(String folderId) {
        this.folderId = folderId;
    }

    public GalleryType getGalleryType() {
        return galleryType;
    }

    public void setGalleryType(GalleryType galleryType) {
        this.galleryType = galleryType;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}

package com.filespace.file;

import java.util.Arrays;
import java.util.Optional;


public enum FileType {

    JPEG("image/jpeg", "jpg", FileCategory.IMAGE),
    PNG("image/png", "png", FileCategory.IMAGE),
    GIF("image/gif", "gif", FileCategory.IMAGE),
    WEBP("image/webp", "webp", FileCategory.IMAGE),

    MP4("video/mp4", "mp4", FileCategory.VIDEO),
    QUICKTIME("video/quicktime", "mov", FileCategory.VIDEO),
    WEBM("video/webm", "webm", FileCategory.VIDEO),
    MATROSKA("video/x-matroska", "mkv", FileCategory.VIDEO),

    PDF("application/pdf", "pdf", FileCategory.DOCUMENT);

    private final String mimeType;
    private final String extension;
    private final FileCategory category;

    FileType(String mimeType, String extension, FileCategory category) {
        this.mimeType = mimeType;
        this.extension = extension;
        this.category = category;
    }

    public static Optional<FileType> fromMimeType(String mimeType) {
        return Arrays.stream(values())
                .filter(type -> type.mimeType.equalsIgnoreCase(mimeType))
                .findFirst();
    }

    public String mimeType() {
        return mimeType;
    }

    public String extension() {
        return extension;
    }

    public FileCategory category() {
        return category;
    }
}

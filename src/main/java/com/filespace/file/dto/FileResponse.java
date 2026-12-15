package com.filespace.file.dto;

import java.time.Instant;
import java.util.UUID;

import com.filespace.file.FileCategory;
import com.filespace.file.StoredFile;

public record FileResponse(
        UUID id,
        String name,
        String contentType,
        FileCategory category,
        long sizeBytes,
        String checksumSha256,
        Instant createdAt) {

    public static FileResponse from(StoredFile file) {
        return new FileResponse(file.getId(), file.getOriginalName(), file.getContentType(), file.getCategory(),
                file.getSizeBytes(), file.getChecksumSha256(), file.getCreatedAt());
    }
}

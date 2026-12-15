package com.filespace.file;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.filespace.file.dto.DownloadUrlResponse;
import com.filespace.shared.exception.InvalidFileException;
import com.filespace.shared.exception.ResourceNotFoundException;
import com.filespace.storage.ObjectStorage;
import com.filespace.storage.StorageProperties;

@Service
public class FileService {

    private static final Logger log = LoggerFactory.getLogger(FileService.class);
    private static final int MAX_NAME_LENGTH = 255;

    private final StoredFileRepository repository;
    private final ObjectStorage storage;
    private final FileTypeDetector typeDetector;
    private final StorageProperties storageProperties;

    public FileService(StoredFileRepository repository, ObjectStorage storage,
                       FileTypeDetector typeDetector, StorageProperties storageProperties) {
        this.repository = repository;
        this.storage = storage;
        this.typeDetector = typeDetector;
        this.storageProperties = storageProperties;
    }





    public StoredFile upload(UUID ownerId, MultipartFile upload) {
        if (upload.isEmpty()) {
            throw new InvalidFileException("The file is empty");
        }
        String originalName = sanitizeName(upload.getOriginalFilename());

        try (InputStream content = new BufferedInputStream(upload.getInputStream())) {
            FileType type = typeDetector.detect(content, originalName);
            String storageKey = buildStorageKey(ownerId, type);

            MessageDigest sha256 = newSha256();
            storage.put(storageKey, new DigestInputStream(content, sha256), upload.getSize(), type.mimeType());
            String checksum = HexFormat.of().formatHex(sha256.digest());

            return saveOrDiscardObject(new StoredFile(ownerId, originalName, storageKey, type, upload.getSize(), checksum));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the uploaded file", e);
        }
    }

    @Transactional(readOnly = true)
    public Page<StoredFile> list(UUID ownerId, FileCategory category, Pageable pageable) {
        return category == null
                ? repository.findByOwnerId(ownerId, pageable)
                : repository.findByOwnerIdAndCategory(ownerId, category, pageable);
    }

    @Transactional(readOnly = true)
    public StoredFile get(UUID ownerId, UUID fileId) {

        return repository.findByIdAndOwnerId(fileId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));
    }

    public FileContent open(UUID ownerId, UUID fileId) {
        StoredFile file = get(ownerId, fileId);
        return new FileContent(file, storage.get(file.getStorageKey()));
    }

    public DownloadUrlResponse createDownloadUrl(UUID ownerId, UUID fileId) {
        StoredFile file = get(ownerId, fileId);
        Instant expiresAt = Instant.now().plus(storageProperties.downloadUrlTtl());
        String url = storage.createDownloadUrl(file.getStorageKey(), file.getOriginalName(),
                storageProperties.downloadUrlTtl()).toString();
        return new DownloadUrlResponse(url, expiresAt);
    }


    public void delete(UUID ownerId, UUID fileId) {
        StoredFile file = get(ownerId, fileId);
        repository.delete(file);
        try {
            storage.delete(file.getStorageKey());
        } catch (RuntimeException e) {
            log.warn("File {} deleted, but its object {} could not be removed", file.getId(), file.getStorageKey(), e);
        }
    }

    private StoredFile saveOrDiscardObject(StoredFile file) {
        try {
            return repository.save(file);
        } catch (RuntimeException e) {
            storage.delete(file.getStorageKey());
            throw e;
        }
    }

    private static String buildStorageKey(UUID ownerId, FileType type) {
        return "users/%s/%s.%s".formatted(ownerId, UUID.randomUUID(), type.extension());
    }

    private static String sanitizeName(String originalFilename) {
        String name = StringUtils.getFilename(StringUtils.cleanPath(
                originalFilename == null ? "" : originalFilename.replace('\\', '/')));
        if (!StringUtils.hasText(name)) {
            return "file";
        }
        name = name.replaceAll("\\p{Cntrl}", "").strip();
        return name.length() > MAX_NAME_LENGTH ? name.substring(name.length() - MAX_NAME_LENGTH) : name;
    }

    private static MessageDigest newSha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}

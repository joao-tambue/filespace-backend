package com.filespace.file;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoredFileRepository extends JpaRepository<StoredFile, UUID> {

    Optional<StoredFile> findByIdAndOwnerId(UUID id, UUID ownerId);

    Page<StoredFile> findByOwnerId(UUID ownerId, Pageable pageable);

    Page<StoredFile> findByOwnerIdAndCategory(UUID ownerId, FileCategory category, Pageable pageable);
}

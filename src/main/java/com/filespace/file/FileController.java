package com.filespace.file;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.filespace.file.dto.DownloadUrlResponse;
import com.filespace.file.dto.FileResponse;
import com.filespace.security.AuthenticatedUser;
import com.filespace.shared.web.PageResponse;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileResponse> upload(@AuthenticationPrincipal AuthenticatedUser user,
                                               @RequestPart("file") MultipartFile file) {
        StoredFile stored = fileService.upload(user.id(), file);
        return ResponseEntity.created(URI.create("/api/files/" + stored.getId()))
                .body(FileResponse.from(stored));
    }

    @GetMapping
    public PageResponse<FileResponse> list(@AuthenticationPrincipal AuthenticatedUser user,
                                           @RequestParam(required = false) FileCategory category,
                                           @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
                                           Pageable pageable) {
        return PageResponse.from(fileService.list(user.id(), category, pageable), FileResponse::from);
    }

    @GetMapping("/{id}")
    public FileResponse get(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID id) {
        return FileResponse.from(fileService.get(user.id(), id));
    }





    @GetMapping("/{id}/content")
    public ResponseEntity<InputStreamResource> content(@AuthenticationPrincipal AuthenticatedUser user,
                                                       @PathVariable UUID id,
                                                       @RequestParam(defaultValue = "false") boolean download) {
        FileContent content = fileService.open(user.id(), id);
        StoredFile file = content.file();
        ContentDisposition disposition = (download ? ContentDisposition.attachment() : ContentDisposition.inline())
                .filename(file.getOriginalName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.getContentType()))
                .contentLength(file.getSizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .cacheControl(CacheControl.noCache().cachePrivate())
                .body(new InputStreamResource(content.stream()));
    }


    @GetMapping("/{id}/download-url")
    public DownloadUrlResponse downloadUrl(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID id) {
        return fileService.createDownloadUrl(user.id(), id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable UUID id) {
        fileService.delete(user.id(), id);
        return ResponseEntity.noContent().build();
    }
}

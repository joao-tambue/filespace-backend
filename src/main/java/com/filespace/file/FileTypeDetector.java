package com.filespace.file;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import org.apache.tika.Tika;
import org.springframework.stereotype.Component;

import com.filespace.shared.exception.InvalidFileException;





@Component
public class FileTypeDetector {

    private final Tika tika = new Tika();




    public FileType detect(InputStream content, String fileName) {
        if (!content.markSupported()) {
            throw new IllegalArgumentException("The stream must support mark/reset");
        }
        String mimeType;
        try {
            mimeType = tika.detect(content, fileName);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the uploaded file", e);
        }
        return FileType.fromMimeType(mimeType)
                .orElseThrow(() -> new InvalidFileException(
                        "Unsupported file type '" + mimeType + "'. Accepted: images (JPEG, PNG, GIF, WebP), "
                                + "videos (MP4, MOV, WebM, MKV) and PDF documents"));
    }
}

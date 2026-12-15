package com.filespace.file;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import com.filespace.shared.exception.InvalidFileException;

class FileTypeDetectorTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0, 0, 0, 0x0D, 'I', 'H', 'D', 'R'};
    private static final byte[] PDF = "%PDF-1.7\n%âãÏÓ\n".getBytes(StandardCharsets.ISO_8859_1);
    private static final byte[] MP4 = {0, 0, 0, 0x18, 'f', 't', 'y', 'p', 'm', 'p', '4', '2', 0, 0, 0, 0, 'i', 's', 'o', 'm', 'm', 'p', '4', '2'};

    private final FileTypeDetector detector = new FileTypeDetector();

    @Test
    void detectsByContentNotByName() {
        assertThat(detector.detect(stream(PNG), "holiday.pdf")).isEqualTo(FileType.PNG);
        assertThat(detector.detect(stream(PDF), "report")).isEqualTo(FileType.PDF);
        assertThat(detector.detect(stream(MP4), "clip.mp4")).isEqualTo(FileType.MP4);
    }

    @Test
    void leavesStreamAtStart() throws IOException {
        InputStream content = stream(PNG);
        detector.detect(content, "image.png");

        assertThat(content.readAllBytes()).isEqualTo(PNG);
    }

    @Test
    void rejectsUnsupportedContentEvenWithAllowedExtension() {
        byte[] executable = {'M', 'Z', (byte) 0x90, 0, 3, 0, 0, 0, 4, 0, 0, 0, (byte) 0xFF, (byte) 0xFF};

        assertThatThrownBy(() -> detector.detect(stream(executable), "photo.jpg"))
                .isInstanceOf(InvalidFileException.class);
    }

    private static InputStream stream(byte[] bytes) {
        return new BufferedInputStream(new ByteArrayInputStream(bytes));
    }
}

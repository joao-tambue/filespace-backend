package com.filespace.file;

import java.io.InputStream;


public record FileContent(StoredFile file, InputStream stream) {
}

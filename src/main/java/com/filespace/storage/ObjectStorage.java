package com.filespace.storage;

import java.io.InputStream;
import java.net.URL;
import java.time.Duration;


public interface ObjectStorage {

    void put(String key, InputStream content, long sizeBytes, String contentType);

    InputStream get(String key);


    URL createDownloadUrl(String key, String fileName, Duration expiresIn);

    void delete(String key);
}

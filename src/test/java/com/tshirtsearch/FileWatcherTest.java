package com.tshirtsearch;

import com.tshirtsearch.store.TShirtStore;
import com.tshirtsearch.watcher.FileWatcher;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FileWatcherTest {

    private File tempDir;

    @AfterEach
    void cleanup() throws Exception {
        if (tempDir != null && tempDir.exists()) {
            Files.walk(tempDir.toPath()).map(java.nio.file.Path::toFile).forEach(File::delete);
        }
        TShirtStore.getInstance().clear();
    }

    @Test
    void testWatcherLoads() throws Exception {
        tempDir = Files.createTempDirectory("watcherTest").toFile();
        File f = new File(tempDir, "BrandX.csv");
        try (FileWriter fw = new FileWriter(f)) {
            fw.write("name,color,gender,size,price,rating,available\n");
            fw.write("WWatcher Tee,Blue,M,M,499.0,4.1,true\n");
        }
        FileWatcher watcher = new FileWatcher(tempDir.getAbsolutePath());
        watcher.run();
        List all = TShirtStore.getInstance().getAll();
        assertFalse(all.isEmpty());
    }
}
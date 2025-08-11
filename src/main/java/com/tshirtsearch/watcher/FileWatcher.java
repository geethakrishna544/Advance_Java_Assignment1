package com.tshirtsearch.watcher;

import com.tshirtsearch.loader.CSVLoader;
import com.tshirtsearch.model.TShirt;
import com.tshirtsearch.store.TShirtStore;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;

public class FileWatcher implements Runnable {

    private final String dir;
    private final CSVLoader loader = new CSVLoader();
    private final Set<String> loaded = new HashSet<>();

    public FileWatcher(String dir) {
        this.dir = dir;
    }

    @Override
    public void run() {
        try {
            File folder = Paths.get(dir).toFile();
            if (!folder.exists()) return;
            File[] files = folder.listFiles((d, n) -> n.toLowerCase().endsWith(".csv"));
            if (files == null) return;
            for (File f : files) {
                if (!loaded.contains(f.getName())) {
                    try {
                        List<TShirt> list = loader.load(f);
                        TShirtStore.getInstance().addAll(list);
                        loaded.add(f.getName());
                        System.out.println("Loaded " + f.getName() + " (" + list.size() + " items)"); 
                    } catch (IOException e) {
                        System.err.println("Failed to load " + f.getName() + ": " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("FileWatcher error: " + e.getMessage());
        }
    }
}
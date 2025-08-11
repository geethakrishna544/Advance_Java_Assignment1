package com.tshirtsearch;

import com.tshirtsearch.loader.CSVLoader;
import com.tshirtsearch.model.TShirt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileWriter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class CSVLoaderTest {

    private File tempFile;

    @BeforeEach
    void setUp() throws Exception {
        tempFile = File.createTempFile("TestBrand", ".csv");
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("name,color,gender,size,price,rating,available\n");
            fw.write("Temp Tee,Red,M,M,599.0,4.5,true\n");
        }
    }

    @Test
    void testLoad() throws Exception {
        CSVLoader loader = new CSVLoader();
        List<TShirt> list = loader.load(tempFile);
        assertEquals(1, list.size());
        TShirt t = list.get(0);
        assertEquals("Temp Tee", t.getName());
    }
}
package com.tshirtsearch.loader;

import com.tshirtsearch.model.TShirt;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class CSVLoader {

    public List<TShirt> load(File f) throws IOException {
        List<TShirt> list = new ArrayList<>();
        try (FileReader fr = new FileReader(f);
             CSVParser parser = new CSVParser(fr, CSVFormat.DEFAULT.withFirstRecordAsHeader().withTrim())) {
            for (CSVRecord r : parser) {
                String name = r.get("name"); // header names assumed lowercase
                String color = r.get("color");
                String gender = r.get("gender");
                String size = r.get("size");
                double price = Double.parseDouble(r.get("price"));
                double rating = Double.parseDouble(r.get("rating"));
                boolean available = Boolean.parseBoolean(r.get("available"));
                String brand = f.getName().replaceFirst("\\.csv$", "");
                TShirt t = new TShirt(name, color, gender, size, price, rating, available, brand);
                list.add(t);
            }
        }
        return list;
    }
}
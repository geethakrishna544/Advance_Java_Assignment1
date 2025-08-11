package com.tshirtsearch;

import com.tshirtsearch.model.TShirt;
import com.tshirtsearch.search.SearchService;
import com.tshirtsearch.store.TShirtStore;
import com.tshirtsearch.watcher.FileWatcher;

import java.io.InputStream;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) {
        Properties prop = new Properties();
        try (InputStream in = Main.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) prop.load(in);
        } catch (Exception e) {
            System.err.println("Could not load config.properties: " + e.getMessage());
        }

        String dir = prop.getProperty("csv.directory", "./data");
        int interval = Integer.parseInt(prop.getProperty("file.check.interval", "30"));

        // start file watcher
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        FileWatcher watcher = new FileWatcher(dir);
        scheduler.scheduleAtFixedRate(watcher, 0, interval, TimeUnit.SECONDS);

        Scanner sc = new Scanner(System.in);
        SearchService service = new SearchService();

        System.out.println("Welcome to T-Shirt Search. Type 'exit' at any prompt to quit.");

        while (true) {
            System.out.print("Color (or blank): "); String color = toNull(sc.nextLine()); if (exit(color)) break;
            System.out.print("Size (or blank): "); String size = toNull(sc.nextLine()); if (exit(size)) break;
            System.out.print("Gender (M/F or blank): "); String gender = toNull(sc.nextLine()); if (exit(gender)) break;
            System.out.print("Output preference (price/rating/price_rating): "); String pref = toNull(sc.nextLine()); if (exit(pref)) break;
            System.out.print("Partial name (or blank): "); String partial = toNull(sc.nextLine()); if (exit(partial)) break;
            System.out.print("Wildcard pattern (use *): "); String wildcard = toNull(sc.nextLine()); if (exit(wildcard)) break;
            System.out.print("Min price (or blank): "); Double min = parseDouble(sc.nextLine()); 
            System.out.print("Max price (or blank): "); Double max = parseDouble(sc.nextLine());
            System.out.print("Exclude colors (comma separated): "); Set<String> exclColors = toSet(sc.nextLine());
            System.out.print("Exclude sizes (comma separated): "); Set<String> exclSizes = toSet(sc.nextLine());
            System.out.print("Use OR logic between color and size? (y/n): "); boolean useOr = sc.nextLine().trim().equalsIgnoreCase("y");

            List<TShirt> results = service.search(TShirtStore.getInstance().getAll(),
                    color, size, gender, pref, partial, wildcard, min, max, exclColors, exclSizes, useOr);

            if (results.isEmpty()) {
                System.out.println("No T-shirts found matching your criteria.");
            } else {
                results.forEach(System.out::println);
            }

            System.out.print("Search again? (y/n): ");
            String again = sc.nextLine();
            if (!"y".equalsIgnoreCase(again)) break;
        }

        scheduler.shutdownNow();
        System.out.println("Goodbye.");
    }

    private static String toNull(String s) {
        if (s == null) return null;
        s = s.trim();
        return s.isEmpty() ? null : s;
    }

    private static boolean exit(String s) {
        return s != null && s.equalsIgnoreCase("exit");
    }

    private static Double parseDouble(String s) {
        try {
            s = s.trim();
            if (s.isEmpty()) return null;
            return Double.parseDouble(s);
        } catch (Exception e) { return null; }
    }

    private static Set<String> toSet(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        String[] parts = s.split(",");
        Set<String> set = new HashSet<>();
        for (String p : parts) set.add(p.trim().toLowerCase());
        return set;
    }
}
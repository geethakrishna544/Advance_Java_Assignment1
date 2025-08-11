package com.tshirtsearch.store;

import com.tshirtsearch.model.TShirt;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class TShirtStore {
    private static final TShirtStore INSTANCE = new TShirtStore();
    private final ConcurrentHashMap<String, TShirt> map = new ConcurrentHashMap<>(); // key: brand|name|size|color

    private TShirtStore() {}

    public static TShirtStore getInstance() { return INSTANCE; }

    private String keyFor(TShirt t) {
        return String.join("|", t.getBrand(), t.getName(), t.getSize(), t.getColor()).toLowerCase();
    }

    public void addAll(Collection<TShirt> list) {
        for (TShirt t : list) {
            map.putIfAbsent(keyFor(t), t);
        }
    }

    public void add(TShirt t) {
        map.putIfAbsent(keyFor(t), t);
    }

    public List<TShirt> getAll() {
        return new ArrayList<>(map.values());
    }

    public void clear() {
        map.clear();
    }
}
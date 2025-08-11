package com.tshirtsearch.search;

import com.tshirtsearch.model.TShirt;

import java.util.*;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class SearchService {

    public List<TShirt> search(Collection<TShirt> source,
                               String color, String size, String gender,
                               String outputPreference,
                               String partialName, String wildcard,
                               Double minPrice, Double maxPrice,
                               Set<String> excludedColors, Set<String> excludedSizes,
                               boolean useOrLogic) {

        Predicate<TShirt> available = TShirt::isAvailable;
        Predicate<TShirt> genderPred = t -> gender == null || t.getGender().equalsIgnoreCase(gender);
        Predicate<TShirt> colorPred = t -> color == null || t.getColor().equalsIgnoreCase(color);
        Predicate<TShirt> sizePred = t -> size == null || t.getSize().equalsIgnoreCase(size);
        Predicate<TShirt> minP = t -> minPrice == null || t.getPrice() >= minPrice;
        Predicate<TShirt> maxP = t -> maxPrice == null || t.getPrice() <= maxPrice;
        Predicate<TShirt> excludeColorPred = t -> excludedColors == null || !excludedColors.contains(t.getColor().toLowerCase());
        Predicate<TShirt> excludeSizePred = t -> excludedSizes == null || !excludedSizes.contains(t.getSize().toLowerCase());
        Predicate<TShirt> namePred = createNamePredicate(partialName, wildcard);

        Predicate<TShirt> combinedColorSize = t -> {
            if (color == null && size == null) return true;
            boolean c = colorPred.test(t);
            boolean s = sizePred.test(t);
            return useOrLogic ? (c || s) : (c && s);
        };

        Comparator<TShirt> comparator = getComparator(outputPreference);

        return source.stream()
                .filter(available)
                .filter(genderPred)
                .filter(minP)
                .filter(maxP)
                .filter(excludeColorPred)
                .filter(excludeSizePred)
                .filter(namePred)
                .filter(combinedColorSize)
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    private Predicate<TShirt> createNamePredicate(String partial, String wildcard) {
        Predicate<TShirt> p1 = t -> true;
        Predicate<TShirt> p2 = t -> true;
        if (partial != null && !partial.trim().isEmpty()) {
            String lower = partial.toLowerCase();
            p1 = t -> t.getName().toLowerCase().contains(lower);
        }
        if (wildcard != null && !wildcard.trim().isEmpty()) {
            String regex = "^" + Pattern.quote(wildcard).replace("\\*", ".*") + "$";
            Pattern pat = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
            p2 = t -> pat.matcher(t.getName()).find();
        }
        return p1.and(p2);
    }

    private Comparator<TShirt> getComparator(String pref) {
        if (pref == null) pref = "price";
        switch (pref.toLowerCase()) {
            case "price": return Comparator.comparingDouble(TShirt::getPrice);
            case "rating": return Comparator.comparingDouble(TShirt::getRating).reversed();
            case "price_rating": return Comparator.comparingDouble(TShirt::getPrice)
                    .thenComparing(Comparator.comparingDouble(TShirt::getRating).reversed());
            default: return Comparator.comparingDouble(TShirt::getPrice);
        }
    }
}
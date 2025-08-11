package com.tshirtsearch;

import com.tshirtsearch.model.TShirt;
import com.tshirtsearch.search.SearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class SearchServiceTest {
    private List<TShirt> list;
    private SearchService service;

    @BeforeEach
    void setup() {
        list = new ArrayList<>();
        list.add(new TShirt("Nike Air Tee","Black","M","M",750.0,4.5,true,"Nike"));
        list.add(new TShirt("Puma Classic Tee","Black","F","L",700.0,4.2,true,"Puma"));
        list.add(new TShirt("Adidas Pro Tee","Green","F","M",900.0,4.8,true,"Adidas"));
        list.add(new TShirt("Nike Graphic Tee","Blue","M","S",800.0,3.5,false,"Nike"));
        service = new SearchService();
    }

    @Test
    void testBasicFilterAndSort() {
        List<TShirt> res = service.search(list, "Black", null, null, "price_rating", null, null, null, null, null, null, false);
        assertEquals(2, res.size());
        assertTrue(res.get(0).getPrice() <= res.get(1).getPrice());
    }

    @Test
    void testPartialAndWildcard() {
        List<TShirt> res = service.search(list, null, null, null, "price", "Pro", "Puma*Tee", null, null, null, null, false);
        assertTrue(res.isEmpty()); // no match for both
        List<TShirt> res2 = service.search(list, null, null, null, "price", "Pro", null, null, null, null, null, false);
        assertEquals(1, res2.size());
    }

    @Test
    void testPriceRangeAndExclusions() {
        Set<String> excl = new HashSet<>(Arrays.asList("green"));
        List<TShirt> res = service.search(list, null, null, null, "price", null, null, 600.0, 800.0, excl, null, false);
        assertTrue(res.stream().noneMatch(t -> t.getColor().equalsIgnoreCase("green")));
        assertTrue(res.stream().allMatch(t -> t.getPrice()>=600 && t.getPrice()<=800));
    }

    @Test
    void testOrLogicColorSize() {
        List<TShirt> res = service.search(list, "Black", "S", null, "price", null, null, null, null, null, null, true);
        assertTrue(res.stream().anyMatch(t -> t.getColor().equalsIgnoreCase("black")));
    }
}
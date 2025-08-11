package com.tshirtsearch;

import com.tshirtsearch.loader.CSVLoader;
import com.tshirtsearch.model.TShirt;
import com.tshirtsearch.store.TShirtStore;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class MainParameterizedTest {

    static class FakeLoader extends CSVLoader {
        @Override
        public java.util.List<TShirt> load(java.io.File f) {
            return Arrays.asList(new TShirt("Classic Tee","Red","M","M",499.0,4.5,true,"Fake"),
                    new TShirt("Blue Tee","Blue","L","F",599.0,4.0,true,"Fake"));
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    public void testMain(boolean useMock) throws Exception {
        // seed store if mock
        if (useMock) {
            TShirtStore.getInstance().clear();
            TShirtStore.getInstance().addAll(new FakeLoader().load(new java.io.File("fake.csv")));
        }

        String input = String.join(System.lineSeparator(),
                "Red", // color
                "M",   // size
                "M",   // gender
                "price", // pref
                "", // partial
                "", // wildcard
                "", // min
                "", // max
                "", // excl colors
                "", // excl sizes
                "n", // or logic
                "n"  // search again? -> exit
        ) + System.lineSeparator();

        InputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8.name());

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        try {
            System.setIn(in);
            System.setOut(ps);
            Main.main(new String[]{});
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        String out = baos.toString(StandardCharsets.UTF_8.name());
        assertTrue(out.length() > 0);
    }
}
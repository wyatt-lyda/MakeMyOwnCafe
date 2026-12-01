package cafe.game;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    private String runMain(String input) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setIn(new ByteArrayInputStream(input.getBytes()));
            System.setOut(new PrintStream(output));

            Main.main(new String[0]);

            return output.toString();
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    void testCorrectHotLatte() {
        String output = runMain("1\n1\n2\n2\n4\n");

        assertTrue(output.contains("Welcome to the cafe!"));
        assertTrue(output.contains("You scored: 100/100"));
    }

    @Test
    void testInvalidInputsAndIcedDrink() {
        String output = runMain("9\n2\n9\n3\n4\n");

        assertTrue(output.contains("Please enter 1 or 2."));
        assertTrue(output.contains("Please enter 1, 2, or 4.")
                || output.contains("Please enter 1, 2, 3, or 4."));
        assertTrue(output.contains("You scored:"));
    }
}
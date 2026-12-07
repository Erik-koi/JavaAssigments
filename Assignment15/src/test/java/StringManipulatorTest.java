import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StringManipulatorTest {
    private final StringManipulator manipulator = new StringManipulator();

    @Test
    void concatenatesStrings() {
        assertEquals("Hello, world!", manipulator.concatenate("Hello, ", "world!"));
    }

    @Test
    void findsStringLength() {
        assertEquals(5, manipulator.findLength("Hello"));
    }

    @Test
    void convertsToUpperCase() {
        assertEquals("HELLO", manipulator.convertToUpperCase("Hello"));
    }

    @Test
    void convertsToLowerCase() {
        assertEquals("hello", manipulator.convertToLowerCase("Hello"));
    }

    @Test
    void checksForSubstring() {
        assertTrue(manipulator.containsSubstring("Hello, world!", "world"));
        assertFalse(manipulator.containsSubstring("Hello, world!", "Java"));
    }
}

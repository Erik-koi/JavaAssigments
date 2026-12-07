import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PalindromeCheckerTest {
    private final PalindromeChecker checker = new PalindromeChecker();

    @Test
    void recognizesSimplePalindrome() {
        assertTrue(checker.isPalindrome("radar"));
    }

    @Test
    void ignoresCapitalizationSpacesAndPunctuation() {
        assertTrue(checker.isPalindrome("A man, a plan, a canal: Panama!"));
    }

    @Test
    void rejectsNonPalindromes() {
        assertFalse(checker.isPalindrome("hello"));
        assertFalse(checker.isPalindrome("openai"));
    }

    @Test
    void considersEmptyAndNonAlphanumericStringsPalindromes() {
        assertTrue(checker.isPalindrome(""));
        assertTrue(checker.isPalindrome("., !"));
    }
}

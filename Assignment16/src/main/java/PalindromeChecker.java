import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PalindromeChecker {
    public boolean isPalindrome(String str) {
        Objects.requireNonNull(str, "str must not be null");

        List<Integer> characters = new ArrayList<>();
        str.codePoints()
                .filter(Character::isLetterOrDigit)
                .map(Character::toLowerCase)
                .forEach(characters::add);

        for (int left = 0, right = characters.size() - 1; left < right; left++, right--) {
            if (!characters.get(left).equals(characters.get(right))) {
                return false;
            }
        }
        return true;
    }
}

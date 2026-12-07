import java.util.ArrayList;
import java.util.List;

public class CollectionOperations {
    public static void main(String[] args) {
        List<Integer> numbers = new ArrayList<>(List.of(10, 5, 8, 20, 15, 3, 12));

        numbers.removeIf(number -> number % 2 == 0);
        System.out.println("Odd numbers: " + numbers);

        numbers.replaceAll(number -> number * 2);
        System.out.println("Doubled odd numbers: " + numbers);

        int[] total = {0};
        numbers.forEach(number -> total[0] += number);
        System.out.println("Sum: " + total[0]);
    }
}

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public class NumberListOperations {
    public static int sumOfDoubledOddNumbers(List<Integer> numbers) {
        Predicate<Integer> isOdd = number -> number % 2 != 0;
        Function<Integer, Integer> doubleNumber = number -> number * 2;

        return numbers.stream()
                .filter(isOdd)
                .map(doubleNumber)
                .mapToInt(Integer::intValue)
                .sum();
    }

    public static void main(String[] args) {
        List<Integer> numbers = List.of(10, 5, 8, 20, 15, 3, 12);

        List<Integer> doubledOddNumbers = numbers.stream()
                .filter(number -> number % 2 != 0)
                .map(number -> number * 2)
                .toList();

        System.out.println("Original numbers: " + numbers);
        System.out.println("Doubled odd numbers: " + doubledOddNumbers);
        System.out.println("Sum: " + sumOfDoubledOddNumbers(numbers));
    }
}

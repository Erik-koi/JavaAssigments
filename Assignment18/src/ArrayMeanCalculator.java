import java.util.Arrays;

public class ArrayMeanCalculator {
    public static double mean(int[] numbers) {
        return Arrays.stream(numbers)
                .average()
                .orElseThrow(() -> new IllegalArgumentException("Array must not be empty"));
    }

    public static void main(String[] args) {
        int[] numbers = {4, 8, 15, 16, 23, 42};
        System.out.println("Mean: " + mean(numbers));
    }
}

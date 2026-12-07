import java.util.ArrayList;
import java.util.List;

public class PersonSortingFiltering {
    public static void main(String[] args) {
        List<Person> people = new ArrayList<>(List.of(
                new Person("Alice", 30, "New York"),
                new Person("Bob", 22, "Chicago"),
                new Person("Charlie", 27, "New York"),
                new Person("Diana", 35, "Boston"),
                new Person("Ethan", 24, "New York")
        ));

        people.sort((first, second) -> Integer.compare(first.getAge(), second.getAge()));
        System.out.println("Sorted by age:");
        people.forEach(System.out::println);

        people.removeIf(person -> !person.getCity().equalsIgnoreCase("New York"));
        System.out.println("\nPeople from New York, sorted by age:");
        people.forEach(System.out::println);
    }
}

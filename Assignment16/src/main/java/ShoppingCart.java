import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ShoppingCart {
    private final List<Item> items = new ArrayList<>();

    public void addItem(String name, double price) {
        items.add(new Item(name, price));
    }

    public void removeItem(String name) {
        for (int index = 0; index < items.size(); index++) {
            if (Objects.equals(items.get(index).name(), name)) {
                items.remove(index);
                return;
            }
        }
    }

    public int getItemCount() {
        return items.size();
    }

    public double calculateTotal() {
        double total = 0.0;
        for (Item item : items) {
            total += item.price();
        }
        return total;
    }

    private record Item(String name, double price) {
    }
}

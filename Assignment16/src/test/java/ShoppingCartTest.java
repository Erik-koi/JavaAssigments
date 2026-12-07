import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShoppingCartTest {
    @Test
    void addsItemsAndCountsThem() {
        ShoppingCart cart = new ShoppingCart();

        cart.addItem("Apple", 1.0);
        cart.addItem("Banana", 0.5);

        assertEquals(2, cart.getItemCount());
    }

    @Test
    void removesOneMatchingItem() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Apple", 1.0);
        cart.addItem("Banana", 0.5);
        cart.addItem("Apple", 1.0);

        cart.removeItem("Apple");

        assertEquals(2, cart.getItemCount());
        assertEquals(1.5, cart.calculateTotal(), 0.01);
    }

    @Test
    void leavesCartUnchangedWhenRemovingMissingItem() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Apple", 1.0);

        cart.removeItem("Banana");

        assertEquals(1, cart.getItemCount());
        assertEquals(1.0, cart.calculateTotal(), 0.01);
    }

    @Test
    void calculatesTotalCost() {
        ShoppingCart cart = new ShoppingCart();
        cart.addItem("Apple", 1.0);
        cart.addItem("Banana", 0.5);
        cart.addItem("Orange", 0.75);

        assertEquals(2.25, cart.calculateTotal(), 0.01);
    }

    @Test
    void startsEmptyWithZeroTotal() {
        ShoppingCart cart = new ShoppingCart();

        assertEquals(0, cart.getItemCount());
        assertEquals(0.0, cart.calculateTotal(), 0.01);
    }
}

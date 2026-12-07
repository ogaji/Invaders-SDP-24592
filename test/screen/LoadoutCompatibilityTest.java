package screen;

import entity.ShipType;
import item.ConsumableType;
import java.lang.reflect.Method;
import java.util.Map;
import org.junit.jupiter.api.Test;
import shop.ShopProducts;
import static org.junit.jupiter.api.Assertions.*;

class LoadoutCompatibilityTest {
    @Test
    void ownedShieldAppearsOnlyForTheHeavyTank() throws Exception {
        Method viewMethod = LoadoutScreen.class.getDeclaredMethod("view");
        viewMethod.setAccessible(true);
        for (ShipType ship : ShipType.values()) {
            LoadoutScreen screen = new LoadoutScreen(448, 520, 60, ShopProducts.availableProducts(),
                    Map.of(ConsumableType.ENERGY_SHIELD.getId(), 1,
                            ConsumableType.HYPERFIRE.getId(), 2), ship);
            LoadoutScreen.View view = (LoadoutScreen.View) viewMethod.invoke(screen);
            assertTrue(view.items().stream().anyMatch(item -> item.type() == ConsumableType.HYPERFIRE));
            assertEquals(ship == ShipType.TANK,
                    view.items().stream().anyMatch(item -> item.type() == ConsumableType.ENERGY_SHIELD));
            assertNull(screen.getSelectedItem());
        }
    }
}

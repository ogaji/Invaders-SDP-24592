package shop;

import currency.PlayerAssets;
import engine.Core;
import entity.Ship;
import entity.ShipType;
import entity.item.ItemEffectContext;
import item.BuffManager;
import item.ConsumableType;
import item.ItemApplier;
import item.ItemSlots;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class EnergyShieldPurchaseTest {
    @TempDir Path temporary;

    @Test
    void purchasedShieldIsSavedAndConsumedOnlyByASuccessfulTankActivation() throws Exception {
        var files = Core.getFileManager();
        var save = new ShopTestFixtures.SaveFile(files, temporary.resolve("assets.properties"));
        PlayerAssets assets = ShopTestFixtures.fundedAssets();
        ShopController shop = ShopTestFixtures.controller(assets, save, ShopProducts.availableProducts());
        String shield = ConsumableType.ENERGY_SHIELD.getId();
        assertEquals(PurchaseResult.SUCCESS, shop.purchase(shield));
        assertEquals(975, save.load().getBalance());
        assertEquals(1, save.load().getItemQuantities().get(shield));

        PlayerAssets reloaded = new PlayerAssets();
        assertTrue(reloaded.restore(save.load()));
        ShopController reopened = ShopTestFixtures.controller(reloaded, save, ShopProducts.availableProducts());
        ItemSlots slots = new ItemSlots(ConsumableType.ENERGY_SHIELD.createItem(),
                () -> reopened.consumeItem(shield));
        for (ShipType type : new ShipType[] {ShipType.STANDARD, ShipType.SPEEDSTER}) {
            Ship ship = new Ship(100, 100, type);
            slots.useSelected(new ItemApplier(new BuffManager(), new ItemEffectContext(ship)));
            assertNotNull(slots.getItem(0));
            assertFalse(ship.isShieldActive());
            assertEquals(1, reopened.snapshot().getItemQuantities().get(shield));
        }
        Ship tank = new Ship(100, 100, ShipType.TANK);
        BuffManager buffs = new BuffManager();
        ItemApplier applier = new ItemApplier(buffs, new ItemEffectContext(tank));
        slots.useSelected(applier);
        assertTrue(tank.isShieldActive());
        assertNull(slots.getItem(0));
        assertFalse(save.load().getItemQuantities().containsKey(shield));
        slots.useSelected(applier);
        assertEquals(975, save.load().getBalance());
        assertFalse(save.load().getItemQuantities().containsKey(shield));
        buffs.resetAllBuffs(new ItemEffectContext(tank));
        assertFalse(tank.isShieldActive());
    }
}

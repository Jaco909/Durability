package durability.scripts;

import necesse.engine.localization.Localization;
import necesse.inventory.Inventory;
import necesse.inventory.InventoryItem;
import necesse.inventory.container.slots.ContainerSlot;
import necesse.inventory.item.armorItem.ArmorItem;
import necesse.inventory.item.toolItem.ToolItem;
import necesse.inventory.item.upgradeUtils.UpgradableItem;

public class RepairableItemContainerSlot extends ContainerSlot {
    public RepairableItemContainerSlot(Inventory inventory, int inventorySlot) {
        super(inventory, inventorySlot);
    }

    public String getItemInvalidError(InventoryItem item) {
        if (item == null) {
            return null;
        } else {
            if (item.getGndData().hasKey("durability")) {
                if (item.getGndData().getInt("durability") < item.getGndData().getInt("durabilityMax")) {
                    return null;
                } else {
                    return Localization.translate("ui", "notbroken");
                }
            } else {
                if (item.item instanceof ToolItem || item.item instanceof ArmorItem) {
                    return Localization.translate("ui", "notbroken");
                } else {
                    return Localization.translate("ui", "notwanted");
                }

            }
        }
    }
}
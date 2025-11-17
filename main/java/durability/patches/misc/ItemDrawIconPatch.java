package durability.patches.misc;

import durability.Durability;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.entity.mobs.PlayerMob;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.Item;
import net.bytebuddy.asm.Advice;

import java.awt.*;

@ModMethodPatch(target = Item.class, name = "drawIcon", arguments = {InventoryItem.class, PlayerMob.class, int.class,int.class,int.class,Color.class})
public class ItemDrawIconPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This Item item, @Advice.Argument(0) InventoryItem inventoryItem, @Advice.Argument(1) PlayerMob player, @Advice.Argument(2) int x, @Advice.Argument(3) int y, @Advice.Argument(4) int size) {
        if (inventoryItem.getGndData().hasKey("durability") && inventoryItem.getGndData().hasKey("durabilityMax")) {
            int durabilityRaw = inventoryItem.getGndData().getInt("durability");
            int durabilityMax = inventoryItem.getGndData().getInt("durabilityMax");

            double durabilityPercent = Math.floor(((float) (durabilityRaw * 100) / durabilityMax));
            if (durabilityPercent <= 0) {
                durabilityPercent = 1;
            }

            //I don't feel like editing the icon
            //That takes more processing power than just drawing a second icon over it
            //This is simple and cheap
            if (durabilityPercent >= 91 && durabilityPercent != 100) {
                Durability.bar_100.initDraw().size(size).draw(x, y);
            } else if (durabilityPercent >= 81 && durabilityPercent <= 90) {
                Durability.bar_90.initDraw().size(size).draw(x, y);
            } else if (durabilityPercent >= 71 && durabilityPercent <= 80) {
                Durability.bar_80.initDraw().size(size).draw(x, y);
            } else if (durabilityPercent >= 61 && durabilityPercent <= 70) {
                Durability.bar_70.initDraw().size(size).draw(x, y);
            } else if (durabilityPercent >= 51 && durabilityPercent <= 60) {
                Durability.bar_60.initDraw().size(size).draw(x, y);
            } else if (durabilityPercent >= 41 && durabilityPercent <= 50) {
                Durability.bar_50.initDraw().size(size).draw(x, y);
            } else if (durabilityPercent >= 31 && durabilityPercent <= 40) {
                Durability.bar_40.initDraw().size(size).draw(x, y);
            } else if (durabilityPercent >= 21 && durabilityPercent <= 30) {
                Durability.bar_30.initDraw().size(size).draw(x, y);
            } else if (durabilityPercent >= 11 && durabilityPercent <= 20) {
                Durability.bar_20.initDraw().size(size).draw(x, y);
            } else if (durabilityPercent >= 1 && durabilityPercent <= 10) {
                Durability.bar_10.initDraw().size(size).draw(x, y);
            }
        }
    }
}

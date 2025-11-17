package durability.patches.objects;

import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModConstructorPatch;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.network.NetworkClient;
import necesse.engine.network.PacketReader;
import necesse.engine.playerStats.stats.IncIntGameStat;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.objectEntity.UpgradeStationObjectEntity;
import necesse.gfx.gameTooltips.ListGameTooltips;
import necesse.inventory.InventoryItem;
import necesse.inventory.InventoryItemsRemoved;
import necesse.inventory.container.customAction.EmptyCustomAction;
import necesse.inventory.container.object.UpgradeStationContainer;
import necesse.inventory.item.Item;
import necesse.inventory.item.toolItem.ToolItem;
import necesse.inventory.item.upgradeUtils.UpgradedItem;
import necesse.inventory.recipe.Ingredient;
import necesse.inventory.recipe.Recipe;
import net.bytebuddy.asm.Advice;

import java.awt.*;
import java.util.ArrayList;

@ModMethodPatch(target = Item.class, name = "drawIcon", arguments = {InventoryItem.class, PlayerMob.class,int.class,int.class,int.class,Color.class})
public class UpgradeContainerPatch {
    @Advice.OnMethodExit
    static void onExit(@Advice.This Item thisItem, @Advice.Argument(0) InventoryItem item) {
        if (item.getGndData().hasKey("upgradeLevel")) {
            if (!item.getGndData().hasKey("durabilityLevel") || item.getGndData().getInt("upgradeLevel") != item.getGndData().getInt("durabilityLevel")) {
                item.setGndData(item.getGndData().setInt("durabilityLevel",item.getGndData().getInt("upgradeLevel")));
                DurabilityCalc.updateRepairItem(item);
                DurabilityCalc.updateMaxDurability(item);
            }
        }


    }
}

package durability.patches.weapons.melee;

import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.network.gameNetworkData.GNDItemMap;
import necesse.entity.mobs.itemAttacker.ItemAttackerMob;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.toolItem.projectileToolItem.throwToolItem.ThrowToolItem;
import necesse.level.maps.Level;
import net.bytebuddy.asm.Advice;

@ModMethodPatch(target = ThrowToolItem.class, name = "showAttack", arguments = {Level.class, int.class, int.class, ItemAttackerMob.class, int.class, InventoryItem.class, int.class, int.class, GNDItemMap.class})
public class ThrownPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This ThrowToolItem tool, @Advice.Argument(0) Level level, @Advice.Argument(3) ItemAttackerMob attackerMob, @Advice.Argument(5) InventoryItem inventoryItem){
        if (attackerMob != null && attackerMob.isPlayer) {
            if (tool.getIsEnchantableError(inventoryItem) != null) {
                if (tool.isEnchantable(inventoryItem) || tool.getIsEnchantableError(inventoryItem).equalsIgnoreCase("Need full stack to enchant")) {
                    DurabilityCalc.runDegradation(inventoryItem, attackerMob);
                }
            }
            if ((tool.isEnchantable(inventoryItem) && tool.getIsEnchantableError(inventoryItem) == null) || inventoryItem.item.getStringID().equalsIgnoreCase("unstablegelveline")) {
                DurabilityCalc.runDegradation(inventoryItem, attackerMob);
            }
        }
    }
}

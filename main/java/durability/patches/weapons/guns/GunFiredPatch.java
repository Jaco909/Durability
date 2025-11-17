package durability.patches.weapons.guns;

import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.network.gameNetworkData.GNDItemMap;
import necesse.entity.mobs.itemAttacker.ItemAttackerMob;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.toolItem.projectileToolItem.gunProjectileToolItem.GunProjectileToolItem;
import necesse.level.maps.Level;
import net.bytebuddy.asm.Advice;

@ModMethodPatch(target = GunProjectileToolItem.class, name = "showAttack", arguments = {Level.class, int.class, int.class, ItemAttackerMob.class, int.class, InventoryItem.class, int.class, int.class, GNDItemMap.class})
public class GunFiredPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This GunProjectileToolItem tool, @Advice.Argument(0) Level level, @Advice.Argument(3) ItemAttackerMob attackerMob, @Advice.Argument(5) InventoryItem inventoryItem){
        if (attackerMob != null && attackerMob.isPlayer) {
            if (!tool.getStringID().equalsIgnoreCase("deathripper") && !tool.getStringID().equalsIgnoreCase("shardcannon") && !tool.getStringID().equalsIgnoreCase("sapphirerevolver")) {
                DurabilityCalc.runDegradation(inventoryItem, attackerMob);
            }
        }
    }
}

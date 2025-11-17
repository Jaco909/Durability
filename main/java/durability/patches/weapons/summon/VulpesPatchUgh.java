package durability.patches.weapons.summon;

import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.network.gameNetworkData.GNDItemMap;
import necesse.entity.mobs.itemAttacker.ItemAttackerMob;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.toolItem.summonToolItem.SummonToolItem;
import necesse.level.maps.Level;
import net.bytebuddy.asm.Advice;

@ModMethodPatch(target = SummonToolItem.class, name = "showAttack", arguments = {Level.class, int.class, int.class, ItemAttackerMob.class, int.class, InventoryItem.class, int.class, int.class, GNDItemMap.class})
public class VulpesPatchUgh {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This SummonToolItem tool, @Advice.Argument(0) Level level, @Advice.Argument(3) ItemAttackerMob attackerMob, @Advice.Argument(5) InventoryItem inventoryItem){
        if (attackerMob != null && attackerMob.isPlayer) {
            if (inventoryItem.item.getStringID().equalsIgnoreCase("arachnoremotevn") || inventoryItem.item.getStringID().equalsIgnoreCase("bigbrainonastickvn") || inventoryItem.item.getStringID().equalsIgnoreCase("cubecallervn") || inventoryItem.item.getStringID().equalsIgnoreCase("necromancersrequiemvn") || inventoryItem.item.getStringID().equalsIgnoreCase("queenspiderstaffvn")) {
                DurabilityCalc.runDegradation(inventoryItem, attackerMob);
            }
        }
    }
}

package durability.patches.weapons.summon;

import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.network.gameNetworkData.GNDItemMap;
import necesse.entity.mobs.itemAttacker.ItemAttackSlot;
import necesse.entity.mobs.itemAttacker.ItemAttackerMob;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.toolItem.summonToolItem.SummonToolItem;
import necesse.level.maps.Level;
import net.bytebuddy.asm.Advice;

@ModMethodPatch(target = SummonToolItem.class, name = "onAttack", arguments = {Level.class, int.class, int.class, ItemAttackerMob.class, int.class, InventoryItem.class, ItemAttackSlot.class, int.class, int.class, GNDItemMap.class})
public class SummonPatch {
    @Advice.OnMethodExit()
    static InventoryItem onExit(@Advice.This SummonToolItem tool, @Advice.Argument(0) Level level, @Advice.Argument(3) ItemAttackerMob attackerMob, @Advice.Argument(5) InventoryItem inventoryItem, @Advice.Argument(6) ItemAttackSlot slot, @Advice.Return(readOnly = false) InventoryItem item){
        if (attackerMob != null && attackerMob.isPlayer) {
            DurabilityCalc.runDegradation(inventoryItem, attackerMob);
        }
        return item;
    }
}

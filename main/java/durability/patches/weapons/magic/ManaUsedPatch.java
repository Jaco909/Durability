package durability.patches.weapons.magic;

import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.mobs.itemAttacker.ItemAttackerMob;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.ItemCategory;
import necesse.inventory.item.toolItem.ToolItem;
import net.bytebuddy.asm.Advice;

import java.util.Iterator;

@ModMethodPatch(target = ToolItem.class, name = "consumeMana", arguments = {float.class, ItemAttackerMob.class})
public class ManaUsedPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This ToolItem item, @Advice.Argument(0) float usedMana, @Advice.Argument(1) ItemAttackerMob attackerMob){
        if (usedMana > 0 && attackerMob.isPlayer) {
            PlayerMob user = null;
            Iterator players = attackerMob.getLevel().entityManager.players.getInRegionByTileRange(attackerMob.getTileX(), attackerMob.getTileY(), 2).iterator();
            while (players.hasNext()) {
                PlayerMob player = (PlayerMob) players.next();

                if (player.getUniqueID() == attackerMob.getUniqueID()) {
                    user = player;
                }
            }
            if (user != null) {
                InventoryItem tool = user.getSelectedItem();
                if (ItemCategory.getItemsCategory(tool.item).stringID.equalsIgnoreCase("magicweapons")) {
                    DurabilityCalc.runDegradation(tool, attackerMob);
                }
            }
        }
    }
}

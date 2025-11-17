package durability.patches.tools;

import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.entity.levelEvent.mobAbilityLevelEvent.ToolItemMobAbilityEvent;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.PlayerMob;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.ItemCategory;
import necesse.inventory.item.toolItem.ToolItem;
import necesse.inventory.item.toolItem.miscToolItem.NetToolItem;
import necesse.level.maps.Level;
import net.bytebuddy.asm.Advice;

import java.util.Iterator;

@ModMethodPatch(target = NetToolItem.class, name = "hitMob", arguments = {InventoryItem.class, ToolItemMobAbilityEvent.class, Level.class, Mob.class, Mob.class})
public class NetPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This NetToolItem tool, @Advice.Argument(0) InventoryItem item, @Advice.Argument(1) ToolItemMobAbilityEvent event, @Advice.Argument(2) Level level, @Advice.Argument(3) Mob target, @Advice.Argument(4) Mob attacker){
        PlayerMob user = null;
        Iterator players = level.entityManager.players.getInRegionByTileRange(attacker.getTileX(), attacker.getTileY(), 2).iterator();
        while (players.hasNext()) {
            PlayerMob player = (PlayerMob) players.next();

            if (player.getUniqueID() == attacker.getAttackOwner().getUniqueID()) {
                user = player;
            }
        }
        if (user != null) {
            DurabilityCalc.runDegradation(user.getSelectedItem(), attacker);
        }
    }
}

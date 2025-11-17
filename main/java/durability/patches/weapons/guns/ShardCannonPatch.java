package durability.patches.weapons.guns;

import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.network.gameNetworkData.GNDItemMap;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.attackHandler.ShardCannonAttackHandler;
import necesse.entity.mobs.itemAttacker.ItemAttackerMob;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.bulletItem.BulletItem;
import necesse.inventory.item.toolItem.projectileToolItem.gunProjectileToolItem.DeathRipperProjectileToolItem;
import necesse.inventory.item.toolItem.projectileToolItem.gunProjectileToolItem.ShardCannonProjectileToolItem;
import necesse.level.maps.Level;
import net.bytebuddy.asm.Advice;

@ModMethodPatch(target = ShardCannonProjectileToolItem.class, name = "fireProjectiles", arguments = {Level.class, int.class, int.class, ItemAttackerMob.class, InventoryItem.class, int.class, BulletItem.class, boolean.class, GNDItemMap.class})
public class ShardCannonPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This ShardCannonProjectileToolItem thiss, @Advice.Argument(0) Level level, @Advice.Argument(1) int x, @Advice.Argument(2) int y, @Advice.Argument(3) ItemAttackerMob attackerMob, @Advice.Argument(4) InventoryItem item, @Advice.Argument(5) int seed, @Advice.Argument(6) BulletItem bullet, @Advice.Argument(7) boolean dropItem, @Advice.Argument(8) GNDItemMap mapContent){
        if (attackerMob.isPlayer) {
            DurabilityCalc.runDegradation(item, attackerMob);
        }
    }
}

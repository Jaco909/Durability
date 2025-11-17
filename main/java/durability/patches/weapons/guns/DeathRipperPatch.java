package durability.patches.weapons.guns;

import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.network.gameNetworkData.GNDItemMap;
import necesse.engine.util.GameMath;
import necesse.engine.util.GameRandom;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.mobs.attackHandler.DeathRipperAttackHandler;
import necesse.entity.mobs.itemAttacker.ItemAttackerMob;
import necesse.entity.projectile.Projectile;
import necesse.entity.projectile.modifiers.ResilienceOnHitProjectileModifier;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.bulletItem.BulletItem;
import necesse.inventory.item.toolItem.projectileToolItem.gunProjectileToolItem.DeathRipperProjectileToolItem;
import necesse.level.maps.Level;
import net.bytebuddy.asm.Advice;

@ModMethodPatch(target = DeathRipperProjectileToolItem.class, name = "fireProjectiles", arguments = {Level.class, int.class, int.class, ItemAttackerMob.class, InventoryItem.class, int.class, BulletItem.class, boolean.class, GNDItemMap.class})
public class DeathRipperPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This DeathRipperProjectileToolItem thiss, @Advice.Argument(0) Level level, @Advice.Argument(1) int x, @Advice.Argument(2) int y, @Advice.Argument(3) ItemAttackerMob attackerMob, @Advice.Argument(4) InventoryItem item, @Advice.Argument(5) int seed, @Advice.Argument(6) BulletItem bullet, @Advice.Argument(7) boolean dropItem, @Advice.Argument(8) GNDItemMap mapContent){
        if (attackerMob.isPlayer) {
            DurabilityCalc.runDegradation(item, attackerMob);
        }
    }
}

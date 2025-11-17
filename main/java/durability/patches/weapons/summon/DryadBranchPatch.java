package durability.patches.weapons.summon;

import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.network.gameNetworkData.GNDItemMap;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.mobs.attackHandler.DryadBranchAttackHandler;
import necesse.entity.mobs.itemAttacker.ItemAttackerMob;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.bulletItem.BulletItem;
import necesse.inventory.item.toolItem.projectileToolItem.gunProjectileToolItem.DeathRipperProjectileToolItem;
import necesse.inventory.item.toolItem.summonToolItem.DryadBranchSummonToolItem;
import necesse.level.maps.Level;
import net.bytebuddy.asm.Advice;

@ModMethodPatch(target = DryadBranchAttackHandler.class, name = "spawnBabyDryad", arguments = {Mob.class})
public class DryadBranchPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This DryadBranchAttackHandler thiss, @Advice.Argument(0) Mob owner){
        if (owner != null && owner.isServer()) {
            if (owner instanceof PlayerMob) {
                PlayerMob player = (PlayerMob) owner;
                DurabilityCalc.runDegradation(player.getSelectedItem(), player);
            }
        }
    }
}

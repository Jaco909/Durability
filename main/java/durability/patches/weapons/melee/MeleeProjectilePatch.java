package durability.patches.weapons.melee;

import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.entity.mobs.Mob;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.ItemCategory;
import necesse.inventory.item.toolItem.projectileToolItem.ProjectileToolItem;
import net.bytebuddy.asm.Advice;

@ModMethodPatch(target = ProjectileToolItem.class, name = "getProjectileVelocity", arguments = {InventoryItem.class, Mob.class})
public class MeleeProjectilePatch {
    @Advice.OnMethodExit()
    static int onExit(@Advice.This ProjectileToolItem tool, @Advice.Argument(0) InventoryItem item, @Advice.Argument(1) Mob mob, @Advice.Return(readOnly = false) int velocity){
        if (mob != null && mob.isPlayer) {
            if (ItemCategory.getItemsCategory(item.item).stringID.equalsIgnoreCase("meleeweapons") || item.item.getStringID().contains("sling")) {
                DurabilityCalc.runDegradation(item, mob);
            }
        }
        return velocity;
    }
}

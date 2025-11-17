package durability.patches.armor;

import durability.Durability;
import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.sound.SoundEffect;
import necesse.engine.sound.SoundManager;
import necesse.engine.util.GameRandom;
import necesse.entity.mobs.Attacker;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.MobWasHitEvent;
import necesse.entity.mobs.PlayerMob;
import necesse.gfx.GameResources;
import necesse.inventory.InventoryItem;
import net.bytebuddy.asm.Advice;

import java.util.Iterator;

@ModMethodPatch(target = Mob.class, name = "isHit", arguments = {MobWasHitEvent.class, Attacker.class})
public class ArmorHitPatch {
    @Advice.OnMethodExit()
    static MobWasHitEvent onExit(@Advice.This Mob mob, @Advice.Argument(0) MobWasHitEvent eventz, @Advice.Argument(1) Attacker attacker, @Advice.Return(readOnly = false) MobWasHitEvent event){
        if (mob != null && mob.isPlayer && mob.canTakeDamage() && !eventz.wasPrevented) {
            PlayerMob user = null;
            Iterator players = mob.getLevel().entityManager.players.getInRegionByTileRange(mob.getTileX(), mob.getTileY(), 2).iterator();
            while (players.hasNext()) {
                PlayerMob player = (PlayerMob) players.next();

                if (player.getUniqueID() == mob.getUniqueID()) {
                    user = player;
                }
            }
            if (user != null && !user.getInv().equipment.armor.isEmpty()) {
                for (int i = 0; i <= 2; i++) {
                    if (!user.getInv().equipment.getSelectedArmorSlot(i).isSlotClear()) {
                        InventoryItem item = user.getInv().equipment.getSelectedArmorSlot(i).getItem();
                        DurabilityCalc.runDegradation(item, mob);
                    }
                }

            }
        }
        return event;
    }
}

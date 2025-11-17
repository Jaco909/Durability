package durability.patches.weapons.magic;

import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.network.Packet;
import necesse.entity.levelEvent.mobAbilityLevelEvent.MouseBeamLevelEvent;
import necesse.entity.levelEvent.mobAbilityLevelEvent.ReturnLifeOnHitLevelEvent;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.PlayerMob;
import necesse.inventory.item.ItemCategory;
import net.bytebuddy.asm.Advice;

@ModMethodPatch(target = MouseBeamLevelEvent.class, name = "serverHit", arguments = {Mob.class, Packet.class, boolean.class})
public class BeamHitPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This MouseBeamLevelEvent event, @Advice.Argument(0) Mob target, @Advice.Argument(1) Packet content, @Advice.Argument(2) boolean clientSubmitted){
        if (event.owner instanceof PlayerMob) {
            PlayerMob user = (PlayerMob) event.owner;
            if (ItemCategory.getItemsCategory(user.getSelectedItem().item).stringID.equalsIgnoreCase("magicweapons")) {
                DurabilityCalc.runDegradation(user.getSelectedItem(), event.owner);
            }
        }
    }
}

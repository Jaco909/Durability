package durability.patches.weapons.magic;

import durability.scripts.DurabilityCalc;
import necesse.engine.localization.message.GameMessage;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.network.Packet;
import necesse.entity.levelEvent.mobAbilityLevelEvent.ReturnLifeOnHitLevelEvent;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.mobs.itemAttacker.ItemAttackerMob;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.ItemCategory;
import necesse.inventory.item.toolItem.ToolItem;
import net.bytebuddy.asm.Advice;

import java.util.Iterator;

@ModMethodPatch(target = ReturnLifeOnHitLevelEvent.class, name = "serverHit", arguments = {Mob.class, Packet.class, boolean.class})
public class LifeUsedPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This ReturnLifeOnHitLevelEvent event, @Advice.Argument(0) Mob target, @Advice.Argument(1) Packet content, @Advice.Argument(2) boolean clientSubmitted){
        if (event.owner instanceof PlayerMob) {
            PlayerMob user = (PlayerMob) event.owner;
            if (ItemCategory.getItemsCategory(user.getSelectedItem().item).stringID.equalsIgnoreCase("magicweapons")) {
                DurabilityCalc.runDegradation(user.getSelectedItem(), event.owner);
            }
        }
    }
}

package durability.patches.tools;

import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.entity.levelEvent.fishingEvent.FishingEvent;
import necesse.entity.levelEvent.mobAbilityLevelEvent.ToolItemMobAbilityEvent;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.PlayerMob;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.toolItem.miscToolItem.NetToolItem;
import necesse.level.maps.Level;
import net.bytebuddy.asm.Advice;

import java.util.Iterator;

@ModMethodPatch(target = FishingEvent.class, name = "reel", arguments = {})
public class FishingRodPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This FishingEvent event){
        if (event.getMob() instanceof PlayerMob) {
            PlayerMob user = (PlayerMob) event.getMob();
            DurabilityCalc.runDegradation(user.getSelectedItem(), event.getMob());
        }
    }
}

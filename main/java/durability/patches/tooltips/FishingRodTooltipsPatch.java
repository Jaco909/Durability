package durability.patches.tooltips;

import durability.scripts.DurabilityCalc;
import necesse.engine.GlobalData;
import necesse.engine.localization.Localization;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.util.GameBlackboard;
import necesse.entity.mobs.PlayerMob;
import necesse.gfx.gameTooltips.ListGameTooltips;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.placeableItem.fishingRodItem.FishingRodItem;
import necesse.inventory.item.toolItem.ToolItem;
import net.bytebuddy.asm.Advice;

@ModMethodPatch(target = FishingRodItem.class, name = "getTooltips", arguments = {InventoryItem.class,PlayerMob.class,GameBlackboard.class})
public class FishingRodTooltipsPatch {
    @Advice.OnMethodExit()
    static ListGameTooltips onExit(@Advice.This FishingRodItem rod, @Advice.Argument(0) InventoryItem item, @Advice.Argument(1) PlayerMob perspective, @Advice.Argument(2) GameBlackboard blackboard, @Advice.Return(readOnly = false) ListGameTooltips tooltips){
        if (item.getGndData().hasKey("durability")) {
            double durabilityPercent = DurabilityCalc.tooltipDisplay(item);
            tooltips.add(Localization.translate("itemtooltip", "durability", "current", durabilityPercent));
            if (GlobalData.isDevMode()) {
                tooltips.add(Localization.translate("itemtooltip", "durability", "current", item.getGndData().getInt("durability") + " | " + item.getGndData().getInt("durabilityMax")));
            }
        }
        return tooltips;
    }
}

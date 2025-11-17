package durability.patches.misc;

import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.toolItem.ToolItem;
import necesse.level.maps.Level;
import net.bytebuddy.asm.Advice;

@ModMethodPatch(target = ToolItem.class, name = "isSameGNDData", arguments = {Level.class, InventoryItem.class, InventoryItem.class, String.class})
public class StackablePatch {
    @Advice.OnMethodExit()
    static boolean onExit(@Advice.This ToolItem tool, @Advice.Argument(0) Level level, @Advice.Argument(1) InventoryItem me, @Advice.Argument(2) InventoryItem them, @Advice.Argument(3) String purpose, @Advice.Return(readOnly = false) boolean canStack){
        canStack = false;
        if (me.getGndData().hasKey("durability") || them.getGndData().hasKey("durability")) {
            if (me.getGndData().getInt("durability") == them.getGndData().getInt("durability")) {
                if (me.getGndData().sameKeys(them.getGndData(), new String[]{"enchantment", "upgradeLevel"})) {
                    canStack = true;
                }
            }
        } else {
            canStack = me.getGndData().sameKeys(them.getGndData(), new String[]{"enchantment", "upgradeLevel"});
        }
        return canStack;
    }
}

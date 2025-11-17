package durability.patches.weapons.guns;

import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.entity.mobs.attackHandler.SapphireRevolverAttackHandler;
import net.bytebuddy.asm.Advice;

@ModMethodPatch(target = SapphireRevolverAttackHandler.class, name = "onEndAttack", arguments = {boolean.class})
public class SapphireRevolverPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This SapphireRevolverAttackHandler handler) {
        if (handler.getChargePercent() >= 1.0F) {
            DurabilityCalc.runDegradation(handler.slot.getItem(), handler.attackerMob);
        }
    }
}

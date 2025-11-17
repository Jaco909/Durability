package durability.patches.weapons.bows;

import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.entity.mobs.attackHandler.GreatbowAttackHandler;

import net.bytebuddy.asm.Advice;

@ModMethodPatch(target = GreatbowAttackHandler.class, name = "onEndAttack", arguments = {boolean.class})
public class GreatbowFiredPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This GreatbowAttackHandler bow, @Advice.Argument(0) boolean bySelf){
        float chargePercent = bow.getChargePercent();
        if (!bow.endedByInteract && (bow.getTimeSinceStart() >= 200L || chargePercent >= 0.5F)) {
            if (bow.attackerMob.isPlayer) {
                DurabilityCalc.runDegradation(bow.item, bow.attackerMob);
            }
        }
    }
}

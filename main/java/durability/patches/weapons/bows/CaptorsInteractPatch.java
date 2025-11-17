package durability.patches.weapons.bows;

import durability.Durability;
import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.network.gameNetworkData.GNDItemMap;
import necesse.engine.sound.SoundEffect;
import necesse.engine.sound.SoundManager;
import necesse.engine.util.GameRandom;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.mobs.itemAttacker.ItemAttackSlot;
import necesse.entity.mobs.itemAttacker.ItemAttackerMob;
import necesse.gfx.GameResources;
import necesse.inventory.InventoryItem;
import necesse.inventory.PlayerInventorySlot;
import necesse.inventory.item.toolItem.projectileToolItem.bowProjectileToolItem.CaptorsShortbowProjectileToolItem;
import necesse.level.maps.Level;
import net.bytebuddy.asm.Advice;

import java.util.Iterator;

@ModMethodPatch(target = CaptorsShortbowProjectileToolItem.class, name = "onLevelInteract", arguments = {Level.class, int.class, int.class, ItemAttackerMob.class, int.class, InventoryItem.class, ItemAttackSlot.class, int.class, GNDItemMap.class})
public class CaptorsInteractPatch {
    @Advice.OnMethodExit()
    static InventoryItem onExit(@Advice.This CaptorsShortbowProjectileToolItem tool, @Advice.Argument(0) Level level, @Advice.Argument(3) ItemAttackerMob attackerMob, @Advice.Argument(5) InventoryItem inventoryItem, @Advice.Argument(6) ItemAttackSlot slot, @Advice.Return(readOnly = false) InventoryItem item){
        if (attackerMob != null && attackerMob.isPlayer) {
            if (!item.getGndData().hasKey("durability") || !item.getGndData().hasKey("durabilityMax") || !item.getGndData().hasKey("durabilityRepair")) {
                DurabilityCalc.calcDurability(item,level);
            }
            item.setGndData(item.getGndData().setInt("durability", item.getGndData().getInt("durability") - 6));
            if (item.getGndData().getInt("durability") <= 0) {
                PlayerMob player = (PlayerMob) attackerMob;
                //if (!player.isServer()) {
                    SoundManager.playSound(Durability.breakSound, SoundEffect.effect(attackerMob).volume(1.5f));
                    SoundManager.playSound(GameResources.crack, SoundEffect.effect(attackerMob).volume(2f).pitch(GameRandom.globalRandom.getFloatBetween(0.5f, 0.78f)));
                //}
                Iterator slots = player.getInv().streamPlayerSlots(false, false, false, true).iterator();
                while (slots.hasNext()) {
                    PlayerInventorySlot slot2 = (PlayerInventorySlot) slots.next();
                    if (slot2.getItem(player.getInv()) == inventoryItem) {
                        inventoryItem.setAmount(0);
                        slot2.setItem(player.getInv(), (InventoryItem) null);
                    }
                }
            }
        }
        return item;
    }
}

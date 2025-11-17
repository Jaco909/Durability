package durability.patches.weapons.melee;

import durability.Durability;
import durability.scripts.DurabilityCalc;
import durability.scripts.DurabilityListGenerator;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.sound.SoundEffect;
import necesse.engine.sound.SoundManager;
import necesse.engine.util.GameRandom;
import necesse.entity.levelEvent.mobAbilityLevelEvent.ToolItemMobAbilityEvent;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.PlayerMob;
import necesse.gfx.GameResources;
import necesse.inventory.InventoryItem;
import necesse.inventory.PlayerInventorySlot;
import necesse.inventory.item.ItemCategory;
import necesse.inventory.item.toolItem.ToolItem;
import necesse.level.maps.Level;
import net.bytebuddy.asm.Advice;

import java.util.Iterator;

@ModMethodPatch(target = ToolItem.class, name = "hitMob", arguments = {InventoryItem.class, ToolItemMobAbilityEvent.class, Level.class, Mob.class, Mob.class})
public class HitMobPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This ToolItem tool, @Advice.Argument(0) InventoryItem item, @Advice.Argument(1) ToolItemMobAbilityEvent event, @Advice.Argument(2) Level level, @Advice.Argument(3) Mob target, @Advice.Argument(4) Mob attacker){
        if (attacker != null && attacker.isPlayer) {
            if (ItemCategory.getItemsCategory(item.item).stringID.equalsIgnoreCase("meleeweapons") || ItemCategory.getItemsCategory(item.item).stringID.equalsIgnoreCase("pickaxes") || ItemCategory.getItemsCategory(item.item).stringID.equalsIgnoreCase("axes") || ItemCategory.getItemsCategory(item.item).stringID.equalsIgnoreCase("shovels")) {
                PlayerMob user = null;
                Iterator players = level.entityManager.players.getInRegionByTileRange(attacker.getTileX(), attacker.getTileY(), 2).iterator();
                while (players.hasNext()) {
                    PlayerMob player = (PlayerMob) players.next();

                    if (player.getUniqueID() == attacker.getAttackOwner().getUniqueID()) {
                        user = player;
                    }
                }
                if (user != null) {
                    if (user.getSelectedItem().item.getStringID().equalsIgnoreCase("reinforcedkatana")) {
                        //The reinforced katana breaks if it runs runDegradation
                        //I do not know why for the life of me
                        //It gets its own manual assignment to make it happy
                        //Also it somehow sets its repair material w/o me setting it manually (ok not anymore because I also broke that)
                        //I hate it
                        if (!user.getSelectedItem().getGndData().hasKey("durability") || !user.getSelectedItem().getGndData().hasKey("durabilityMax") || !user.getSelectedItem().getGndData().hasKey("durabilityRepair")) {
                            user.getSelectedItem().setGndData(user.getSelectedItem().getGndData().setString("durabilityRepair", "tungstenbar"));
                            user.getSelectedItem().setGndData(user.getSelectedItem().getGndData().setInt("durabilityMax", 300));
                            user.getSelectedItem().setGndData(user.getSelectedItem().getGndData().setInt("durability",300));
                        }
                        if (user.getSelectedItem().getGndData().hasKey("chance")) {
                            boolean breakDur = user.getSelectedItem().getGndData().getFloat("chance", 0.5F) >= new GameRandom().getFloatBetween(0F, 1F);
                            if (breakDur) {
                                //if (!user.isServer()) {
                                    SoundManager.playSound(Durability.breakSound, SoundEffect.effect(user).volume(1.5f));
                                    SoundManager.playSound(GameResources.crack, SoundEffect.effect(user).volume(2f).pitch(GameRandom.globalRandom.getFloatBetween(0.5f, 0.78f)));
                                //}
                                Iterator slots = user.getInv().streamPlayerSlots(false, false, false, true).iterator();
                                while (slots.hasNext()) {
                                    PlayerInventorySlot slot = (PlayerInventorySlot) slots.next();
                                    if (slot.getItem(user.getInv()) == user.getSelectedItem()) {
                                        user.getSelectedItem().setAmount(0);
                                        slot.setItem(user.getInv(), (InventoryItem) null);
                                    }
                                }
                            }
                        } else {
                            user.getSelectedItem().setGndData(user.getSelectedItem().getGndData().setInt("durability", user.getSelectedItem().getGndData().getInt("durability") - 1));
                            //if (!user.isServer()) {
                                SoundManager.playSound(Durability.breakSound, SoundEffect.effect(user).volume(1.5f));
                                SoundManager.playSound(GameResources.crack, SoundEffect.effect(user).volume(2f).pitch(GameRandom.globalRandom.getFloatBetween(0.5f, 0.78f)));
                            //}
                            Iterator slots = user.getInv().streamPlayerSlots(false, false, false, true).iterator();
                            while (slots.hasNext()) {
                                PlayerInventorySlot slot = (PlayerInventorySlot) slots.next();
                                if (slot.getItem(user.getInv()) == user.getSelectedItem()) {
                                    user.getSelectedItem().setAmount(0);
                                    slot.setItem(user.getInv(), (InventoryItem) null);
                                }
                            }
                        }
                    } else {
                        DurabilityCalc.runDegradation(user.getSelectedItem(), attacker);
                    }
                }
            } else {
                System.out.println("hit failed");
            }
        }
    }
}

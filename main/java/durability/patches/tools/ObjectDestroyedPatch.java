package durability.patches.tools;

import durability.Durability;
import durability.scripts.DurabilityCalc;
import necesse.engine.modLoader.annotations.ModMethodPatch;
import necesse.engine.network.server.ServerClient;
import necesse.engine.sound.SoundEffect;
import necesse.engine.sound.SoundManager;
import necesse.engine.util.GameRandom;
import necesse.entity.mobs.Attacker;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.pickup.ItemPickupEntity;
import necesse.gfx.GameResources;
import necesse.inventory.InventoryItem;
import necesse.inventory.PlayerInventorySlot;
import necesse.inventory.item.ItemCategory;
import necesse.level.gameObject.GameObject;
import necesse.level.maps.Level;
import net.bytebuddy.asm.Advice;

import java.util.ArrayList;
import java.util.Iterator;

@ModMethodPatch(target = GameObject.class, name = "onDestroyed", arguments = {Level.class, int.class, int.class,int.class, Attacker.class, ServerClient.class, ArrayList.class})
public class ObjectDestroyedPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This GameObject object, @Advice.Argument(0) Level level, @Advice.Argument(1) int layerID, @Advice.Argument(2) int x, @Advice.Argument(3) int y, @Advice.Argument(4) Attacker attacker, @Advice.Argument(5) ServerClient client, @Advice.Argument(6) ArrayList<ItemPickupEntity> itemsDropped){
        if (client != null && object.isSolid) {
            //if (object.toolType.name().equalsIgnoreCase("AXE") || object.toolType.name().equalsIgnoreCase("SHOVEL") || object.toolType.name().equalsIgnoreCase("PICKAXE") || object.toolType.name().equalsIgnoreCase("NONE")) {
                PlayerMob user = null;
                Iterator players = level.entityManager.players.getInRegionByTileRange(x, y, 10).iterator();
                while (players.hasNext()) {
                    PlayerMob player = (PlayerMob) players.next();

                    if (player.getUniqueID() == attacker.getAttackOwner().getUniqueID()) {
                        user = player;
                    }
                }
                if (user != null) {
                    InventoryItem tool = user.getSelectedItem();
                    if (!tool.getGndData().hasKey("durability") || !tool.getGndData().hasKey("durabilityMax") || !tool.getGndData().hasKey("durabilityRepair")) {
                        DurabilityCalc.calcDurability(tool,level);
                    }
                    if (ItemCategory.getItemsCategory(tool.item) != null && ItemCategory.getItemsCategory(tool.item).stringID.equalsIgnoreCase("pickaxes")) {
                        if (tool.getGndData().hasKey("chance")) {
                            boolean breakDur = tool.getGndData().getFloat("chance",0.5F) >= new GameRandom().getFloatBetween(0F,1F);
                            if (breakDur) {
                                tool.setGndData(tool.getGndData().setInt("durability", tool.getGndData().getInt("durability") - 1));
                                if (tool.getGndData().getInt("durability") <= 0) {
                                    PlayerMob player = user;
                                    //if (!player.isServer()) {
                                        SoundManager.playSound(Durability.breakSound, SoundEffect.effect(player).volume(1.5f));
                                        SoundManager.playSound(GameResources.crack, SoundEffect.effect(player).volume(2f).pitch(GameRandom.globalRandom.getFloatBetween(0.5f, 0.78f)));
                                    //}
                                    Iterator slots = player.getInv().streamPlayerSlots(false, false, false, true).iterator();
                                    while (slots.hasNext()) {
                                        PlayerInventorySlot slot = (PlayerInventorySlot) slots.next();
                                        if (slot.getItem(player.getInv()) == tool) {
                                            tool.setAmount(0);
                                            slot.setItem(player.getInv(), (InventoryItem) null);
                                        }
                                    }
                                }
                            }
                        } else {
                            tool.setGndData(tool.getGndData().setInt("durability", tool.getGndData().getInt("durability") - 1));
                            if (tool.getGndData().getInt("durability") <= 0) {
                                PlayerMob player = user;
                                //if (!player.isServer()) {
                                    SoundManager.playSound(Durability.breakSound, SoundEffect.effect(player).volume(1.5f));
                                    SoundManager.playSound(GameResources.crack, SoundEffect.effect(player).volume(2f).pitch(GameRandom.globalRandom.getFloatBetween(0.5f, 0.78f)));
                                //}
                                Iterator slots = player.getInv().streamPlayerSlots(false, false, false, true).iterator();
                                while (slots.hasNext()) {
                                    PlayerInventorySlot slot = (PlayerInventorySlot) slots.next();
                                    if (slot.getItem(player.getInv()) == tool) {
                                        tool.setAmount(0);
                                        slot.setItem(player.getInv(), (InventoryItem) null);
                                        //player.getLevel().entityManager.pickups.add(new ItemPickupEntity(player.getLevel(), new InventoryItem("brokenirontool"), player.x-4, player.y-2, 0, 0));
                                    }
                                }
                            }
                        }
                    } else {
                        int breaking = 1;
                        if (object.isTree) {
                            breaking = 3;
                        }
                        if (tool.getGndData().hasKey("chance")) {
                            boolean breakDur = tool.getGndData().getFloat("chance",0.5F) >= new GameRandom().getFloatBetween(0F,1F);
                            if (breakDur) {
                                tool.setGndData(tool.getGndData().setInt("durability", tool.getGndData().getInt("durability") - breaking));
                                if (tool.getGndData().getInt("durability") <= 0) {
                                    PlayerMob player = user;
                                    if (!player.isServer()) {
                                        SoundManager.playSound(Durability.breakSound, SoundEffect.effect(player).volume(1.5f));
                                        SoundManager.playSound(GameResources.crack, SoundEffect.effect(player).volume(2f).pitch(GameRandom.globalRandom.getFloatBetween(0.5f, 0.78f)));
                                    }
                                    Iterator slots = player.getInv().streamPlayerSlots(false, false, false, true).iterator();
                                    while (slots.hasNext()) {
                                        PlayerInventorySlot slot = (PlayerInventorySlot) slots.next();
                                        if (slot.getItem(player.getInv()) == tool) {
                                            tool.setAmount(0);
                                            slot.setItem(player.getInv(), (InventoryItem) null);
                                        }
                                    }
                                }
                            }
                        } else {
                            tool.setGndData(tool.getGndData().setInt("durability", tool.getGndData().getInt("durability") - breaking));
                            if (tool.getGndData().getInt("durability") <= 0) {
                                PlayerMob player = user;
                                if (!player.isServer()) {
                                    SoundManager.playSound(Durability.breakSound, SoundEffect.effect(player).volume(1.5f));
                                    SoundManager.playSound(GameResources.crack, SoundEffect.effect(player).volume(2f).pitch(GameRandom.globalRandom.getFloatBetween(0.5f, 0.78f)));
                                }
                                Iterator slots = player.getInv().streamPlayerSlots(false, false, false, true).iterator();
                                while (slots.hasNext()) {
                                    PlayerInventorySlot slot = (PlayerInventorySlot) slots.next();
                                    if (slot.getItem(player.getInv()) == tool) {
                                        tool.setAmount(0);
                                        slot.setItem(player.getInv(), (InventoryItem) null);
                                    }
                                }
                            }
                        }
                    }
                }
            //}
        } else if (client != null && object.isSeed) {
            PlayerMob user = null;
            Iterator players = level.entityManager.players.getInRegionByTileRange(x, y, 10).iterator();
            while (players.hasNext()) {
                PlayerMob player = (PlayerMob) players.next();

                if (player.getUniqueID() == attacker.getAttackOwner().getUniqueID()) {
                    user = player;
                }
            }
            if (user != null) {
                InventoryItem tool = user.getSelectedItem();
                if (!tool.getGndData().hasKey("durability") || !tool.getGndData().hasKey("durabilityMax") || !tool.getGndData().hasKey("durabilityRepair")) {
                    DurabilityCalc.calcDurability(tool,level);
                }
                tool.setGndData(tool.getGndData().setInt("durability", tool.getGndData().getInt("durability") - 2));
                if (tool.getGndData().getInt("durability") <= 0) {
                    PlayerMob player = user;
                    //if (!player.isServer()) {
                        SoundManager.playSound(Durability.breakSound, SoundEffect.effect(player).volume(1.5f));
                        SoundManager.playSound(GameResources.crack, SoundEffect.effect(player).volume(2f).pitch(GameRandom.globalRandom.getFloatBetween(0.5f, 0.78f)));
                    //}
                    Iterator slots = player.getInv().streamPlayerSlots(false, false, false, true).iterator();
                    while (slots.hasNext()) {
                        PlayerInventorySlot slot = (PlayerInventorySlot) slots.next();
                        if (slot.getItem(player.getInv()) == tool) {
                            tool.setAmount(0);
                            slot.setItem(player.getInv(), (InventoryItem) null);
                            //player.getLevel().entityManager.pickups.add(new ItemPickupEntity(player.getLevel(), new InventoryItem("brokenirontool"), player.x-1, player.y-1, 0, 0));
                        }
                    }
                }
            }
        }
    }
}

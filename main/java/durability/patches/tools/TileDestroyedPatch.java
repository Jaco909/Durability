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
import necesse.level.gameTile.GameTile;
import necesse.level.maps.Level;
import net.bytebuddy.asm.Advice;

import java.util.ArrayList;
import java.util.Iterator;

@ModMethodPatch(target = GameTile.class, name = "onDestroyed", arguments = {Level.class, int.class, int.class, Attacker.class, ServerClient.class, ArrayList.class})

public class TileDestroyedPatch {
    @Advice.OnMethodExit()
    static void onExit(@Advice.This GameTile tile, @Advice.Argument(0) Level level, @Advice.Argument(1) int x, @Advice.Argument(2) int y, @Advice.Argument(3) Attacker attacker, @Advice.Argument(4) ServerClient client, @Advice.Argument(5) ArrayList<ItemPickupEntity> itemsDropped){
        if (client != null) {
            PlayerMob user = null;
            Iterator players = level.entityManager.players.getInRegionByTileRange(x, y, 100).iterator();
            while (players.hasNext()) {
                PlayerMob player = (PlayerMob) players.next();

                if (player.getUniqueID() == attacker.getAttackOwner().getUniqueID()) {
                    user = player;
                }
            }
            if (user != null) {
                InventoryItem tool = user.getSelectedItem();
                if ((ItemCategory.getItemsCategory(tool.item) != null && ItemCategory.getItemsCategory(tool.item).stringID.equalsIgnoreCase("shovels")) || tool.item.getStringID().equalsIgnoreCase("multitool") ) {
                    if (!tool.getGndData().hasKey("durability") || !tool.getGndData().hasKey("durabilityMax") || !tool.getGndData().hasKey("durabilityRepair")) {
                        DurabilityCalc.calcDurability(tool,level);
                    }
                    if (tool.getGndData().hasKey("chance")) {
                        boolean breakDur = tool.getGndData().getFloat("chance",0.5F) >= new GameRandom().getFloatBetween(0F,1F);
                        if (breakDur) {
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
                                    }
                                }
                            }
                        }
                    } else {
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
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

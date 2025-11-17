package durability.scripts;

import durability.Durability;
import necesse.engine.GameDifficulty;
import necesse.engine.network.Packet;
import necesse.engine.network.packet.PacketPlayerInventorySlot;
import necesse.engine.registries.ItemRegistry;
import necesse.engine.registries.MobRegistry;
import necesse.engine.sound.SoundEffect;
import necesse.engine.sound.SoundManager;
import necesse.engine.util.GameRandom;
import necesse.engine.world.World;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.mobs.itemAttacker.ItemAttackerMob;
import necesse.entity.particle.FleshParticle;
import necesse.entity.particle.Particle;
import necesse.entity.particle.ParticleOption;
import necesse.gfx.GameResources;
import necesse.inventory.*;
import necesse.inventory.recipe.Recipes;
import necesse.level.maps.Level;

import java.awt.*;
import java.awt.geom.Point2D;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicReference;

public class DurabilityCalc {
    public static void calcDurability(InventoryItem inventoryItem, Level level) {
        calcRepairItem(inventoryItem);
        calcMaxDurability(inventoryItem,level);
        calcChance(inventoryItem);
    }

    public static void calcRepairItem(InventoryItem inventoryItem){
        if (Recipes.getRecipesFromResult(inventoryItem.item.getID()).isEmpty()) {
            if (DurabilityListGenerator.checkRecipeStringFile(inventoryItem.item).length() > 1) {
                inventoryItem.setGndData(inventoryItem.getGndData().setString("durabilityRepair", DurabilityListGenerator.checkRecipeStringFile(inventoryItem.item)));
            } else {
                inventoryItem.setGndData(inventoryItem.getGndData().setString("durabilityRepair", "repairKit"));
            }
        } else {
            if (DurabilityListGenerator.checkRecipeStringFile(inventoryItem.item).length() > 1) {
                inventoryItem.setGndData(inventoryItem.getGndData().setString("durabilityRepair", DurabilityListGenerator.checkRecipeStringFile(inventoryItem.item)));
            } else {
                if (Recipes.getRecipesFromResult(inventoryItem.item.getID()).get(0).ingredients.length < 1) {
                    inventoryItem.setGndData(inventoryItem.getGndData().setString("durabilityRepair", "repairKit"));
                } else {
                    String ingredientStringID = Recipes.getRecipesFromResult(inventoryItem.item.getID()).get(0).ingredients[DurabilityListGenerator.checkRecipeFile(inventoryItem.item)].ingredientStringID;
                    inventoryItem.setGndData(inventoryItem.getGndData().setString("durabilityRepair", ingredientStringID));
                }
            }
        }
    }

    public static void updateRepairItem(InventoryItem inventoryItem){
        inventoryItem.setGndData(inventoryItem.getGndData().clearItem("durabilityRepair"));
        if (Recipes.getRecipesFromResult(inventoryItem.item.getID()).isEmpty()) {
            if (DurabilityListGenerator.checkRecipeStringFile(inventoryItem.item).length() > 1) {
                inventoryItem.setGndData(inventoryItem.getGndData().setString("durabilityRepair", DurabilityListGenerator.checkRecipeStringFile(inventoryItem.item)));
            } else {
                inventoryItem.setGndData(inventoryItem.getGndData().setString("durabilityRepair", "repairKit"));
            }
        } else {
            if (DurabilityListGenerator.checkRecipeStringFile(inventoryItem.item).length() > 1) {
                inventoryItem.setGndData(inventoryItem.getGndData().setString("durabilityRepair", DurabilityListGenerator.checkRecipeStringFile(inventoryItem.item)));
            } else {
                if (Recipes.getRecipesFromResult(inventoryItem.item.getID()).get(0).ingredients.length < 1) {
                    inventoryItem.setGndData(inventoryItem.getGndData().setString("durabilityRepair", "repairKit"));
                } else {
                    String ingredientStringID = Recipes.getRecipesFromResult(inventoryItem.item.getID()).get(0).ingredients[DurabilityListGenerator.checkRecipeFile(inventoryItem.item)].ingredientStringID;
                    inventoryItem.setGndData(inventoryItem.getGndData().setString("durabilityRepair", ingredientStringID));
                }
            }
        }
    }

    public static void calcMaxDurability(InventoryItem inventoryItem, Level level){
        int override = DurabilityListGenerator.checkItemFile(inventoryItem.item);
        int max = DurabilityListGenerator.checkMatFile(inventoryItem.item, inventoryItem);
        int upgLevel = inventoryItem.item.getUpgradeLevel(inventoryItem)/100;
        if (override > 0) {
            if (upgLevel < 1) {
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", override));
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", override));
            } else if (upgLevel == 1) {
                if (override > 500) {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", override));
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", override));
                } else {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 500));
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", 500));
                }
            } else {
                if (override > (500 + upgLevel * 50)) {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", override));
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", override));
                } else {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 500 + (upgLevel-1) * 50));
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", 500 + (upgLevel-1) * 50));
                }
            }
        } else if (max > 0) {
            if (upgLevel < 1) {
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", max));
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", max));
            } else if (upgLevel == 1) {
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 500));
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", 500));
            } else {
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 500 + (upgLevel-1) * 50));
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", 500 + (upgLevel-1) * 50));
            }
        } else if (override < 0 && max < 0) {
            if (upgLevel < 1) {
                if (!DurabilityListGenerator.checkRecipeStringFile(inventoryItem.item).isEmpty()) {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax",DurabilityListGenerator.checkMatFile(ItemRegistry.getItem(DurabilityListGenerator.checkRecipeStringFile(inventoryItem.item)),inventoryItem)));
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability",DurabilityListGenerator.checkMatFile(ItemRegistry.getItem(DurabilityListGenerator.checkRecipeStringFile(inventoryItem.item)),inventoryItem)));
                } else {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 150));
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", 150));
                }
            } else if (upgLevel == 1) {
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 500));
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", 500));
            } else {
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 500 + (upgLevel-1) * 50));
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", 500 + (upgLevel-1) * 50));
            }
        } else {
            inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 150));
            inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", 150));
        }
        inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityLevel",inventoryItem.getGndData().getInt("upgradeLevel",0)));
    }

    public static void updateMaxDurability(InventoryItem inventoryItem){
        int override = DurabilityListGenerator.checkItemFile(inventoryItem.item);
        int max = DurabilityListGenerator.checkMatFile(inventoryItem.item, inventoryItem);
        int upgLevel = inventoryItem.item.getUpgradeLevel(inventoryItem)/100;
        inventoryItem.setGndData(inventoryItem.getGndData().clearItem("durabilityMax"));
        if (override > 0) {
            if (upgLevel < 1) {
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", override));
            } else if (upgLevel == 1) {
                if (override > 500) {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", override));
                } else {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 500));
                    /*if (inventoryItem.getGndData().hasKey("durability")) {
                        inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", inventoryItem.getGndData().getInt("durability") + (500 - override)));
                    }*/
                }
            } else {
                if (override > (500 + upgLevel * 50)) {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", override));
                } else {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 500 + (upgLevel-1) * 50));
                }
            }
        } else if (max > 0) {
            if (upgLevel < 1) {
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", max));
            } else if (upgLevel == 1) {
                if (max > 500) {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", max));
                } else {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 500));
                    /*if (inventoryItem.getGndData().hasKey("durability")) {
                        inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", inventoryItem.getGndData().getInt("durability") + (500 - max)));
                    }*/
                }
            } else {
                if (max > (500 + (upgLevel - 1) * 50)) {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", max));
                } else {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 500 + (upgLevel - 1) * 50));
                }
            }
        } else if (override < 0 && max < 0) {
            if (!DurabilityListGenerator.checkRecipeStringFile(inventoryItem.item).isEmpty()) {
                int custom = DurabilityListGenerator.checkMatFile(ItemRegistry.getItem(DurabilityListGenerator.checkRecipeStringFile(inventoryItem.item)), inventoryItem);
                if (upgLevel < 1) {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", custom));
                } else if (upgLevel == 1) {
                    if (custom > 500) {
                        inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", custom));
                    } else {
                        inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 500));
                        /*if (inventoryItem.getGndData().hasKey("durability")) {
                            inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", inventoryItem.getGndData().getInt("durability") + (500 - custom)));
                        }*/
                    }
                } else {
                    if (custom > (500 + (upgLevel - 1) * 50)) {
                        inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", custom));
                    } else {
                        inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 500 + (upgLevel - 1) * 50));
                    }
                }

                /*if (upgLevel < 1) {
                    if (!DurabilityListGenerator.checkRecipeStringFile(inventoryItem.item).isEmpty()) {
                        inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", DurabilityListGenerator.checkMatFile(ItemRegistry.getItem(DurabilityListGenerator.checkRecipeStringFile(inventoryItem.item)), inventoryItem)));
                    } else {
                        inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 150));
                    }
                } else if (upgLevel == 1) {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 500));
                } else {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 500 + (upgLevel - 1) * 50));
                }*/
            } else {
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 150));
            }
        } else {
            inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityMax", 150));
        }
        if (inventoryItem.getGndData().getInt("durability") > inventoryItem.getGndData().getInt("durabilityMax")) {
            inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", inventoryItem.getGndData().getInt("durabilityMax")));
        }
        inventoryItem.setGndData(inventoryItem.getGndData().setInt("durabilityLevel",inventoryItem.getGndData().getInt("upgradeLevel",0)));
    }

    public static void calcChance(InventoryItem inventoryItem){
        float chance = DurabilityListGenerator.checkChanceFile(inventoryItem.item);
        if (chance != 0) {
            inventoryItem.setGndData(inventoryItem.getGndData().setFloat("chance", chance));
        }
    }

    //display durability tooltip
    public static double tooltipDisplay(InventoryItem item){
        int durabilityRaw = item.getGndData().getInt("durability");
        int durabilityMax = item.getGndData().getInt("durabilityMax");

        double durabilityPercent = Math.floor(((float) (durabilityRaw * 1000) / durabilityMax));
        durabilityPercent = durabilityPercent/10;
        if (durabilityPercent <= 0) {
            durabilityPercent = 1;
        }
        return durabilityPercent;
    }

    //base degradation calculation
    //excludes interactions & mining tools
    public static void runDegradation(InventoryItem inventoryItem, ItemAttackerMob attackerMob){
        //if (inventoryItem != null) {
            if (!inventoryItem.getGndData().hasKey("durability") || !inventoryItem.getGndData().hasKey("durabilityMax") || !inventoryItem.getGndData().hasKey("durabilityRepair")) {
                DurabilityCalc.calcDurability(inventoryItem,attackerMob.getLevel());
            }
            if (inventoryItem.getGndData().hasKey("chance")) {
                boolean breakDur = inventoryItem.getGndData().getFloat("chance") <= new GameRandom().getFloatBetween(0F, 1F);
                if (breakDur) {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", inventoryItem.getGndData().getInt("durability") - 1));
                    if (inventoryItem.getGndData().getInt("durability") <= 0) {
                        PlayerMob player = (PlayerMob) attackerMob;
                        //if (!player.isServer()) {
                            SoundManager.playSound(Durability.breakSound, SoundEffect.effect(attackerMob).volume(1.5f));
                            SoundManager.playSound(GameResources.crack, SoundEffect.effect(attackerMob).volume(2f).pitch(GameRandom.globalRandom.getFloatBetween(0.5f, 0.78f)));
                        //}
                        Iterator slots = player.getInv().streamPlayerSlots(false, false, false, true).iterator();
                        while (slots.hasNext()) {
                            PlayerInventorySlot slot = (PlayerInventorySlot) slots.next();
                            if (slot.getItem(player.getInv()) == inventoryItem) {
                                inventoryItem.setAmount(0);
                                slot.setItem(player.getInv(), (InventoryItem) null);
                            }
                        }
                    }
                }
            } else {
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", inventoryItem.getGndData().getInt("durability") - 1));
                if (inventoryItem.getGndData().getInt("durability") <= 0) {
                    PlayerMob player = (PlayerMob) attackerMob;
                    //if (!player.isServer()) {
                        SoundManager.playSound(Durability.breakSound, SoundEffect.effect(attackerMob).volume(1.5f));
                        SoundManager.playSound(GameResources.crack, SoundEffect.effect(attackerMob).volume(2f).pitch(GameRandom.globalRandom.getFloatBetween(0.5f, 0.78f)));
                    //}
                    Iterator slots = player.getInv().streamPlayerSlots(false, false, false, true).iterator();
                    while (slots.hasNext()) {
                        PlayerInventorySlot slot = (PlayerInventorySlot) slots.next();
                        if (slot.getItem(player.getInv()) == inventoryItem) {
                            inventoryItem.setAmount(0);
                            slot.setItem(player.getInv(), (InventoryItem) null);
                        }
                    }
                }
            }
        //}
    }

    public static void runDegradation(InventoryItem inventoryItem, Mob attackerMob){
        if (inventoryItem != null) {
            if (!inventoryItem.getGndData().hasKey("durability") || !inventoryItem.getGndData().hasKey("durabilityMax") || !inventoryItem.getGndData().hasKey("durabilityRepair")) {
                DurabilityCalc.calcDurability(inventoryItem,attackerMob.getLevel());
            }
            if (inventoryItem.getGndData().hasKey("chance")) {
                boolean breakDur = inventoryItem.getGndData().getFloat("chance", 0.5F) >= new GameRandom().getFloatBetween(0F, 1F);
                if (breakDur) {
                    inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", inventoryItem.getGndData().getInt("durability") - 1));
                    if (inventoryItem.getGndData().getInt("durability") <= 0) {
                        PlayerMob player = (PlayerMob) attackerMob;
                        //if (!player.isServer()) {
                            SoundManager.playSound(Durability.breakSound, SoundEffect.effect(attackerMob).volume(1.5f));
                            SoundManager.playSound(GameResources.crack, SoundEffect.effect(attackerMob).volume(2f).pitch(GameRandom.globalRandom.getFloatBetween(0.5f, 0.78f)));
                        //}
                        Iterator slots = player.getInv().streamPlayerSlots(false, false, false, true).iterator();
                        while (slots.hasNext()) {
                            PlayerInventorySlot slot = (PlayerInventorySlot) slots.next();
                            if (slot.getItem(player.getInv()) == inventoryItem) {
                                inventoryItem.setAmount(0);
                                slot.setItem(player.getInv(), (InventoryItem) null);
                            }
                        }
                    }
                }
            } else {
                inventoryItem.setGndData(inventoryItem.getGndData().setInt("durability", inventoryItem.getGndData().getInt("durability") - 1));
                if (inventoryItem.getGndData().getInt("durability") <= 0) {
                    PlayerMob player = (PlayerMob) attackerMob;
                    //if (!player.isServer()) {
                        SoundManager.playSound(Durability.breakSound, SoundEffect.effect(attackerMob).volume(1.5f));
                        SoundManager.playSound(GameResources.crack, SoundEffect.effect(attackerMob).volume(2f).pitch(GameRandom.globalRandom.getFloatBetween(0.5f, 0.78f)));
                    //}
                    Iterator slots = player.getInv().streamPlayerSlots(false, false, false, true).iterator();
                    while (slots.hasNext()) {
                        PlayerInventorySlot slot = (PlayerInventorySlot) slots.next();
                        if (slot.getItem(player.getInv()) == inventoryItem) {
                            inventoryItem.setAmount(0);
                            slot.setItem(player.getInv(), (InventoryItem) null);
                        }
                    }
                }
            }
        }
    }
}

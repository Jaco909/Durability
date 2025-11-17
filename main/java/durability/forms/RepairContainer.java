package durability.forms;

import durability.objects.RepairStationObjectEntity;
import durability.scripts.DurabilityCalc;
import durability.scripts.RepairableItemContainerSlot;
import necesse.engine.GameLog;
import necesse.engine.GameTileRange;
import necesse.engine.GlobalData;
import necesse.engine.Settings;
import necesse.engine.network.NetworkClient;
import necesse.engine.network.Packet;
import necesse.engine.network.PacketReader;
import necesse.engine.network.PacketWriter;
import necesse.engine.network.packet.PacketOpenContainer;
import necesse.engine.network.server.ServerClient;
import necesse.engine.registries.ContainerRegistry;
import necesse.engine.registries.ItemRegistry;
import necesse.engine.registries.RecipeTechRegistry;
import necesse.entity.objectEntity.UpgradeStationObjectEntity;
import necesse.entity.objectEntity.interfaces.OEInventory;
import necesse.inventory.Inventory;
import necesse.inventory.InventoryItem;
import necesse.inventory.InventoryItemsRemoved;
import necesse.inventory.InventoryRange;
import necesse.inventory.container.Container;
import necesse.inventory.container.customAction.EmptyCustomAction;
import necesse.inventory.container.object.CraftingStationContainer;
import necesse.inventory.container.object.UpgradeStationContainer;
import necesse.inventory.container.slots.ContainerSlot;
import necesse.inventory.container.slots.UpgradableItemContainerSlot;
import necesse.inventory.item.Item;
import necesse.inventory.item.upgradeUtils.UpgradableItem;
import necesse.inventory.item.upgradeUtils.UpgradedItem;
import necesse.inventory.recipe.CanCraft;
import necesse.inventory.recipe.Recipe;
import necesse.level.maps.Level;
import necesse.level.maps.multiTile.MultiTile;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;

public class RepairContainer extends Container {
    public final int UPGRADE_SLOT;
    public final int MATERIAL_SLOT;
    public final RepairStationObjectEntity upgradeEntity;
    public final EmptyCustomAction upgradeButton;
    public final GameTileRange ingredientRange;
    private LinkedHashSet<Inventory> nearbyInventories = new LinkedHashSet();

    public RepairContainer(final NetworkClient client, int uniqueSeed, RepairStationObjectEntity upgradeEntity, PacketReader reader) {
        super(client, uniqueSeed);
        this.upgradeEntity = upgradeEntity;
        this.UPGRADE_SLOT = this.addSlot(new RepairableItemContainerSlot(upgradeEntity.inventory, 0));
        this.addInventoryQuickTransfer(this.UPGRADE_SLOT, this.UPGRADE_SLOT);
        this.MATERIAL_SLOT = this.addSlot(new ContainerSlot(upgradeEntity.inventory, 1));
        this.addInventoryQuickTransfer(this.MATERIAL_SLOT, this.MATERIAL_SLOT);
        MultiTile multiTile = upgradeEntity.getLevelObject().getMultiTile();
        Rectangle tileRectangle = multiTile.getTileRectangle(0, 0);
        this.ingredientRange = new GameTileRange(CraftingStationContainer.nearbyCraftTileRange, tileRectangle);
        this.nearbyInventories.addAll(this.craftInventories);
        Iterator var7 = this.getNearbyInventories(upgradeEntity.getLevel(), upgradeEntity.tileX, upgradeEntity.tileY, this.ingredientRange, OEInventory::canUseForNearbyCrafting).iterator();

        while (var7.hasNext()) {
            InventoryRange inventoryRange = (InventoryRange) var7.next();
            this.nearbyInventories.add(inventoryRange.inventory);
        }

        this.upgradeButton = (EmptyCustomAction) this.registerAction(new EmptyCustomAction() {
            protected void run() {
                //Item repairItem = RepairContainer.this.getRepairItem();
                Item repairKit = ItemRegistry.getItem("repairKit");

                if (RepairContainer.this.getSlot(RepairContainer.this.MATERIAL_SLOT).getItem().item == RepairContainer.this.getSlot(RepairContainer.this.UPGRADE_SLOT).getItem().item) {
                    InventoryItem result = RepairContainer.this.getSlot(RepairContainer.this.UPGRADE_SLOT).getItem();
                    int fixAmount;
                    if (RepairContainer.this.getSlot(RepairContainer.this.MATERIAL_SLOT).getItem().getGndData().hasKey("durability")){
                        fixAmount = RepairContainer.this.getSlot(RepairContainer.this.MATERIAL_SLOT).getItem().getGndData().getInt("durability");
                    } else {
                        fixAmount = RepairContainer.this.getSlot(RepairContainer.this.UPGRADE_SLOT).getItem().getGndData().getInt("durabilityMax");
                    }
                    if (result.getGndData().getInt("durability")+fixAmount < result.getGndData().getInt("durabilityMax")) {
                        result.setGndData(result.getGndData().setInt("durability",result.getGndData().getInt("durability")+fixAmount));
                    } else {
                        result.setGndData(result.getGndData().setInt("durability",result.getGndData().getInt("durabilityMax")));
                    }
                    if (RepairContainer.this.getSlot(RepairContainer.this.CLIENT_DRAGGING_SLOT).isClear()) {
                        RepairContainer.this.getSlot(RepairContainer.this.CLIENT_DRAGGING_SLOT).setItem(result);
                        RepairContainer.this.getSlot(RepairContainer.this.UPGRADE_SLOT).setItem((InventoryItem) null);
                        if (RepairContainer.this.getSlot(RepairContainer.this.MATERIAL_SLOT).getItemAmount() > 1) {
                            RepairContainer.this.getSlot(RepairContainer.this.MATERIAL_SLOT).getItem().setAmount(RepairContainer.this.getSlot(RepairContainer.this.MATERIAL_SLOT).getItemAmount()-1);
                        } else {
                            RepairContainer.this.getSlot(RepairContainer.this.MATERIAL_SLOT).setItem((InventoryItem) null);
                        }
                    } else {
                        RepairContainer.this.getSlot(RepairContainer.this.UPGRADE_SLOT).setItem(result);
                    }
                    DurabilityCalc.updateMaxDurability(result);
                    DurabilityCalc.updateRepairItem(result);
                } else {
                    InventoryItem result = RepairContainer.this.getSlot(RepairContainer.this.UPGRADE_SLOT).getItem();
                    int fixAmount;
                    if (RepairContainer.this.getSlot(RepairContainer.this.MATERIAL_SLOT).getItem().item == repairKit) {
                        fixAmount = result.getGndData().getInt("durabilityMax")/6;
                    } else {
                        fixAmount = result.getGndData().getInt("durabilityMax")/4;
                    }
                    if (result.getGndData().getInt("durability")+fixAmount < result.getGndData().getInt("durabilityMax")) {
                        result.setGndData(result.getGndData().setInt("durability",result.getGndData().getInt("durability")+fixAmount));
                    } else {
                        result.setGndData(result.getGndData().setInt("durability",result.getGndData().getInt("durabilityMax")));
                    }
                    if (RepairContainer.this.getSlot(RepairContainer.this.CLIENT_DRAGGING_SLOT).isClear()) {
                        RepairContainer.this.getSlot(RepairContainer.this.CLIENT_DRAGGING_SLOT).setItem(result);
                        RepairContainer.this.getSlot(RepairContainer.this.UPGRADE_SLOT).setItem((InventoryItem) null);
                        if (RepairContainer.this.getSlot(RepairContainer.this.MATERIAL_SLOT).getItemAmount() > 1) {
                            RepairContainer.this.getSlot(RepairContainer.this.MATERIAL_SLOT).getItem().setAmount(RepairContainer.this.getSlot(RepairContainer.this.MATERIAL_SLOT).getItemAmount()-1);
                        } else {
                            RepairContainer.this.getSlot(RepairContainer.this.MATERIAL_SLOT).setItem((InventoryItem) null);
                        }
                    } else {
                        RepairContainer.this.getSlot(RepairContainer.this.UPGRADE_SLOT).setItem(result);
                    }
                    DurabilityCalc.updateMaxDurability(result);
                    DurabilityCalc.updateRepairItem(result);
                }
            }
        });
    }

    public boolean canRepair(Item repairItem) {
        return repairItem != null;
    }


    public CanCraft canUpgrade(UpgradedItem upgradedItem, boolean countAllIngredients) {
        if (upgradedItem != null) {
            Recipe recipe = new Recipe("air", RecipeTechRegistry.NONE, upgradedItem.cost);
            return this.canCraftRecipe(recipe, this.getCraftInventories(), countAllIngredients);
        } else {
            return null;
        }
    }

    private boolean useNearbyInventories() {
        return this.client.isServer() ? this.client.craftingUsesNearbyInventories : (Boolean) Settings.craftingUseNearby.get();
    }

    public Collection<Inventory> getCraftInventories() {
        return (Collection) (this.useNearbyInventories() ? this.nearbyInventories : super.getCraftInventories());
    }

    public UpgradedItem getUpgradedItem() {
        ContainerSlot slot = this.getSlot(this.UPGRADE_SLOT);
        if (!slot.isClear()) {
            InventoryItem slotItem = slot.getItem();
            if (slotItem.item instanceof UpgradableItem && ((UpgradableItem) slotItem.item).getCanBeUpgradedError(slotItem) == null) {
                return ((UpgradableItem) slotItem.item).getUpgradedItem(slotItem);
            }
        }

        return null;
    }

    public Item getRepairItem() {
        ContainerSlot slot = this.getSlot(this.UPGRADE_SLOT);
        if (!slot.isClear()) {
            InventoryItem slotItem = slot.getItem();
            if (slotItem.getGndData().hasKey("durabilityRepair") && ItemRegistry.itemExists(slotItem.getGndData().getString("durabilityRepair"))) {
                Item validItem = ItemRegistry.getItem(slotItem.getGndData().getString("durabilityRepair","repairKit"));
                return validItem;
            } else if (slotItem.getGndData().getString("durabilityRepair").equalsIgnoreCase("anylog")) {
                return ItemRegistry.getItem("fakeAnyLog");
            }
        }
        return ItemRegistry.getItem("repairKit");
    }


    public void tick() {
        super.tick();
        if (this.client.isClient() && (Boolean) Settings.craftingUseNearby.get()) {
            boolean updateCraftable = false;

            Inventory inv;
            for (Iterator var2 = this.nearbyInventories.iterator(); var2.hasNext(); inv.clean()) {
                inv = (Inventory) var2.next();
                if (inv.isDirty()) {
                    updateCraftable = true;
                }
            }

            if (updateCraftable) {
                GlobalData.updateCraftable();
            }
        }

    }

    public boolean isValid(ServerClient client) {
        if (!super.isValid(client)) {
            return false;
        } else {
            return !this.upgradeEntity.removed() && this.upgradeEntity.getLevelObject().isInInteractRange(client.playerMob);
        }
    }

    public static void openAndSendContainer(int containerID, ServerClient client, Level level, int tileX, int tileY, Packet extraContent) {
        if (!level.isServer()) {
            throw new IllegalStateException("Level must be a server level");
        } else {
            Packet packet = new Packet();
            PacketWriter writer = new PacketWriter(packet);
            if (extraContent != null) {
                writer.putNextContentPacket(extraContent);
            }

            PacketOpenContainer p = PacketOpenContainer.LevelObject(containerID, tileX, tileY, packet);
            ContainerRegistry.openAndSendContainer(client, p);
        }
    }

    public static void openAndSendContainer(int containerID, ServerClient client, Level level, int tileX, int tileY) {
        openAndSendContainer(containerID, client, level, tileX, tileY, (Packet) null);
    }
}
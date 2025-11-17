package durability.forms;

import necesse.engine.GlobalData;
import necesse.engine.Settings;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.localization.Localization;
import necesse.engine.localization.message.GameMessage;
import necesse.engine.localization.message.LocalMessage;
import necesse.engine.network.client.Client;
import necesse.engine.registries.ItemRegistry;
import necesse.engine.util.GameBlackboard;
import necesse.engine.window.GameWindow;
import necesse.engine.window.WindowManager;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.mobs.itemAttacker.ItemAttackerMob;
import necesse.gfx.GameBackground;
import necesse.gfx.Renderer;
import necesse.gfx.camera.GameCamera;
import necesse.gfx.drawOptions.texture.SharedTextureDrawOptions;
import necesse.gfx.drawables.SortedDrawable;
import necesse.gfx.fairType.FairType;
import necesse.gfx.fairType.TypeParsers;
import necesse.gfx.fairType.parsers.TypeParser;
import necesse.gfx.forms.ContainerComponent;
import necesse.gfx.forms.Form;
import necesse.gfx.forms.components.*;
import necesse.gfx.forms.components.chat.ChatMessage;
import necesse.gfx.forms.components.containerSlot.FormContainerSlot;
import necesse.gfx.forms.components.lists.FormRecipeList;
import necesse.gfx.forms.components.localComponents.FormLocalCheckBox;
import necesse.gfx.forms.components.localComponents.FormLocalLabel;
import necesse.gfx.forms.components.localComponents.FormLocalTextButton;
import necesse.gfx.forms.presets.containerComponent.ContainerFormSwitcher;
import necesse.gfx.forms.presets.containerComponent.object.UpgradeStationContainerForm;
import necesse.gfx.gameFont.FontOptions;
import necesse.gfx.gameTexture.GameTexture;
import necesse.gfx.gameTooltips.*;
import necesse.gfx.ui.ButtonColor;
import necesse.inventory.InventoryItem;
import necesse.inventory.InventoryUpdateListener;
import necesse.inventory.container.object.UpgradeStationContainer;
import necesse.inventory.item.Item;
import necesse.inventory.item.ItemStatTip;
import necesse.inventory.item.ItemStatTipList;
import necesse.inventory.item.upgradeUtils.UpgradableItem;
import necesse.inventory.item.upgradeUtils.UpgradedItem;
import necesse.inventory.recipe.CanCraft;
import necesse.inventory.recipe.Ingredient;
import necesse.level.maps.hudManager.HudDrawElement;

import java.awt.*;
import java.util.List;

public class RepairContainerForm <T extends RepairContainer> extends ContainerFormSwitcher<T> {
    public Form mainForm = (Form)this.addComponent(new Form(400, 120));
    public UpgradedItem lastUpgradedItem;
    private final int upgradeContentY;
    private FormContentBox upgradeContent;
    //protected FormLocalCheckBox useNearby;
    protected FormLocalTextButton upgradeButton;
    //protected HudDrawElement rangeElement;
    protected FormRecipeList recipeUpdateListener;
    protected InventoryUpdateListener inventoryUpdateListener;

    public RepairContainerForm(Client client, final T container) {
        super(client, container);
        FormFlow flow = new FormFlow(5);
        this.mainForm.addComponent((FormLocalLabel)flow.nextY(new FormLocalLabel(container.upgradeEntity.getObject().getLocalization(), new FontOptions(20), 0, this.mainForm.getWidth() / 2, 5), 5));
        this.mainForm.addComponent((FormLocalLabel)flow.nextY(new FormLocalLabel("ui", "repairplaceitem", new FontOptions(16), 0, this.mainForm.getWidth() / 2, 4, this.mainForm.getWidth() - 10), 5));
        final GameTexture[] decals = new GameTexture[]{Settings.UI.inventoryslot_icon_weapon, Settings.UI.inventoryslot_icon_helmet};
        final GameTexture[] decals2 = new GameTexture[]{Settings.UI.inventoryslot_icon_fuel};
        this.mainForm.addComponent(new FormContainerSlot(client, container, container.UPGRADE_SLOT, this.mainForm.getWidth() / 2 - 20, flow.next(45)) {
            public void drawDecal(PlayerMob perspective) {
                int decal = (int)(System.currentTimeMillis() % (long)(decals.length * 1000)) / 1000;
                this.setDecal(decals[decal]);
                super.drawDecal(perspective);
            }
        });
        this.mainForm.addComponent(new FormContainerSlot(client, container, container.MATERIAL_SLOT, this.mainForm.getWidth() / 2 + 30, 67) {
            public void drawDecal(PlayerMob perspective) {
                int decal = (int)(System.currentTimeMillis() % (long)(decals.length * 1000)) / 1000;
                //this.setDecal(decals2[0]);
                super.drawDecal(perspective);
            }
        });
        this.upgradeContentY = flow.next();
        int upgradeButtonMaxWidth = 300;
        int upgradeButtonWidth = Math.min(this.mainForm.getWidth() - 8, upgradeButtonMaxWidth);
        this.upgradeButton = (FormLocalTextButton)this.mainForm.addComponent(new FormLocalTextButton("ui", "repairbutton", this.mainForm.getWidth() / 2 - upgradeButtonWidth / 2, flow.next(28), upgradeButtonWidth, FormInputSize.SIZE_24, ButtonColor.BASE) {});
        this.upgradeButton.onClicked((e) -> container.upgradeButton.runAndSend());
        this.lastUpgradedItem = container.getUpgradedItem();
        this.updateFormContent();
        this.makeCurrent(this.mainForm);
    }

    protected void init() {
        super.init();
        /*if (this.rangeElement != null) {
            this.rangeElement.remove();
        }

        this.rangeElement = new HudDrawElement() {
            public void addDrawables(List<SortedDrawable> list, GameCamera camera, PlayerMob perspective) {
                if (RepairContainerForm.this.useNearby.isHovering()) {
                    final SharedTextureDrawOptions options = ((RepairContainer)RepairContainerForm.this.container).ingredientRange.getDrawOptions(new Color(255, 255, 255, 200), new Color(255, 255, 255, 75), ((RepairContainer)RepairContainerForm.this.container).upgradeEntity.getTileX(), ((RepairContainer)RepairContainerForm.this.container).upgradeEntity.getTileY(), camera);
                    if (options != null) {
                        list.add(new SortedDrawable() {
                            public int getPriority() {
                                return -1000000;
                            }

                            public void draw(TickManager tickManager) {
                                options.draw();
                            }
                        });
                    }

                }
            }
        };*/
        //this.client.getLevel().hudManager.addElement(this.rangeElement);
        GlobalData.craftingLists.add(this.recipeUpdateListener = new FormRecipeList() {
            public void updateCraftable() {
                RepairContainerForm.this.updateFormContent();
            }

            public void updateRecipes() {
            }
        });
        this.inventoryUpdateListener = ((RepairContainer)this.container).upgradeEntity.inventory.addSlotUpdateListener(new InventoryUpdateListener() {
            public void onSlotUpdate(int slot) {
                RepairContainerForm.this.lastUpgradedItem = ((RepairContainer)RepairContainerForm.this.container).getUpgradedItem();
                RepairContainerForm.this.updateFormContent();
            }

            public boolean isDisposed() {
                return RepairContainerForm.this.isDisposed();
            }
        });
    }

    public void updateFormContent() {
        if (this.upgradeContent != null) {
            this.mainForm.removeComponent(this.upgradeContent);
        }

        FormFlow flow = new FormFlow(this.upgradeContentY);
        this.upgradeContent = (FormContentBox)this.mainForm.addComponent(new FormContentBox(0, flow.next(), this.mainForm.getWidth(), 300));
        FormFlow upgradeFlow = new FormFlow();
        CanCraft canCraft = null;
        if (!this.container.upgradeEntity.inventory.isSlotClear(0)) {
            this.upgradeContent.addComponent((FormLocalLabel)upgradeFlow.nextY(new FormLocalLabel("ui", "repairItemsHeader", new FontOptions(20), 0, this.upgradeContent.getWidth() / 2, 0, this.upgradeContent.getWidth() - 10), 2));
            //this.upgradeContent.addComponent((FormLocalLabel)upgradeFlow.nextY(new FormLocalLabel(new LocalMessage("ui", "repairItems", new Object[]{"item1", this.container.getRepairItem().getStringID(), "item2", this.container.upgradeEntity.inventory.getItemSlot(0).getStringID()}), new FontOptions(12), 0, this.upgradeContent.getWidth() / 2, 10, this.upgradeContent.getWidth() - 10), 5));
            FormFairTypeLabel label;
            if (this.container.getRepairItem() != null && !this.container.getRepairItem().getStringID().equalsIgnoreCase("repairKit")) {
                label = new FormFairTypeLabel("[item=" + this.container.upgradeEntity.inventory.getItemSlot(0).getStringID() + "]" + "[item=" + this.container.getRepairItem().getStringID() + "]" + "[item=repairKit]", this.upgradeContent.getMinContentWidth() / 2, 10);
            } else {
                label = new FormFairTypeLabel( "[item=" + this.container.upgradeEntity.inventory.getItemSlot(0).getStringID() + "]" + "[item=repairKit]", this.upgradeContent.getMinContentWidth() / 2, 10);
            }
            label.setMaxWidth(this.upgradeContent.getMinContentWidth() - 10);
            label.setTextAlign(FairType.TextAlign.CENTER);
            label.setParsers(new TypeParser[]{TypeParsers.ItemIcon(30)});
            this.upgradeContent.addComponent((FormFairTypeLabel)upgradeFlow.nextY(label, 2));


            //this.upgradeContent.addComponent((FormFairTypeLabel)upgradeFlow.nextY(new FormFairTypeLabel("[item=repairKit]", this.upgradeContent.getWidth() / 2, 0), 2));

            upgradeFlow.next(10);

            /*canCraft = ((RepairContainer)this.container).canUpgrade(this.lastUpgradedItem, true);
            if (this.lastUpgradedItem.lastItem != null && this.lastUpgradedItem.lastItem.item instanceof UpgradableItem) {
                this.upgradeContent.addComponent((FormLocalLabel)upgradeFlow.nextY(new FormLocalLabel("ui", "upgradesto", new FontOptions(20), 0, this.upgradeContent.getWidth() / 2, 0, this.upgradeContent.getWidth() - 10), 2));
                this.upgradeContent.addComponent((FormLocalLabel)upgradeFlow.nextY(new FormLocalLabel("ui", "upgradesbasestats", new FontOptions(12), 0, this.upgradeContent.getWidth() / 2, 0, this.upgradeContent.getWidth() - 10), 5));
                ItemStatTipList stats = new ItemStatTipList();
                ((UpgradableItem)this.lastUpgradedItem.upgradedItem.item).addUpgradeStatTips(stats, this.lastUpgradedItem.lastItem, this.lastUpgradedItem.upgradedItem, this.client.getPlayer(), (ItemAttackerMob)null);

                for(ItemStatTip stat : stats) {
                    FormFairTypeLabel label = new FormFairTypeLabel("", this.upgradeContent.getMinContentWidth() / 2, 0);
                    label.setMaxWidth(this.upgradeContent.getMinContentWidth() - 10);
                    label.setTextAlign(FairType.TextAlign.CENTER);
                    label.setCustomFairType(stat.toFairType(new FontOptions(16), Settings.UI.successTextColor, Settings.UI.errorTextColor, Settings.UI.warningTextColor, true));
                    this.upgradeContent.addComponent((FormFairTypeLabel)upgradeFlow.nextY(label, 2));
                }

                upgradeFlow.next(10);
            }*/

            FontOptions costFont = new FontOptions(16);
            //this.upgradeContent.addComponent((FormLocalLabel)upgradeFlow.nextY(new FormLocalLabel(new LocalMessage("ui", "upgradescost"), new FontOptions(20), 0, this.upgradeContent.getWidth() / 2, 0), 2));

            /*for(int i = 0; i < this.lastUpgradedItem.cost.length; ++i) {
                Ingredient ingredient = this.lastUpgradedItem.cost[i];
                FormFairTypeLabel label = new FormFairTypeLabel("", this.upgradeContent.getMinContentWidth() / 2, 0);
                label.setMaxWidth(this.upgradeContent.getMinContentWidth() - 10);
                label.setTextAlign(FairType.TextAlign.CENTER);
                FairType text = ingredient.getTooltipText(costFont, canCraft.haveIngredients[i], Settings.UI.activeTextColor, Settings.UI.errorTextColor, true);
                label.setCustomFairType(text);
                this.upgradeContent.addComponent((FormFairTypeLabel)upgradeFlow.nextY(label, 2));
            }*/

            upgradeFlow.next(10);
        } else {
            InventoryItem currentItem = ((RepairContainer)this.container).getSlot(((RepairContainer)this.container).UPGRADE_SLOT).getItem();
            if (currentItem != null) {
                String error = Localization.translate("ui", "notbroken");
                if (currentItem.item instanceof UpgradableItem) {
                    String newError = ((UpgradableItem)currentItem.item).getCanBeUpgradedError(currentItem);
                    if (newError != null) {
                        error = newError;
                    }
                }

                this.upgradeContent.addComponent((FormLabel)upgradeFlow.nextY(new FormLabel(error, (new FontOptions(16)).color(Settings.UI.errorTextColor), 0, this.upgradeContent.getWidth() / 2, 0, this.upgradeContent.getWidth() - 10), 2));
                upgradeFlow.next(10);
            }
        }

        if (this.upgradeContent.getHeight() > upgradeFlow.next()) {
            this.upgradeContent.setHeight(upgradeFlow.next());
        }

        this.upgradeContent.setContentBox(new Rectangle(this.upgradeContent.getWidth(), upgradeFlow.next()));
        flow.next(this.upgradeContent.getHeight());
        flow.nextY(this.upgradeButton, 4);
        //flow.nextY(this.useNearby, 4);

        if (!this.container.upgradeEntity.inventory.isSlotClear(0) && !this.container.upgradeEntity.inventory.isSlotClear(1)) {
            if (this.container.upgradeEntity.inventory.getItemSlot(1) == this.container.getRepairItem() || this.container.upgradeEntity.inventory.getItemSlot(1) == ItemRegistry.getItem("repairKit") || this.container.upgradeEntity.inventory.getItemSlot(1) == this.container.upgradeEntity.inventory.getItemSlot(0)) {
                this.upgradeButton.setActive(true);
            } else if (this.container.getRepairItem().getStringID().equalsIgnoreCase("fakeAnyLog") && this.container.upgradeEntity.inventory.getItemSlot(1).isGlobalIngredient("anylog")) {
                this.upgradeButton.setActive(true);
            }
        } else {
            this.upgradeButton.setActive(false);
        }

        this.mainForm.setHeight(flow.next());
        this.onWindowResized(WindowManager.getWindow());
    }

    public void draw(TickManager tickManager, PlayerMob perspective, Rectangle renderBox) {
        /*if (this.useNearby.isHovering()) {
            Renderer.hudManager.fadeHUD();
        }*/

        super.draw(tickManager, perspective, renderBox);
    }

    public void onWindowResized(GameWindow window) {
        super.onWindowResized(window);
        ContainerComponent.setPosFocus(this.mainForm);
    }

    public boolean shouldOpenInventory() {
        return true;
    }

    public void dispose() {
        super.dispose();
        Settings.hasCraftingListExpanded.cleanListeners();
        Settings.hasCraftingFilterExpanded.cleanListeners();
        /*if (this.rangeElement != null) {
            this.rangeElement.remove();
        }*/

        if (this.recipeUpdateListener != null) {
            GlobalData.craftingLists.remove(this.recipeUpdateListener);
        }

        if (this.inventoryUpdateListener != null) {
            this.inventoryUpdateListener.dispose();
        }

    }
}
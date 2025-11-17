package durability.items;

import necesse.engine.localization.Localization;
import necesse.engine.util.GameBlackboard;
import necesse.entity.mobs.PlayerMob;
import necesse.gfx.gameTooltips.ListGameTooltips;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.matItem.MatItem;

public class FakeAnyLog extends MatItem {

    public FakeAnyLog() {
        super(100, Rarity.RARE);
        this.setItemCategory(new String[]{"materials"});
    }

    public ListGameTooltips getTooltips(InventoryItem item, PlayerMob perspective, GameBlackboard blackboard) {
        ListGameTooltips tooltips = super.getTooltips(item, perspective, blackboard);
        tooltips.add(Localization.translate("itemtooltip", "fakeAnyLogTipMat"));
        tooltips.add(Localization.translate("itemtooltip", "fakeAnyLogTip"));
        return tooltips;
    }
}
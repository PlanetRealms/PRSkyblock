package gg.mylittleplanet.skyblock.item.fake.impl.worth;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.item.fake.FakeItemData;
import gg.mylittleplanet.skyblock.item.fake.FakeItemModification;
import gg.mylittleplanet.skyblock.item.worth.ItemWorthConfig;
import gg.mylittleplanet.skyblock.item.worth.SellGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

public class FakeItemWorthModification extends FakeItemModification<FakeItemWorthConfig> {

    public FakeItemWorthModification(int orderIndex) {
        super("worth", FakeItemWorthConfig.class, orderIndex);
    }

    @Override
    public boolean shouldApply(@NotNull MLPPlayer holder, @NotNull FakeItemData data) {
        if (!this.getConfig().isEnabled()) return false;
        final boolean required = this.getConfig().hasRequiredNbt(data.getItemMeta());

        final var player = holder.getOnlinePlayer();
        if (player == null) return false;  // should not happen, but make sure

        final boolean isBlacklisted = !(player.getOpenInventory().getTopInventory().getHolder() instanceof SellGUI)
                && this.getConfig().isBlacklisted(data.getMaterial(), data.getItemMeta());

        return required && !isBlacklisted;
    }

    @Override
    public void apply(@NotNull MLPPlayer player, @NotNull FakeItemData data) {
        final var meta = data.getItemMeta();

        final int worth = ItemWorthConfig.getWorth(data.getMaterial(), meta);
        if (worth <= 0) return; // don't apply if the item has no worth
        
        final int totalWorth = worth * data.getAmount();

        final var loreBuilder = data.getLoreBuilder();
        for (String line : this.getConfig().getLore()) {
            final Component colored = ColorUtils.color(
                    this.getLorePrefix() + line,
                    Placeholder.parsed("worth", String.valueOf(worth)),
                    Placeholder.parsed("total_worth", String.valueOf(totalWorth))
            );
            loreBuilder.addLine(colored.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        }

        loreBuilder.apply();
    }


}
package gg.mylittleplanet.skyblock.item.fake.impl.worth;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.item.fake.FakeItemData;
import gg.mylittleplanet.skyblock.item.fake.FakeItemModification;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

public class FakeItemWorthModification extends FakeItemModification<FakeItemWorthConfig> {

    public FakeItemWorthModification(int orderIndex) {
        super("worth", FakeItemWorthConfig.class, orderIndex);
    }

    public int getWorth(@NotNull Material material, @NotNull ItemMeta meta) {
        final var config = this.getConfig();

        // NBT-specific worth takes priority
        final var pdc = meta.getPersistentDataContainer();
        for (var entry : config.getNbtWorth().entrySet())
            if (pdc.has(entry.getKey()))
                return entry.getValue();

        return config.getMaterialWorth().getOrDefault(material, config.getDefaultWorth());
    }

    @Override
    public void apply(@NotNull MLPPlayer player, @NotNull FakeItemData data) {
        System.out.println("APPLY WORTH MODIFICATION");
        final var meta = data.getItemMeta();

        final int worth = this.getWorth(data.getMaterial(), meta);
        final int totalWorth = worth * data.getAmount();

        final var loreBuilder = data.getLoreBuilder();
        for (String line : this.getConfig().getLore()) {
            final Component colored = ColorUtils.color(
                    this.getLorePrefix() + line,
                    Placeholder.parsed("worth", String.valueOf(worth)),
                    Placeholder.parsed("total_worth", String.valueOf(totalWorth))
            );
            System.out.println("ADD LINE = " + colored);
            loreBuilder.addLine(colored.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        }

        loreBuilder.apply();
        data.setItemMeta(meta);
    }


}
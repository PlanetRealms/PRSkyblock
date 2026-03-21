package gg.mylittleplanet.skyblock.player.enchantment.bonus;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.item.fake.FakeItemData;
import gg.mylittleplanet.skyblock.item.fake.FakeItemModification;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.utils.EnchantmentUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.enchantments.Enchantment;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class FakeItemEnchantmentBonusModification extends FakeItemModification<FakeItemEnchantmentBonusConfig> {
    private final @NotNull Object source;

    public FakeItemEnchantmentBonusModification(@NotNull String id,
                                                int orderIndex,
                                                @NotNull Object source) {
        super(id, FakeItemEnchantmentBonusConfig.class, orderIndex);
        this.source = source;
    }

    @Override
    public void apply(@NotNull MLPPlayer player, @NotNull FakeItemData data) {
        final var enchants = data.getItemStack().getEnchantments();
        if (enchants.isEmpty()) return;

        final var loreBuilder = data.getLoreBuilder();

        final var bonusLore = new ArrayList<Component>();
        enchants.keySet().forEach(enchantment -> handleEnchantmentLore(player, bonusLore, enchantment));

        final var config = this.getConfig();

        if (!bonusLore.isEmpty()) {
            // Header
            for (Component line : config.getHeaderLore())
                loreBuilder.addLine(this.getLorePrefix(), line);

            // Entries
            for (Component comp : bonusLore)
                loreBuilder.addLine(this.getLorePrefix(), comp);

            // Footer
            for (Component line : config.getFooterLore())
                loreBuilder.addLine(this.getLorePrefix(), line);
        }

        loreBuilder.apply();
    }

    private void handleEnchantmentLore(@NotNull MLPPlayer player, @NotNull List<Component> lore, @NotNull Enchantment enchantment) {
        // Adapt your player attrs logic; placeholder for MLPPlayer.getAttributes().getEnchantmentBonus()...
        final int value = player.getAttributes().getEnchantmentBonus().getValue()
                .getBonus(enchantment)
                .getTotalFromSource(source);

        if (value <= 0) return;

        for (String line : this.getConfig().getEntryLore()) {
            final Component colored = ColorUtils.color(
                     line,
                    Placeholder.parsed("value", String.valueOf(value)),
                    Placeholder.component("stat", EnchantmentUtils.getEnchantmentDisplayName(enchantment))
            );
            lore.add(colored);
        }
    }
}

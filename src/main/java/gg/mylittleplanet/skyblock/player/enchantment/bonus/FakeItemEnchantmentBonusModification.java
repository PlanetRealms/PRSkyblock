package gg.mylittleplanet.skyblock.player.enchantment.bonus;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.item.fake.FakeItemData;
import gg.mylittleplanet.skyblock.item.fake.FakeItemModification;
import gg.mylittleplanet.skyblock.item.fake.BaseFakeItemModificationConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.utils.EnchantmentUtils;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.enchantments.Enchantment;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

// FIXME not registered and might not work like the previous one
public class FakeItemEnchantmentBonusModification extends FakeItemModification<BaseFakeItemModificationConfig> {
    private final @NotNull Object source;
    private final @NotNull List<@NotNull String> header;
    private final @NotNull List<@NotNull String> entry;
    private final @NotNull List<@NotNull String> footer;

    public FakeItemEnchantmentBonusModification(int orderIndex,
                                                @NotNull Object source,
                                                @NotNull List<@NotNull String> header,
                                                @NotNull List<@NotNull String> entry,
                                                @NotNull List<@NotNull String> footer) {
        super("enchantment_bonus", BaseFakeItemModificationConfig.class, orderIndex);
        this.source = source;
        this.header = header;
        this.entry = entry;
        this.footer = footer;
    }

    @Override
    public void apply(@NotNull MLPPlayer player, @NotNull FakeItemData data) {
        final var meta = data.getItemMeta();
        final var loreBuilder = data.getLoreBuilder();

        final var bonusLore = new ArrayList<Component>();
        RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).forEach(enchantment -> {
            if (meta.hasEnchant(enchantment))
                handleEnchantmentLore(player, bonusLore, enchantment);
        });

        if (!bonusLore.isEmpty()) {
            // Header
            for (String line : header) {
                final Component colored = ColorUtils.color(this.getLorePrefix() + line);
                loreBuilder.addLine(colored.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
            }

            // Entries
            for (Component comp : bonusLore)
                loreBuilder.addLine(comp);

            // Footer
            for (String line : footer) {
                final Component colored = ColorUtils.color(this.getLorePrefix() + line);
                loreBuilder.addLine(colored.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
            }
        }

        loreBuilder.apply();
        data.setItemMeta(meta);
    }

    private void handleEnchantmentLore(@NotNull MLPPlayer player, @NotNull List<Component> lore, @NotNull Enchantment enchantment) {
        // Adapt your player attrs logic; placeholder for MLPPlayer.getAttributes().getEnchantmentBonus()...
        final int value = player.getAttributes().getEnchantmentBonus().getValue()
                .getBonus(enchantment)
                .getTotalFromSource(source);

        if (value <= 0) return;

        for (String line : entry) {
            final Component colored = ColorUtils.color(
                    this.getLorePrefix() + line,
                    Placeholder.parsed("value", String.valueOf(value)),
                    Placeholder.component("stat", EnchantmentUtils.getEnchantmentDisplayName(enchantment))
            );
            lore.add(colored.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        }
    }
}

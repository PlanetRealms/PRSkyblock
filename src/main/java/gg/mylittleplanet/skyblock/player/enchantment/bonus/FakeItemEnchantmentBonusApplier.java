package gg.mylittleplanet.skyblock.player.enchantment.bonus;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.item.fake.FakeItemApplier;
import gg.mylittleplanet.skyblock.item.fake.FakeItemData;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import gg.mylittleplanet.toolkit.utils.EnchantmentUtils;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.enchantments.Enchantment;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class FakeItemEnchantmentBonusApplier implements FakeItemApplier {
    private final @NotNull Object source;
    private final @NotNull ConfigProperty<List<String>> headerConfig;
    private final @NotNull ConfigProperty<List<String>> footerConfig;
    private final @NotNull ConfigProperty<List<String>> entryConfig;

    @Override
    public void accept(@NotNull MLPPlayer mlpPlayer, @NotNull FakeItemData fakeItemData) {
        final var itemMeta = fakeItemData.itemMeta();
        final List<Component> lore = itemMeta.hasLore() ? new ArrayList<>(itemMeta.lore()) : new ArrayList<>();
        final List<Component> bonusLore = new ArrayList<>();

        RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).forEach(enchantment -> {
            if (itemMeta.hasEnchant(enchantment))
                this.handleAttributeLore(mlpPlayer, bonusLore, enchantment);
        });

        if (!bonusLore.isEmpty()) {
            final List<String> headerLines = headerConfig.get().stream()
                    .map(line -> "§z" + line)
                    .toList();
            final var header = ColorUtils.color(headerLines);
            for (int i = 0; i < header.size(); i++)
                bonusLore.add(i, header.get(i)
                        .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));

            bonusLore.addAll(lore);

            final List<String> footerLines = footerConfig.get().stream()
                    .map(line -> "§z" + line)
                    .toList();
            final var footer = ColorUtils.color(footerLines);
            for (var comp : footer)
                bonusLore.add(comp.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));

            itemMeta.lore(bonusLore);
        }
    }

    private void handleAttributeLore(MLPPlayer mlpPlayer,
                                     List<Component> lore,
                                     Enchantment enchantment) {
        final int value = mlpPlayer.getAttributes().getEnchantmentBonus().getValue()
                .getBonus(enchantment)
                .getTotalFromSource(source);

        if (value <= 0) return;

        final List<String> entryLines = entryConfig.get().stream()
                .map(line -> "§z" + line)
                .toList();
        ColorUtils.color(
                        entryLines,
                        Placeholder.parsed("value", String.valueOf(value)),
                        Placeholder.component("stat", EnchantmentUtils.getEnchantmentDisplayName(enchantment))
                )
                .forEach(comp ->
                        lore.add(comp.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE))
                );
    }
}
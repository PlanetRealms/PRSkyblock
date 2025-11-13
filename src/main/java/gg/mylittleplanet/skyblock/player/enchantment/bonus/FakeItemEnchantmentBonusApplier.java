package gg.mylittleplanet.skyblock.player.enchantment.bonus;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.item.FakeItemMetaApplier;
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
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class FakeItemEnchantmentBonusApplier implements FakeItemMetaApplier {
    private final @NotNull Object source;
    private final @NotNull ConfigProperty<List<String>> headerConfig;
    private final @NotNull ConfigProperty<List<String>> footerConfig;
    private final @NotNull ConfigProperty<List<String>> entryConfig;

    @Override
    public void accept(@NotNull MLPPlayer mlpPlayer, @NotNull ItemMeta itemMeta) {
        final List<Component> lore = itemMeta.hasLore() ? new ArrayList<>(itemMeta.lore()) : new ArrayList<>();
        final List<Component> bonusLore = new ArrayList<>();

        RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).forEach(enchantment -> {
            if (itemMeta.hasEnchant(enchantment))
                this.handleAttributeLore(mlpPlayer, bonusLore, enchantment);
        });

        if (!bonusLore.isEmpty()) {
            final var header = ColorUtils.color(headerConfig.get());
            for (int i = 0; i < header.size(); i++)
                bonusLore.add(i, header.get(i)
                        .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));

            bonusLore.addAll(lore);

            final var footer = ColorUtils.color(footerConfig.get());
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


        // FIXME WTFFFF. It's the same toString but not equals???
        System.out.println("SOURCE = " + source);
        System.out.println("BY SOURCE = " + mlpPlayer.getAttributes().getEnchantmentBonus().getValue()
                .getBonus(enchantment).getModifiersBySource()
        );
        System.out.println("SOURCE FROM MAP = " + mlpPlayer.getAttributes().getEnchantmentBonus().getValue()
                .getBonus(enchantment).getModifiersBySource().get(source)
        );

        System.out.println("ATTRIBUTE LORE VALUE = " + value);

        if (value <= 0) return;

        ColorUtils.color(
                        entryConfig.get(),
                        Placeholder.parsed("value", String.valueOf(value)),
                        Placeholder.component("stat", EnchantmentUtils.getEnchantmentDisplayName(enchantment))
                )
                .forEach(comp ->
                        lore.add(comp.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE))
                );
    }
}
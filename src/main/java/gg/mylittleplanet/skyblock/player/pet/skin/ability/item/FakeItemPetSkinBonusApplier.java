package gg.mylittleplanet.skyblock.player.pet.skin.ability.item;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.item.FakeItemMetaApplier;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.PlayerAttribute;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class FakeItemPetSkinBonusApplier implements FakeItemMetaApplier {
    public static final String SOURCE = "pet_skin_ability";

    @Override
    public void accept(@NotNull MLPPlayer mlpPlayer, @NotNull ItemMeta itemMeta) {
        final List<Component> lore = itemMeta.hasLore() ? new ArrayList<>(itemMeta.lore()) : new ArrayList<>();
        final List<Component> bonusLore = new ArrayList<>();

        if (itemMeta.hasEnchant(Enchantment.LOOTING))
            this.handleAttributeLore(mlpPlayer, bonusLore, PlayerAttribute.ADDITIONAL_LOOTING, "Looting");

        if (!bonusLore.isEmpty()) {
            final var header = ColorUtils.color(PetConfig.Skin.AffectedItemBonusLore.HEADER.get());
            for (int i = 0; i < header.size(); i++)
                bonusLore.add(i, header.get(i)
                        .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));

            bonusLore.addAll(lore);

            final var footer = ColorUtils.color(PetConfig.Skin.AffectedItemBonusLore.FOOTER.get());
            for (var comp : footer)
                bonusLore.add(comp.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));

            itemMeta.lore(bonusLore);
        }
    }

    private void handleAttributeLore(MLPPlayer mlpPlayer,
                                     List<Component> lore,
                                     PlayerAttribute attribute,
                                     String displayName) {
        final int value = mlpPlayer.getAttributes().get(attribute)
                .getTotalFromSource(SOURCE)
                .intValue();

        System.out.println("ATTRIBUTE FINAL VAL = " + mlpPlayer.getAttributes().get(attribute).getFinalAmount());
        System.out.println("Attribute: " + displayName + ", Value: " + value);
        if (value <= 0) return;

        ColorUtils.color(
                        PetConfig.Skin.AffectedItemBonusLore.ENTRY.get(),
                        Placeholder.parsed("value", String.valueOf(value)),
                        Placeholder.parsed("stat", displayName)
                )
                .forEach(comp ->
                        lore.add(comp.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE))
                );
    }
}

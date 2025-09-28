package gg.mylittleplanet.skyblock.player.pet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PetSkinItemArgument extends CustomArgument<PetSkinItem, String> {

    public PetSkinItemArgument() {
        super(new StringArgument("item"), info -> {
            final PetSkin petSkin = info.previousArgs().getUnchecked(info.previousArgs().count() - 1);
            final String skinItemId = info.input();
            final PetSkinItem skinItem = petSkin.getSkinItem(skinItemId);
            if (skinItem == null) {
                if (info.sender() instanceof Player player)
                    INSTANCE.getSounds().get("player-pet-invalid-skin-item").play(player);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_PET_INVALID_SKIN_ITEM.get(),
                        Placeholder.parsed("skin_item", skinItemId),
                        Placeholder.parsed("skin", petSkin.id())
                ));
            }
            return skinItem;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info -> {
            final PetSkin petSkin = info.previousArgs().getUnchecked(info.previousArgs().count() - 1);
            if (petSkin == null) return List.of();
            return petSkin.skinItems().stream()
                    .map(PetSkinItem::id)
                    .toList();
        }));
    }
}
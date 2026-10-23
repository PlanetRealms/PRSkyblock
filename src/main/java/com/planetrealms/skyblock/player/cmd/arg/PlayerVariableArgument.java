package com.planetrealms.skyblock.player.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.player.variable.PlayerVariablesConfig;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.Locale;

/**
 * Accepts only configured player variables, with dynamic suggestions after reload.
 */
public class PlayerVariableArgument extends CustomArgument<String, String> {
    
    public PlayerVariableArgument() {
        super(new StringArgument("key"), info -> {
            final String key = info.input().toLowerCase(Locale.ROOT);
            
            if (!PlayerVariablesConfig.isDefined(key)) {
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        "<red>Unknown player variable: <key>",
                        Placeholder.unparsed("key", info.input())
                ));
            }
            
            return key;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(_ ->
                PlayerVariablesConfig.getKeys()
        ));
    }
}

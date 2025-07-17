package gg.mylittleplanet.skyblock.player.auth.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.GreedyStringArgument;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.toolkit.utils.ColorUtils;

import java.util.regex.Pattern;

public class AuthCodeArgument extends CustomArgument<String, String> {
    private static final Pattern SIX_DIGIT_PATTERN = Pattern.compile("\\d{6}");

    public AuthCodeArgument() {
        super(new GreedyStringArgument("code"), info -> {
            // code is always 6 characters long, but can contain spaces
            final String code = info.currentInput().replace(" ", "");
            if (!SIX_DIGIT_PATTERN.matcher(code).matches()) {
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_2FA_INVALID_CODE_FORMAT.getValue()
                ));
            }
            return code;
        });
    }
}

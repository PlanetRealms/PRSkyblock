package gg.mylittleplanet.skyblock.test;

import gg.mylittleplanet.commandapi.AbstractArgumentTree;
import gg.mylittleplanet.commandapi.AbstractCommandTree;
import gg.mylittleplanet.commandapi.BukkitExecutable;
import gg.mylittleplanet.commandapi.arguments.AbstractArgument;
import gg.mylittleplanet.commandapi.arguments.Argument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public class UsageCommandTree extends AbstractCommandTree<UsageCommandTree, Argument<?>, CommandSender> implements BukkitExecutable<UsageCommandTree> {
    public static @NotNull String INCORRECT_USAGE_MSG = "<red>Incorrect command usage. Correct usage: <usage>";
    public static @NotNull String INCORRECT_USAGE_SOUND = "command-incorrect-usage";

    public UsageCommandTree(@NotNull String commandName) {
        super(commandName);

        if (!this.getExecutor().hasAnyExecutors())
            this.executes((sender, args) -> {
                return this.sendHelpUsage(sender, args, null);
            });
    }


    @SafeVarargs
    public final UsageCommandTree thenNestedWithHelp(AbstractArgumentTree<?, Argument<?>, CommandSender>... trees) {
        System.out.println("HELP TREES = " + Arrays.toString(trees));
        int length = trees.length;
        if (length == 0) {
            return this;
        } else {
            AbstractArgumentTree<?, Argument<?>, CommandSender> combined = trees[(length - 1)];

            for (int i = length - 2; i >= 0; --i) {
                combined = trees[i].then(combined);
            }

            this.setHelpExecutor(trees);
            return this.then(combined);
        }
    }

    @Override
    public UsageCommandTree then(AbstractArgumentTree<?, Argument<?>, CommandSender> tree) {
        System.out.println("THEN = " + tree);
        this.setHelpExecutor(tree);
        return super.then(tree);
    }

    @SafeVarargs
    private void setHelpExecutor(AbstractArgumentTree<?, Argument<?>, CommandSender>... trees) {
        for (final AbstractArgumentTree<?, Argument<?>, CommandSender> tree : trees) {
            final AbstractArgument<?, ?, ?, ?>[] cmdArgs = Arrays.stream(trees)
                    .filter(t -> t instanceof AbstractArgument)
                    .map(t -> (AbstractArgument<?, ?, ?, ?>) t)
                    .toArray(AbstractArgument<?, ?, ?, ?>[]::new);
            if (tree instanceof Argument<?> arg && !arg.getExecutor().hasAnyExecutors()) {
                arg.executes((sender, args) -> {
                    return this.sendHelpUsage(sender, args, arg, cmdArgs);
                });
            }
        }
    }

    private int sendHelpUsage(CommandSender sender, CommandArguments args, Argument<?> arg, AbstractArgument<?, ?, ?, ?>... cmdArgs) {
        final String usageArgs = Arrays.stream(cmdArgs)
                .map(this::getUsageString)
                .reduce((a, b) -> a + " " + b)
                .orElse(null);
        if (usageArgs == null || usageArgs.isBlank()) return 0;

        sender.sendMessage(ColorUtils.color(
                MLPMessages.COMMAND_INCORRECT_USAGE.get(),
                Placeholder.parsed("usage", this.getName() + " " + usageArgs)
        ));
        if (sender instanceof Player player)
            MLPSkyblock.INSTANCE.getSounds().get("command-incorrect-usage").play(player);

        return 1;
    }

    @Override
    public UsageCommandTree instance() {
        return this;
    }

    private String getUsageString(AbstractArgument<?, ?, ?, ?> arg) {
        if (arg.isOptional())
            return "[" + arg.getNodeName() + "]";
        else return arg.getHelpString();
    }
}

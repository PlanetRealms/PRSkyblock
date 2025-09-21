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
import java.util.List;

public class UsageCommandTree extends AbstractCommandTree<UsageCommandTree, Argument<?>, CommandSender> implements BukkitExecutable<UsageCommandTree> {
    private final @NotNull List<String> usages;

    public UsageCommandTree(@NotNull String commandName, @NotNull List<String> usages) {
        super(commandName);
        this.usages = usages;

        if (!this.getExecutor().hasAnyExecutors())
            this.executes((sender, args) -> {
                this.sendHelpUsage(sender, args, null);
            });
    }


    public UsageCommandTree thenNestedWithHelp(AbstractArgumentTree<?, Argument<?>, CommandSender>... trees) {
        System.out.println("HELP TREES = " + Arrays.toString(trees));
        int length = trees.length;
        if (length == 0) {
            return this;
        } else {
            AbstractArgumentTree<?, Argument<?>, CommandSender> combined = trees[(length - 1)];

            for (int i = length - 2; i >= 0; --i) {
                combined = ((AbstractArgumentTree) trees[i]).then(combined);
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

    private void setHelpExecutor(AbstractArgumentTree<?, Argument<?>, CommandSender>... trees) {
        for (int i = 0; i < trees.length; i++) {
            final AbstractArgumentTree<?, Argument<?>, CommandSender> tree = trees[i];
            final AbstractArgument<?, ?, ?, ?>[] cmdArgs = Arrays.stream(trees)
                    .filter(t -> t instanceof AbstractArgument)
                    .map(t -> (AbstractArgument<?, ?, ?, ?>) t)
                    .toArray(AbstractArgument<?, ?, ?, ?>[]::new);
            if (tree instanceof BukkitExecutable<?> executable
                    && tree instanceof Argument<?> arg
                    && !executable.getExecutor().hasAnyExecutors()) {
                executable.executes((sender, args) -> {
                    this.sendHelpUsage(sender, args, arg, cmdArgs);
                });
            }
        }
    }

    private int sendHelpUsage(CommandSender sender, CommandArguments args, Argument<?> arg, AbstractArgument<?, ?, ?, ?>... cmdArgs) {
        final String input = args.fullInput();

        System.out.println("FULL INPUT = " + input);

        System.out.println("ARGS = " + Arrays.toString(args.args()));
        // System.out.println("ARGS MAP = " + args.argsMap());
        // System.out.println("RAW ARGS MAP = " + args.rawArgsMap());

        System.out.println("OWN ARG = " + arg);
        System.out.println("OWN ARGS = " + Arrays.toString(cmdArgs));

        this.register();

        final String usageString = this.usages.stream()
                .filter(usage -> usage.startsWith(input))
                .findFirst()
                .orElse(null);
        System.out.println("USAGE STRING = " + usageString);
        if (usageString == null) return 0;

        sender.sendMessage(ColorUtils.color(
                MLPMessages.COMMAND_INCORRECT_USAGE.get(),
                Placeholder.parsed("usage", usageString)
        ));
        if (sender instanceof Player player)
            MLPSkyblock.INSTANCE.getSounds().get("command-incorrect-usage").play(player);

        return 1;
    }

    @Override
    public UsageCommandTree instance() {
        return this;
    }
}

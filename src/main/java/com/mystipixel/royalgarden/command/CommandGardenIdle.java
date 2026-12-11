package com.mystipixel.royalgarden.command;

import com.mystipixel.royalskyblock.util.Text;
import com.willfp.eco.core.EcoPlugin;
import com.willfp.eco.core.command.impl.PluginCommand;
import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * {@code /garden} while RoyalGarden is idle (a file it cannot run without could not be read, or it failed
 * to start). It only says why, so players see a reason instead of "Unknown command"; it never opens,
 * creates or changes anything. messages.yml may not have been read, so the text is fixed here.
 */
public final class CommandGardenIdle extends PluginCommand {

    private final String reason;

    /** @param reason finishes "Garden is disabled: ", e.g. "config.yml could not be read, see console" */
    public CommandGardenIdle(EcoPlugin plugin, String name, String reason) {
        super(plugin, name, CommandGarden.PERMISSION, false);
        this.reason = reason;
    }

    /** The line sent to anyone who runs the command. */
    public String message() {
        return "&cGarden is disabled: " + reason + ".";
    }

    @Override
    public void onExecute(CommandSender sender, List<String> args) {
        sender.sendMessage(Text.color(message()));
    }
}

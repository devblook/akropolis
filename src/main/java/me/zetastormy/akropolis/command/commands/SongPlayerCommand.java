package me.zetastormy.akropolis.command.commands;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import me.zetastormy.akropolis.AkropolisPlugin;
import me.zetastormy.akropolis.Permissions;
import me.zetastormy.akropolis.command.InjectableCommand;
import me.zetastormy.akropolis.config.Message;
import me.zetastormy.akropolis.module.modules.world.SongPlayerManager;
import me.zetastormy.akropolis.util.text.TextUtil;
import net.kyori.adventure.text.Component;

public class SongPlayerCommand extends InjectableCommand {
    private final AkropolisPlugin plugin;

    public SongPlayerCommand(AkropolisPlugin plugin, List<String> aliases) {
        super(plugin, "songplayer", "Manage the song player", aliases);
        this.plugin = plugin;
    }

	@Override
	public void onCommand(CommandSender sender, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            Message.CONSOLE_NOT_ALLOWED.send(sender);
            return;
        }

        if (!sender.hasPermission(Permissions.COMMAND_SONG_PLAYER.getPermission())) {
            Message.NO_PERMISSION.send(sender);
            return;
        }

        if (args.length == 0) {
            Message.HELP_SONG_PLAYER.toComponentList().forEach(sender::sendMessage);
            return;
        }

        SongPlayerManager songPlayerManager = plugin.getSongPlayerManager();

        if (songPlayerManager.getSongPlayer() == null) {
            Message.SONG_PLAYER_NOT_LOADED.send(sender);
            return;
        }

        // User commands
        switch (args[0].toLowerCase()) {
            case "toggle" -> {
                final String newStatus = (songPlayerManager.togglePlayer(player) ? "enabled" : "disabled");
                Message.SONG_PLAYER_TOGGLED.sendWithReplacement(
                    player,
                    "sp_player_status",
                    Component.text(newStatus)
                );

                return;
            }

            case "status" -> {
                Message.SONG_PLAYER_STATUS.sendAsList(player);

                return;
            }
        }

        if (!sender.hasPermission(Permissions.COMMAND_SONG_PLAYER_ADMIN.getPermission())) {
            Message.NO_PERMISSION.send(sender);
            return;
        }

        // Admin commands
        switch (args[0].toLowerCase()) {
            case "setpos" -> {
                songPlayerManager.setLocation(player.getLocation());
                Message.SONG_PLAYER_SET_LOCATION.send(sender);
            }

            case "skip" -> {
                songPlayerManager.skip();

                // Delay it, because the change is not immediate in the song player.
                Bukkit.getScheduler().runTaskLaterAsynchronously(getPlugin(), () -> {
                    Message.SONG_PLAYER_SKIPPED.sendWithReplacement(
                        sender,
                        "current_song",
                        TextUtil.parse(songPlayerManager.getCurrentSong()));
                }, 20L);
            }

            default -> {
                // Send help message when unknown subcommand is used
                Message.HELP_SONG_PLAYER.toComponentList().forEach(sender::sendMessage);
            }
        }
	}
}

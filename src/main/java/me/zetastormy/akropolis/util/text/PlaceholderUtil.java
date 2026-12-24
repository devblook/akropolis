/*
 * This file is part of Akropolis
 *
 * Copyright (c) 2025 DevBlook Team and others
 *
 * Akropolis free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Akropolis is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Akropolis. If not, see <http://www.gnu.org/licenses/>.
 */

package me.zetastormy.akropolis.util.text;

import java.util.Stack;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.xxmicloxx.NoteBlockAPI.model.Playlist;

import io.github.miniplaceholders.api.MiniPlaceholders;
import me.clip.placeholderapi.PlaceholderAPI;
import me.zetastormy.akropolis.AkropolisPlugin;
import me.zetastormy.akropolis.config.Message;
import me.zetastormy.akropolis.module.modules.world.SongPlayerManager;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public class PlaceholderUtil {
    private static boolean papi = false;
    private static boolean miniplaceholders = false;

    private PlaceholderUtil() {
        throw new UnsupportedOperationException();
    }

    private static String formatLocation(Location loc) {
        return loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ();
    }

    private static String getCurrentSong() {
        SongPlayerManager songPlayerManager = AkropolisPlugin.getInstance().getSongPlayerManager();
        return songPlayerManager != null ? songPlayerManager.getCurrentSong() : "No song playing";
    }

    private static String getNextSong() {
        SongPlayerManager songPlayerManager = AkropolisPlugin.getInstance().getSongPlayerManager();

        if (songPlayerManager != null) {
            int currentSongIndex = songPlayerManager.getSongPlayer().getPlayedSongIndex();
            Playlist playlist = songPlayerManager.getSongPlayer().getPlaylist();

            if (currentSongIndex == playlist.getCount()) {
                return playlist.get(0).getTitle();
            }

            return playlist.get(currentSongIndex +  1).getTitle();
        }

        return "No song playing";
    }

    private static String getSongVolume() {
        SongPlayerManager songPlayerManager = AkropolisPlugin.getInstance().getSongPlayerManager();
        return songPlayerManager != null ? String.valueOf(songPlayerManager.getSongPlayer().getVolume()) : "Undefined";
    }

    public static String getSongPlayerGlobalStatus() {
        final SongPlayerManager songPlayerManager = AkropolisPlugin.getInstance().getSongPlayerManager();
        return songPlayerManager != null ? (songPlayerManager.isPlaying() ? "enabled" : "disabled") : "disabled";
    }

    public static String getSongPlayerPlayerStatus(final Player player) {
        final SongPlayerManager songPlayerManager = AkropolisPlugin.getInstance().getSongPlayerManager();
        return songPlayerManager != null ? (songPlayerManager.isListening(player) ? "enabled" : "disabled") : "disabled";
    }

    private static String getSongLoopStatus() {
        SongPlayerManager songPlayerManager = AkropolisPlugin.getInstance().getSongPlayerManager();

        // TODO
        return "";
    }

    /**
     * Pushes a tag resolver onto the stack that inserts (self-closing) the given component for the given name.
     * @param tagResolvers the mutable stack of tag resolvers
     * @param name the name of the tag to resolve (e.g. "player", "ping", etc.)
     * @param component the component to insert when the tag is resolved
     */
    private static void pushTagResolver(final Stack<TagResolver> tagResolvers, final String name, final Component component) {
        tagResolvers.push(TagResolver.resolver(name, (argumentQueue, context)
                -> Tag.selfClosingInserting(component)));
    }

    private static Stack<TagResolver> globalTagResolver() {
        final Stack<TagResolver> tagResolvers = new Stack<>();

        pushTagResolver(tagResolvers, "prefix", TextUtil.parse(Message.PREFIX.raw()));
        pushTagResolver(tagResolvers, "online", Component.text(Bukkit.getOnlinePlayers().size()));
        pushTagResolver(tagResolvers, "online_max", Component.text(Bukkit.getMaxPlayers()));
        pushTagResolver(tagResolvers, "current_song", Component.text(getCurrentSong()));
        pushTagResolver(tagResolvers, "next_song", Component.text(getNextSong()));
        pushTagResolver(tagResolvers, "song_volume", Component.text(getSongVolume()));
        pushTagResolver(tagResolvers, "loop_song", Component.text(getSongLoopStatus()));
        pushTagResolver(tagResolvers, "sp_global_status", Component.text(getSongPlayerGlobalStatus()));

        return tagResolvers;
    }

    public static Component setPlaceholders(String rawText) {
        return TextUtil.parseWithPlaceholders(rawText, TagResolver.resolver(globalTagResolver()));
    }


    public static Component setPlaceholders(String rawText, Audience audience) {
        if (!(audience instanceof Player player)) {
            return setPlaceholders(rawText);
        }

        final Stack<TagResolver> tagResolvers = globalTagResolver();

        pushTagResolver(tagResolvers, "player", Component.text(player.getName()));
        pushTagResolver(tagResolvers, "ping", Component.text(player.getPing()));
        pushTagResolver(tagResolvers, "world", Component.text(player.getWorld().getName()));
        pushTagResolver(tagResolvers, "location", Component.text(formatLocation(player.getLocation())));
        pushTagResolver(tagResolvers, "sp_player_status", Component.text(getSongPlayerPlayerStatus(player)));

        if (papi) {
            tagResolvers.push(papiTag(player));
        }

        if (miniplaceholders) {
            tagResolvers.push(MiniPlaceholders.audienceGlobalPlaceholders());
        }

        return TextUtil.parse(rawText, audience, TagResolver.resolver(tagResolvers));
    }

    @SuppressWarnings("deprecation")
    public static TagResolver papiTag(Player player) {
        return TagResolver.resolver("papi", (argumentQueue, context) -> {
            String papiPlaceholder = argumentQueue.popOr("papi tag requires an argument").value();
            String parsedPlaceholder = TextUtil.raw(LegacyComponentSerializer
                    .legacySection()
                    .deserialize(ChatColor.translateAlternateColorCodes('&',
                            PlaceholderAPI.setPlaceholders(player, '%' + papiPlaceholder + '%'))));

            return Tag.selfClosingInserting(TextUtil.parse(parsedPlaceholder));
        });
    }

    public static void setPapiState(boolean papiState) {
        papi = papiState;
    }

    public static void setMPState(boolean miniplaceholdersState) {
        miniplaceholders = miniplaceholdersState;
    }
}

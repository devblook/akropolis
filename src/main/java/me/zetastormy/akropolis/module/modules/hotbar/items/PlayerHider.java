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

package me.zetastormy.akropolis.module.modules.hotbar.items;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;

import me.zetastormy.akropolis.config.ConfigType;
import me.zetastormy.akropolis.config.Message;
import me.zetastormy.akropolis.module.modules.hotbar.HotbarItem;
import me.zetastormy.akropolis.module.modules.hotbar.HotbarManager;
import me.zetastormy.akropolis.util.ItemStackBuilder;
import net.kyori.adventure.text.Component;

public class PlayerHider extends HotbarItem {
    private final List<UUID> hidden;
    private final boolean playersHiddenOnJoin;
    private final ConfigurationSection hiddenItemSection;
    private final ConfigurationSection notHiddenItemSection;
    private final int cooldown;
    private String refreshMode = "OFF";
    private long refreshRate;

    public PlayerHider(HotbarManager hotbarManager, int slot, String keyValue) {
        super(hotbarManager, slot, keyValue);
        hidden = new ArrayList<>();

        FileConfiguration config = getHotbarManager().getConfig(ConfigType.SETTINGS);
        this.hiddenItemSection = config.getConfigurationSection("player_hider.hidden");
        this.notHiddenItemSection = config.getConfigurationSection("player_hider.not_hidden");

        String rawMode = config.getString("player_hider.refresh.mode", "ON");
        if (!rawMode.equalsIgnoreCase("ON") && !rawMode.equalsIgnoreCase("OFF")) {
            this.getPlugin().getSLF4JLogger().warn(
                "Invalid player hider refresh mode '{}' in path '{}', using default",
                rawMode,
                "player_hider.refresh.mode"
            );
            rawMode = "ON";
        }
        this.refreshMode = rawMode;

        this.refreshRate = config.getLong("player_hider.refresh.rate", 20);

        this.playersHiddenOnJoin = config.getBoolean("join_settings.players_hidden", false);
        cooldown = config.getInt("player_hider.cooldown");
    }

    @Override
    public void setConfigurationSection(final ConfigurationSection section) {
        if (this.playersHiddenOnJoin) {
            super.setConfigurationSection(section.getConfigurationSection("hidden"));
        } else {
            super.setConfigurationSection(section.getConfigurationSection("not_hidden"));
        }
    }

    @Override
    protected ItemStack buildRawItem(final Player player) {
        if (this.hidden.contains(player.getUniqueId())) {
            return ItemStackBuilder.getItemStack(this.hiddenItemSection, player).build();
        } else {
            return ItemStackBuilder.getItemStack(this.notHiddenItemSection, player).build();
        }
    }

    public boolean isRefreshEnabledImpl(Player player) {
        return this.refreshMode.equalsIgnoreCase("ON");
    }

    @Override
    public long getRefreshRate() {
        return this.refreshRate;
    }

    @SuppressWarnings("deprecation")
    @Override
    protected void onInteract(Player player) {
        if (!getHotbarManager().tryCooldown(player.getUniqueId(), "player_hider", cooldown)) {
            Message.COOLDOWN_ACTIVE.sendWithReplacement(player, "time", Component.text(getHotbarManager().getCooldown(player.getUniqueId(), "player_hider")));
            return;
        }

        if (!hidden.contains(player.getUniqueId())) {
            for (Player pl : Bukkit.getServer().getOnlinePlayers()) {
                player.hidePlayer(pl);
            }

            hidden.add(player.getUniqueId());
            Message.PLAYER_HIDER_HIDDEN.send(player);

            player.getInventory().setItem(getSlot(), this.buildItem(player));
        } else {
            for (Player pl : Bukkit.getServer().getOnlinePlayers()) {
                player.showPlayer(pl);
            }

            hidden.remove(player.getUniqueId());
            Message.PLAYER_HIDER_SHOWN.send(player);

            player.getInventory().setItem(getSlot(), this.buildItem(player));
        }
    }

    @SuppressWarnings("deprecation")
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        if (hidden.contains(player.getUniqueId())) {
            for (Player pl : Bukkit.getServer().getOnlinePlayers()) {
                player.showPlayer(pl);
            }
        }

        hidden.remove(player.getUniqueId());
    }

    @SuppressWarnings("deprecation")
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player playerToHide = event.getPlayer();

        hidden.forEach(uuid -> {
            Player player = Bukkit.getPlayer(uuid);

            if (player == null) return;

            player.hidePlayer(playerToHide);
        });

        if (playersHiddenOnJoin) {
            for (Player player : Bukkit.getServer().getOnlinePlayers()) {
                playerToHide.hidePlayer(player);
            }

            hidden.add(playerToHide.getUniqueId());
        }
    }

    @SuppressWarnings("deprecation")
    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        if (getHotbarManager().inDisabledWorld(player.getLocation()) && hidden.contains(player.getUniqueId())) {
            for (Player p : Bukkit.getOnlinePlayers())
                player.showPlayer(p);
            hidden.remove(player.getUniqueId());
        }
    }

    @SuppressWarnings("deprecation")
    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawnEvent(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (hidden.contains(player.getUniqueId())) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                player.showPlayer(p);
            }
            hidden.remove(player.getUniqueId());
        }
    }
}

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

import java.util.Collections;
import java.util.List;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import me.zetastormy.akropolis.config.ConfigType;
import me.zetastormy.akropolis.config.Message;
import me.zetastormy.akropolis.module.modules.hotbar.HotbarItem;
import me.zetastormy.akropolis.module.modules.hotbar.HotbarManager;
import net.kyori.adventure.text.Component;

public class CustomItem extends HotbarItem {
    private final String key;
    private final int cooldown;
    private final List<String> actions;
    private String globalRefreshMode = "OFF";
    private long globalRefreshRate;

    public CustomItem(HotbarManager hotbarManager, int slot, String key) {
        super(hotbarManager, slot, key);
        this.key = key;

        ConfigurationSection itemSettings = getPlugin().getConfigManager().getFile(ConfigType.SETTINGS).get()
                .getConfigurationSection("custom_join_items.items." + key);

        if (itemSettings == null) {
            cooldown = 0;
            actions = Collections.emptyList();
            return;
        }

        cooldown = itemSettings.getInt("cooldown", 0);
        actions = itemSettings.getStringList("actions");
    }

    public String getGlobalRefreshMode() {
        return globalRefreshMode;
    }

    public void setGlobalRefreshMode(String globalRefreshMode) {
        this.globalRefreshMode = globalRefreshMode;
    }

    public long getGlobalRefreshRate() {
        return globalRefreshRate;
    }

    public void setGlobalRefreshRate(long globalRefreshRate) {
        this.globalRefreshRate = globalRefreshRate;
    }

    public long getLocalRefreshRate() {
        return this.getConfigurationSection().getLong("refresh.rate", 600);
    }

    public String getLocalRefreshMode() {
        final String rawMode = this.getConfigurationSection().getString("refresh.mode", "DEFAULT");
        if (!rawMode.equalsIgnoreCase("ON") && !rawMode.equalsIgnoreCase("OFF") && !rawMode.equalsIgnoreCase("DEFAULT")) {
            this.getPlugin().getSLF4JLogger().warn(
                "Invalid value '{}' in path '{}.refresh.mode', using default",
                rawMode,
                this.getConfigurationSection().getCurrentPath()
            );
            return "DEFAULT";
        } else {
            return rawMode;
        }
    }

    @Override
    public boolean isRefreshEnabledImpl(final Player player) {
        final String globalMode = this.getGlobalRefreshMode();
        final String localMode = this.getLocalRefreshMode();

        if (!localMode.equalsIgnoreCase("DEFAULT")) {
            return localMode.equalsIgnoreCase("ON");
        } else {
            return globalMode.equalsIgnoreCase("ON");
        }
    }

    @Override
    public long getRefreshRate() {
        final String globalMode = this.getGlobalRefreshMode();
        final String localMode = this.getLocalRefreshMode();

        if (!localMode.equalsIgnoreCase("DEFAULT")) {
            if (localMode.equalsIgnoreCase("ON")) {
                return this.getLocalRefreshRate();
            } else {
                return -1;
            }
        } else if (globalMode.equalsIgnoreCase("ON")) {
            return this.getGlobalRefreshRate();
        } else {
            return -1;
        }
    }

    @Override
    protected void onInteract(Player player) {
        if (!getHotbarManager().tryCooldown(player.getUniqueId(), key, cooldown)) {
            Message.COOLDOWN_ACTIVE.sendWithReplacement(player, "time", Component.text(getHotbarManager().getCooldown(player.getUniqueId(), key)));
            return;
        }

        getPlugin().getActionManager().executeActions(player, actions);
    }
}

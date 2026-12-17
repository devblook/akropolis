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

package me.zetastormy.akropolis.module.modules.hotbar;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerEditBookEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import me.zetastormy.akropolis.AkropolisPlugin;
import me.zetastormy.akropolis.util.ItemStackBuilder;

public abstract class HotbarItem implements Listener {
    private final HotbarManager hotbarManager;
    private ConfigurationSection configurationSection;
    private final String keyValue;
    private final int slot;
    private String globalRefreshMode = "off";
    private long globalRefreshRate;
    private int refreshTaskId = -1;
    private String permission = null;
    private boolean disableMovement;

    protected HotbarItem(HotbarManager hotbarManager, ItemStack item, int slot, String keyValue) {
        this.hotbarManager = hotbarManager;
        this.keyValue = keyValue;
        this.slot = slot;
    }

    public AkropolisPlugin getPlugin() {
        return hotbarManager.getPlugin();
    }

    public HotbarManager getHotbarManager() {
        return hotbarManager;
    }

    protected abstract void onInteract(Player player);

    public String getKeyValue() {
        return keyValue;
    }

    public int getSlot() {
        return slot;
    }

    public String getGlobalRefreshMode() {
        return globalRefreshMode;
    }

    public long getGlobalRefreshRate() {
        return globalRefreshRate;
    }

    public int getRefreshTaskId() {
        return refreshTaskId;
    }

    public void setGlobalRefreshMode(String globalRefreshMode) {
        this.globalRefreshMode = globalRefreshMode;
    }

    public void setGlobalRefreshRate(long globalRefreshRate) {
        this.globalRefreshRate = globalRefreshRate;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }

    public void setDisableMovement(boolean disableMovement) {
        this.disableMovement = disableMovement;
    }

    public void setConfigurationSection(ConfigurationSection configurationSection) {
        this.configurationSection = configurationSection;
    }

    public ConfigurationSection getConfigurationSection() {
        return configurationSection;
    }

    public String getLocalRefreshMode() {
        final String rawMode = this.getConfigurationSection().getString("refresh.mode", "default");
        if (!rawMode.equalsIgnoreCase("on") && !rawMode.equalsIgnoreCase("off") && !rawMode.equalsIgnoreCase("default")) {
            this.getPlugin().getSLF4JLogger().warn(
                "Invalid value '{}' in path '{}.refresh.mode', using default",
                rawMode,
                this.getConfigurationSection().getCurrentPath()
            );
            return "default";
        } else {
            return rawMode;
        }
    }

    public long getLocalRefreshRate() {
        return this.getConfigurationSection().getLong("refresh.rate", 600);
    }

    public boolean isRefreshEnabled() {
        final String globalMode = this.getGlobalRefreshMode();
        final String localMode = this.getLocalRefreshMode();

        if (!localMode.equalsIgnoreCase("default")) {
            return localMode.equalsIgnoreCase("on");
        } else {
            return globalMode.equalsIgnoreCase("on");
        }
    }

    public long getRefreshRate() {
        final String globalMode = this.getGlobalRefreshMode();
        final String localMode = this.getLocalRefreshMode();

        if (!localMode.equalsIgnoreCase("default")) {
            if (localMode.equalsIgnoreCase("on")) {
                return this.getLocalRefreshRate();
            } else {
                return -1;
            }
        } else if (globalMode.equalsIgnoreCase("on")) {
            return this.getGlobalRefreshRate();
        } else {
            return -1;
        }
    }

    public void giveItem(final Player player) {
        if (permission != null && !player.hasPermission(permission))
            return;

        final ItemStack newItem = this.buildItem(player);

        if (getConfigurationSection() != null) {
            if (this.isRefreshEnabled()) {
                this.refreshTaskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(this.getPlugin(), () -> {
                    this.refreshItem(player);
                }, 0L, this.getRefreshRate());
            }
        }

        player.getInventory().setItem(slot, newItem);

        Map<UUID, List<HotbarItem>> players = hotbarManager.getPlayers();

        if (players.containsKey(player.getUniqueId())) {
            players.get(player.getUniqueId()).add(this);

            return;
        }

        List<HotbarItem> items = new ArrayList<>();

        items.add(this);
        players.put(player.getUniqueId(), items);
    }

    private ItemStack buildItem(final Player player) {
        final ItemStack item = ItemStackBuilder.getItemStack(this.getConfigurationSection(), player).build();
        final ItemMeta meta = item.getItemMeta();
        final PersistentDataContainer pdc = meta.getPersistentDataContainer();

        pdc.set(NamespacedKey.minecraft("hotbar-item"), PersistentDataType.STRING, this.keyValue);
        item.setItemMeta(meta);
        return item;
    }

    public void refreshItem(final Player player) {
        if ((this.permission != null && !player.hasPermission(this.permission)) || !this.isRefreshEnabled()) {
            return;
        }

        player.getInventory().setItem(this.slot, this.buildItem(player));
    }

    public void removeItem(Player player) {
        PlayerInventory inventory = player.getInventory();
        ItemStack itemInSlot = inventory.getItem(slot);

        if (itemInSlot == null) return;

        PersistentDataContainer container = itemInSlot.getItemMeta().getPersistentDataContainer();
        String keyValueInItem = container.get(NamespacedKey.minecraft("hotbar-item"), PersistentDataType.STRING);

        if (keyValueInItem != null && keyValueInItem.equals(keyValue)) {
            inventory.remove(itemInSlot);
        }

        hotbarManager.getPlayers().remove(player.getUniqueId());
        Bukkit.getScheduler().cancelTask(this.getRefreshTaskId());
        this.refreshTaskId = -1;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!disableMovement) return;

        Player player = (Player) event.getWhoClicked();

        if (getHotbarManager().inDisabledWorld(player.getLocation())) return;

        List<ItemStack> items = new ArrayList<>();
        items.add(event.getCurrentItem());
        items.add(event.getCursor());
        items.add((event.getClick() == ClickType.NUMBER_KEY) ? player.getInventory().getItem(event.getHotbarButton()) : event.getCurrentItem());

        for (ItemStack item : items) {
            if (item == null || item.getType() == Material.AIR) continue;

            PersistentDataContainer container = item.getItemMeta().getPersistentDataContainer();
            String keyValueInItem = container.get(NamespacedKey.minecraft("hotbar-item"), PersistentDataType.STRING);

            if (keyValueInItem != null && keyValueInItem.equals(keyValue)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBookEdit(PlayerEditBookEvent event) {
        Player player = event.getPlayer();
        if (getHotbarManager().inDisabledWorld(player.getLocation())) return;

        PersistentDataContainer container = event.getPreviousBookMeta().getPersistentDataContainer();
        String keyValueInItem = container.get(NamespacedKey.minecraft("hotbar-item"), PersistentDataType.STRING);

        if (keyValueInItem != null && keyValueInItem.equals(keyValue)) {
            event.setCancelled(true);
        }
    }

    @SuppressWarnings("deprecation")
    @EventHandler
    public void hotbarItemInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        ItemStack itemInHand = player.getItemInHand();

        if (getHotbarManager().inDisabledWorld(player.getLocation()) || itemInHand.getType() == Material.AIR) {
            return;
        }

        PersistentDataContainer container = itemInHand.getItemMeta().getPersistentDataContainer();
        String keyValueInItem = container.get(NamespacedKey.minecraft("hotbar-item"), PersistentDataType.STRING);

        if (keyValueInItem == null || !keyValueInItem.equals(keyValue)) return;

        onInteract(player);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void hotbarPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        if (!getHotbarManager().inDisabledWorld(player.getLocation()))
            giveItem(player);
    }

    @EventHandler
    public void hotbarPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        if (!getHotbarManager().inDisabledWorld(player.getLocation()))
            removeItem(player);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void hotbarWorldChange(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();

        Bukkit.getScheduler().scheduleSyncDelayedTask(getPlugin(), () -> {
            if (getHotbarManager().inDisabledWorld(player.getLocation())) {
                removeItem(player);
            } else {
                giveItem(player);
            }
        }, 5L);
    }

    @EventHandler
    public void hotbarPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();

        if (!getHotbarManager().inDisabledWorld(player.getLocation()))
            giveItem(player);
    }
}

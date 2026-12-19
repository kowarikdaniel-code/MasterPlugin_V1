package de.beispiel.masterplugin;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OreGuiManager implements Listener {

    private final MasterPlugin plugin;

    public OreGuiManager(MasterPlugin plugin) {
        this.plugin = plugin;
    }

    public void openOreMenu(Player player) {
        Map<Material, Double> chances = plugin.getOreChances();
        int size = 27;
        Inventory inv = Bukkit.createInventory(null, size, MasterPlugin.OREGEN_GUI_TITLE);

        int slot = 0;
        for (Map.Entry<Material, Double> entry : chances.entrySet()) {
            if (slot >= 18) break;
            inv.setItem(slot++, createOreItem(entry.getKey(), entry.getValue()));
        }

        // Zurück-Button
        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta meta = back.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§e« Zurück zum Admin-Menü");
            back.setItemMeta(meta);
        }
        inv.setItem(22, back);

        player.openInventory(inv);
    }

    private ItemStack createOreItem(Material material, double chance) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§b" + formatMaterialName(material));
            List<String> lore = new ArrayList<>();
            lore.add("§7Aktuelle Chance: §a" + chance + "%");
            if (material == Material.DIAMOND_ORE) {
                lore.add("§dZusätzlich: Alle 8 Blöcke garantiert!");
            }
            lore.add("");
            lore.add("§eLinksklick: §f+1.0%");
            lore.add("§eRechtsklick: §f-1.0%");
            lore.add("§eShift + Linksklick: §f+0.1%");
            lore.add("§eShift + Rechtsklick: §f-0.1%");
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(MasterPlugin.OREGEN_GUI_TITLE)) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;

        if (clicked.getType() == Material.ARROW) {
            player.performCommand("admin");
            return;
        }

        Material material = clicked.getType();
        if (!plugin.getOreChances().containsKey(material)) return;

        double delta = switch (event.getClick()) {
            case LEFT -> 1.0;
            case RIGHT -> -1.0;
            case SHIFT_LEFT -> 0.1;
            case SHIFT_RIGHT -> -0.1;
            default -> 0.0;
        };

        if (delta == 0.0) return;

        double current = plugin.getOreChances().getOrDefault(material, 0.0);
        plugin.setOreChance(material, current + delta);
        event.setCurrentItem(createOreItem(material, plugin.getOreChances().get(material)));
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.2f);
    }

    private String formatMaterialName(Material material) {
        String[] parts = material.name().toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                sb.append(Character.toUpperCase(part.charAt(0)))
                        .append(part.substring(1))
                        .append(" ");
            }
        }
        return sb.toString().trim();
    }
}

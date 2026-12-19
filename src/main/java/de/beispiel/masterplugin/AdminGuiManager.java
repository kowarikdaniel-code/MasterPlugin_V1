package de.beispiel.masterplugin;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.List;

public class AdminGuiManager implements Listener {

    private final MasterPlugin plugin;
    private final OreGuiManager oreGuiManager;

    public AdminGuiManager(MasterPlugin plugin, OreGuiManager oreGuiManager) {
        this.plugin = plugin;
        this.oreGuiManager = oreGuiManager;
    }

    public void openAdminMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, MasterPlugin.ADMIN_GUI_TITLE);

        inv.setItem(10, createItem(Material.DIAMOND_ORE, "§bOreGen Einstellungen",
                List.of("§7Klicke, um Erz-Chancen zu ändern.", "§dDiamant: Alle 8 Blöcke garantiert!")));

        inv.setItem(12, createItem(Material.PLAYER_HEAD, "§aSpieler verwalten",
                List.of("§7Zeigt alle online Spieler.", "§7Linksklick: Zum Spieler teleportieren", "§7Rechtsklick: Heilen")));

        inv.setItem(14, createItem(Material.GOLDEN_APPLE, "§eSelbst heilen & füttern",
                List.of("§7Setzt deine Herzen & Hunger voll.")));

        inv.setItem(15, createItem(Material.COMMAND_BLOCK, "§6Gamemode wechseln",
                List.of("§7Wechselt zwischen Creative und Survival.")));

        inv.setItem(16, createItem(Material.SUNFLOWER, "§eTag & Sonne",
                List.of("§7Setzt Zeit auf Tag und klares Wetter.")));

        inv.setItem(22, createItem(Material.BARRIER, "§cSchließen", List.of("§7Schließt das Menü.")));

        player.openInventory(inv);
    }

    public void openPlayersMenu(Player admin) {
        Inventory inv = Bukkit.createInventory(null, 54, MasterPlugin.PLAYERS_GUI_TITLE);

        int slot = 0;
        for (Player target : Bukkit.getOnlinePlayers()) {
            if (slot >= 45) break;
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            if (meta != null) {
                meta.setOwningPlayer(target);
                meta.setDisplayName("§a" + target.getName());
                meta.setLore(List.of(
                        "§7Linksklick: §fZu Spieler teleportieren",
                        "§7Rechtsklick: §fSpieler heilen"
                ));
                head.setItemMeta(meta);
            }
            inv.setItem(slot++, head);
        }

        inv.setItem(49, createItem(Material.ARROW, "§e« Zurück", List.of("§7Zurück zum Admin-Menü")));
        admin.openInventory(inv);
    }

    private ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();
        if (!title.equals(MasterPlugin.ADMIN_GUI_TITLE) && !title.equals(MasterPlugin.PLAYERS_GUI_TITLE)) {
            return;
        }

        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;

        if (title.equals(MasterPlugin.ADMIN_GUI_TITLE)) {
            switch (clicked.getType()) {
                case DIAMOND_ORE -> oreGuiManager.openOreMenu(player);
                case PLAYER_HEAD -> openPlayersMenu(player);
                case GOLDEN_APPLE -> {
                    player.setHealth(20.0);
                    player.setFoodLevel(20);
                    player.sendMessage("§aDu wurdest geheilt und gefüttert!");
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.4f);
                }
                case COMMAND_BLOCK -> {
                    if (player.getGameMode() == GameMode.CREATIVE) {
                        player.setGameMode(GameMode.SURVIVAL);
                        player.sendMessage("§eGamemode: §fSurvival");
                    } else {
                        player.setGameMode(GameMode.CREATIVE);
                        player.sendMessage("§eGamemode: §fCreative");
                    }
                    player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.2f);
                }
                case SUNFLOWER -> {
                    player.getWorld().setTime(1000L);
                    player.getWorld().setStorm(false);
                    player.getWorld().setThundering(false);
                    player.sendMessage("§eZeit auf Tag & Wetter auf klar gesetzt!");
                }
                case BARRIER -> player.closeInventory();
                default -> {}
            }
        } else if (title.equals(MasterPlugin.PLAYERS_GUI_TITLE)) {
            if (clicked.getType() == Material.ARROW) {
                openAdminMenu(player);
                return;
            }
            if (clicked.getType() == Material.PLAYER_HEAD && clicked.getItemMeta() != null) {
                String targetName = clicked.getItemMeta().getDisplayName().replace("§a", "");
                Player target = Bukkit.getPlayerExact(targetName);
                if (target == null) {
                    player.sendMessage("§cSpieler ist nicht mehr online.");
                    return;
                }
                if (event.isRightClick()) {
                    target.setHealth(20.0);
                    target.setFoodLevel(20);
                    player.sendMessage("§a" + target.getName() + " wurde geheilt!");
                    target.sendMessage("§aDu wurdest von einem Admin geheilt!");
                } else {
                    player.teleport(target.getLocation());
                    player.sendMessage("§aZu " + target.getName() + " teleportiert.");
                }
            }
        }
    }
}

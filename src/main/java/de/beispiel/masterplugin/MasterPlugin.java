package de.beispiel.masterplugin;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class MasterPlugin extends JavaPlugin {

    public static final String ADMIN_GUI_TITLE = "§8MasterPlugin v1 §7| §cAdmin-Menü";
    public static final String OREGEN_GUI_TITLE = "§8MasterPlugin v1 §7| §bOreGen";
    public static final String PLAYERS_GUI_TITLE = "§8MasterPlugin v1 §7| §aSpieler";

    private final Map<Material, Double> oreChances = new EnumMap<>(Material.class);
    private int generatedCount = 0;

    private AdminGuiManager adminGuiManager;
    private OreGuiManager oreGuiManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadChances();

        this.oreGuiManager = new OreGuiManager(this);
        this.adminGuiManager = new AdminGuiManager(this, this.oreGuiManager);

        getServer().getPluginManager().registerEvents(new GeneratorListener(this), this);
        getServer().getPluginManager().registerEvents(this.oreGuiManager, this);
        getServer().getPluginManager().registerEvents(this.adminGuiManager, this);

        getLogger().info("MasterPlugin v1 wurde erfolgreich aktiviert!");
    }

    @Override
    public void onDisable() {
        saveChances();
        getLogger().info("MasterPlugin v1 wurde deaktiviert.");
    }

    public void loadChances() {
        oreChances.clear();

        if (!getConfig().isConfigurationSection("ores")) {
            getConfig().createSection("ores");
            // Standardwerte: Diamanten = 12.5% (entspricht ca. 1 von 8 Blöcken!)
            getConfig().set("ores.DIAMOND_ORE", 12.5);
            getConfig().set("ores.IRON_ORE", 20.0);
            getConfig().set("ores.GOLD_ORE", 10.0);
            getConfig().set("ores.COAL_ORE", 20.0);
            getConfig().set("ores.COPPER_ORE", 12.0);
            getConfig().set("ores.REDSTONE_ORE", 8.0);
            getConfig().set("ores.LAPIS_ORE", 8.0);
            getConfig().set("ores.EMERALD_ORE", 4.5);
            getConfig().set("ores.NETHERITE_BLOCK", 0.0);
            saveConfig();
        }

        ConfigurationSection section = getConfig().getConfigurationSection("ores");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                Material mat = Material.matchMaterial(key);
                if (mat != null && mat.isBlock()) {
                    double chance = Math.max(0.0, Math.min(100.0, section.getDouble(key, 0.0)));
                    oreChances.put(mat, chance);
                }
            }
        }
    }

    public void saveChances() {
        getConfig().set("ores", null);
        for (Map.Entry<Material, Double> entry : oreChances.entrySet()) {
            getConfig().set("ores." + entry.getKey().name(), entry.getValue());
        }
        saveConfig();
    }

    public Map<Material, Double> getOreChances() {
        return oreChances;
    }

    public void setOreChance(Material material, double chance) {
        double clamped = Math.round(Math.max(0.0, Math.min(100.0, chance)) * 100.0) / 100.0;
        oreChances.put(material, clamped);
        saveChances();
    }

    public int nextGeneratedBlock() {
        generatedCount++;
        return generatedCount;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cDieser Befehl ist nur für Spieler.");
            return true;
        }

        if (!player.hasPermission("masterplugin.admin")) {
            player.sendMessage("§cDazu hast du keine Rechte (masterplugin.admin).");
            return true;
        }

        if (command.getName().equalsIgnoreCase("admin")) {
            adminGuiManager.openAdminMenu(player);
            return true;
        }

        if (command.getName().equalsIgnoreCase("oregen")) {
            if (args.length == 1 && args[0].equalsIgnoreCase("edit")) {
                oreGuiManager.openOreMenu(player);
            } else {
                player.sendMessage("§eVerwendung: §f/oregen edit §7oder §f/admin");
            }
            return true;
        }

        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (command.getName().equalsIgnoreCase("oregen") && args.length == 1 && sender.hasPermission("masterplugin.admin")) {
            return List.of("edit");
        }
        return List.of();
    }
}

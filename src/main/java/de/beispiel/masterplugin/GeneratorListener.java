package de.beispiel.masterplugin;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFormEvent;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class GeneratorListener implements Listener {

    private final MasterPlugin plugin;

    public GeneratorListener(MasterPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onBlockForm(BlockFormEvent event) {
        Block block = event.getBlock();
        Material newType = event.getNewState().getType();

        if (newType != Material.COBBLESTONE) {
            return;
        }

        if (!touchesWaterAndLava(block)) {
            return;
        }

        // Alle 8 Blöcke garantiert ein Diamant-Erz!
        int count = plugin.nextGeneratedBlock();
        if (count % 8 == 0) {
            event.getNewState().setType(Material.DIAMOND_ORE);
            return;
        }

        // Zufällige Chance für die restlichen Erze
        double roll = ThreadLocalRandom.current().nextDouble(0.0, 100.0);
        double cumulative = 0.0;

        for (Map.Entry<Material, Double> entry : plugin.getOreChances().entrySet()) {
            double chance = entry.getValue();
            if (chance <= 0.0) {
                continue;
            }
            cumulative += chance;
            if (roll < cumulative) {
                event.getNewState().setType(entry.getKey());
                return;
            }
        }
    }

    private boolean touchesWaterAndLava(Block block) {
        boolean hasWater = false;
        boolean hasLava = false;

        Block[] neighbors = {
                block.getRelative(1, 0, 0),
                block.getRelative(-1, 0, 0),
                block.getRelative(0, 0, 1),
                block.getRelative(0, 0, -1),
                block.getRelative(0, 1, 0),
                block.getRelative(0, -1, 0)
        };

        for (Block neighbor : neighbors) {
            Material type = neighbor.getType();
            if (type == Material.WATER) {
                hasWater = true;
            } else if (type == Material.LAVA) {
                hasLava = true;
            }
        }

        return hasWater && hasLava;
    }
}

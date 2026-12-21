package Game.Level;

import Utils.EntityConfig;

import java.util.List;

/** goldRequired: gold to mine in this level before the exit opens (0 = no requirement). */
public record Level(String mapFile, List<EntityConfig> entities, List<EntityConfig> enemies, int goldRequired) {
}
package skyxnetwork.miningTycoon.utils;

import skyxnetwork.miningTycoon.MiningTycoon;

/**
 * Centralised level requirement curve.
 *
 * <p>The live 2100-level cap was unreachable with the old exponential curve
 * (1.057^level). This curve uses a configurable polynomial instead, so the
 * early levels are quick and the late levels are a long-term goal.</p>
 */
public final class LevelCurve {

    private LevelCurve() {
    }

    public static double experienceNeeded(MiningTycoon plugin, int level) {
        int safeLevel = Math.max(1, level);
        double base = plugin.getConfig().getDouble("settings.level-curve.base", 100.0);
        double coefficient = plugin.getConfig().getDouble("settings.level-curve.coefficient", 60.0);
        double exponent = plugin.getConfig().getDouble("settings.level-curve.exponent", 2.0);
        return Math.max(1.0, base + coefficient * Math.pow(safeLevel, exponent));
    }
}

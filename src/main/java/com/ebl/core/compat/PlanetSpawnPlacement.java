package com.ebl.core.compat;

import dev.rew1nd.sableschematicapi.survival.BlueprintPlacementPlan;
import dev.sablespawner.spawn.session.spawnqueue.SpawnTicket;
import dev.sablespawner.util.SpawnPatternUtil;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3d;
import world.landfall.deepspace.planet.PlanetRegistry;

/** Bounded geometry-only search; never loads terrain to find a spawn position. */
public final class PlanetSpawnPlacement {
    private static final double PREFERRED_CLEARANCE = 200.0;
    private static final int MAX_ATTEMPTS = 16;

    private PlanetSpawnPlacement() {}

    public static ObjectList<BlueprintPlacementPlan> select(ServerLevel level, SpawnTicket ticket,
            Vector3d target, Predicate<BlueprintPlacementPlan> vacant) {
        if (isPlanetSurface(level)) return new ObjectArrayList<>();
        List<AABB> planets = planetBounds(level);
        if (planets.isEmpty()) return SpawnPatternUtil.newSableBlueprintPlacementPlan(ticket, target);
        ObjectList<BlueprintPlacementPlan> best = new ObjectArrayList<>();
        double bestClearance = -1.0;
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            // Spawner's formation utility mutates its input vector; each attempt needs a fresh copy.
            var plans = SpawnPatternUtil.newSableBlueprintPlacementPlan(ticket, new Vector3d(target));
            if (plans.isEmpty()) return plans;
            double clearance = Double.POSITIVE_INFINITY;
            for (var plan : plans) {
                double distance = clearance(plan.bounds().toMojang(), planets);
                if (distance < 0.0 || !vacant.test(plan)) { clearance = -1.0; break; }
                clearance = Math.min(clearance, distance);
            }
            if (clearance >= PREFERRED_CLEARANCE) return plans;
            if (clearance > bestClearance) { best = plans; bestClearance = clearance; }
        }
        // Keep the original player-distance range; proximity is a preference, collision is forbidden.
        return best;
    }

    public static boolean isAllowed(ServerLevel level, BlueprintPlacementPlan plan) {
        return !isPlanetSurface(level) && clearance(plan.bounds().toMojang(), planetBounds(level)) >= 0.0;
    }

    private static boolean isPlanetSurface(ServerLevel level) {
        // Wormholes point to galaxy dimensions, which must remain available for space spawning.
        if (PlanetRegistry.getGalaxyByDimension(level.dimension()) != null) return false;
        var planet = PlanetRegistry.getPlanetByDimension(level.dimension());
        return planet != null && !planet.isWormhole();
    }

    private static List<AABB> planetBounds(ServerLevel level) {
        return PlanetRegistry.getPlanetsForGalaxy(level.dimension()).stream()
                .filter(planet -> !planet.isWormhole())
                .map(planet -> new AABB(planet.getBoundingBoxMin(), planet.getBoundingBoxMax()))
                .toList();
    }

    /** Shortest hull-to-planet distance; touching or overlapping a planet is always rejected. */
    private static double clearance(AABB hull, List<AABB> planets) {
        if (!finite(hull)) return -1.0;
        double nearest = Double.POSITIVE_INFINITY;
        for (AABB planet : planets) {
            if (!finite(planet)) return -1.0;
            double dx = Math.max(0, Math.max(planet.minX - hull.maxX, hull.minX - planet.maxX));
            double dy = Math.max(0, Math.max(planet.minY - hull.maxY, hull.minY - planet.maxY));
            double dz = Math.max(0, Math.max(planet.minZ - hull.maxZ, hull.minZ - planet.maxZ));
            if (dx == 0 && dy == 0 && dz == 0) return -1.0;
            nearest = Math.min(nearest, Math.hypot(Math.hypot(dx, dy), dz));
        }
        return nearest;
    }

    private static boolean finite(AABB bounds) {
        return Double.isFinite(bounds.minX) && Double.isFinite(bounds.minY) && Double.isFinite(bounds.minZ)
                && Double.isFinite(bounds.maxX) && Double.isFinite(bounds.maxY) && Double.isFinite(bounds.maxZ);
    }
}

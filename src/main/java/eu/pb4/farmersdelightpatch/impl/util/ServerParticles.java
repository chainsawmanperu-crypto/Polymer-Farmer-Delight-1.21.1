package eu.pb4.farmersdelightpatch.impl.util;

import net.minecraft.particle.ParticleEffect;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

/**
 * Farmer's Delight spawns its ambient particles with {@code Level#addParticle}, which only does something on the
 * client. This is the server side replacement: a particle packet sent to every nearby player.
 */
public final class ServerParticles {
    private ServerParticles() {
    }

    public static void spawn(World world, ParticleEffect effect, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
        if (world instanceof ServerWorld serverWorld) {
            // count = 0 makes the "delta" parameters the velocity of the single particle.
            serverWorld.spawnParticles(effect, x, y, z, 0, velocityX, velocityY, velocityZ, 1.0);
        }
    }
}

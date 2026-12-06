package eu.pb4.farmersdelightpatch.impl.util;

import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.explosion.Explosion;

import java.util.List;

/**
 * A vanilla client controls the movement of its own player, so a bounce can not be applied on the server: the client
 * has to be told to add velocity. The explosion packet is the one vanilla packet that <i>adds</i> a velocity to the
 * receiving player (the other one, entity velocity, replaces it and would also cancel the horizontal movement).
 * The explosion itself is placed far below the world and has an empty sound, so nothing is visible or audible.
 */
public final class BounceHelper {
    /**
     * Fraction of the speed that is kept when bouncing (same value as Farmer's Delight uses for living entities).
     */
    private static final double LIVING_BOUNCE_FACTOR = 0.6;

    private BounceHelper() {
    }

    /**
     * Speed (blocks / tick, downwards) a normal entity has after falling the given distance (gravity 0.08, drag 0.98).
     */
    public static double impactSpeed(float fallDistance) {
        double speed = 0;
        double distance = 0;
        for (int i = 0; i < 512 && distance < fallDistance; i++) {
            speed = (speed + 0.08) * 0.98;
            distance += speed;
        }
        return speed;
    }

    public static void bouncePlayer(ServerPlayerEntity player, float fallDistance) {
        double bounce = impactSpeed(fallDistance) * LIVING_BOUNCE_FACTOR;
        if (bounce < 0.05) {
            return;
        }

        player.networkHandler.sendPacket(new ExplosionS2CPacket(
                0, -99999, 0, 0f, List.of(),
                new Vec3d(0, bounce, 0),
                Explosion.DestructionType.KEEP,
                ParticleTypes.BUBBLE_POP, ParticleTypes.BUBBLE_POP,
                Registries.SOUND_EVENT.getEntry(SoundEvents.INTENTIONALLY_EMPTY)
        ));
    }
}

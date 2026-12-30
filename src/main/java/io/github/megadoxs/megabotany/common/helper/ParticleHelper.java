package io.github.megadoxs.megabotany.common.helper;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import vazkii.botania.client.fx.WispParticleData;
import vazkii.botania.common.helper.VecHelper;

import java.util.List;
import java.util.Random;

public class ParticleHelper {

    public static void spiralToEntity(Level level, double tick, BlockPos source, List<BlockPos> offsets, Entity entity, float r, float g, float b) {
        Vec3 pos = VecHelper.fromEntityCenter(entity).subtract(0, 0.2, 0);
        for (BlockPos arr : offsets) {
            Vec3 pylonPos = new Vec3(source.getX() + arr.getX(), source.getY() + arr.getY(), source.getZ() + arr.getZ());
            spiral(level, tick, pylonPos, pos, r, g, b);
        }
    }

    public static void spiralToBlock(Level level, double tick, BlockPos source, List<BlockPos> offsets, BlockPos towards, float r, float g, float b) {
        for (BlockPos offset : offsets) {
            BlockPos pylon = source.offset(offset);
            double time = (tick + new Random(pylon.hashCode()).nextInt(1000)) / 5;
            float radius = 0.75F + (float) Math.random() * 0.05F;
            double x = pylon.getX() + 0.5 + Math.cos(time) * radius;
            double y = pylon.getY() + 0.25;
            double z = pylon.getZ() + 0.5 + Math.sin(time) * radius;

            level.addParticle(WispParticleData.wisp(0.25F + (float) Math.random() * 0.1F, r, g, b, 1), x, y, z, 0, 0.075F + (float) Math.random() * 0.015F, 0);

            if (level.random.nextInt(3) == 0) {
                Vec3 movement = Vec3.atLowerCornerOf(towards).add(0.5, 0.125 + Math.random(), 0.5).subtract(x, y, z).normalize().scale(0.2);
                level.addParticle(WispParticleData.wisp(0.25F + (float) Math.random() * 0.1F, r, g, b), x, y, z, movement.x, movement.y, movement.z);
            }
        }
    }

    public static void spiral(Level level, double tick, Vec3 positon, Vec3 towards, float r, float g, float b) {
        tick /= 5;

        float rad = 0.75F + (float) Math.random() * 0.05F;
        double xp = positon.x + 0.5 + Math.cos(tick) * rad;
        double zp = positon.z + 0.5 + Math.sin(tick) * rad;

        Vec3 partPos = new Vec3(xp, positon.y, zp);
        Vec3 mot = null;
        if (towards != null)
            mot = towards.subtract(partPos).scale(0.04);

        float shade = 1F + (float) Math.random() * 0.5F;
        r = Math.min(1F, r * shade);
        g = Math.min(1F, g * shade);
        b = Math.min(1F, b * shade);

        WispParticleData data = WispParticleData.wisp(0.25F + (float) Math.random() * 0.1F, r, g, b, 1);
        level.addParticle(data, partPos.x, partPos.y, partPos.z, 0, -(-0.075F - (float) Math.random() * 0.015F), 0);
        if (towards != null) {
            WispParticleData data1 = WispParticleData.wisp(0.4F, r, g, b);
            level.addParticle(data1, partPos.x, partPos.y, partPos.z, (float) mot.x, (float) mot.y, (float) mot.z);
        }
    }

    public static void spirals(Level level, double tick, BlockPos source, List<BlockPos> offsets, float r, float g, float b) {
        for (BlockPos arr : offsets) {
            Vec3 pylonPos = new Vec3(source.getX() + arr.getX(), source.getY() + arr.getY(), source.getZ() + arr.getZ());
            spiral(level, tick, pylonPos, null, r, g, b);
        }
    }
}

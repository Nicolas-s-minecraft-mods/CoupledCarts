package io.github.nicolasgoyon.coupledcarts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nicolasgoyon.coupledcarts.rail.CartEnds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.joml.Matrix4f;

/**
 * Draws a chain between the two minecarts of each link that {@link ClientCartLinks} knows, as a leash: two crossed
 * strips with a small sag. The chain attaches at the ends of the minecarts that face each other (see
 * {@link CartEnds}), at the interpolated positions of the minecarts. The links of a minecart that the client does not
 * have are removed.
 */
public final class ChainRenderer {
    /** The height of the chain above the position of a minecart, in blocks: the middle of the end wall. */
    private static final double HEIGHT = 0.45;
    /** The largest sag at the middle of the chain, in blocks. */
    private static final float MAX_SAG = 0.12F;
    /** The sag for each block of length of the chain. A short chain has a small sag. */
    private static final float SAG_PER_BLOCK = 0.25F;
    /** The half width of a strip, in blocks. */
    private static final float HALF_WIDTH = 0.03F;
    /** The number of segments of a strip. */
    private static final int SEGMENTS = 16;
    /** The links are invisible farther than this distance from the camera, in blocks. */
    private static final double MAX_RENDER_DISTANCE = 96.0;

    private ChainRenderer() {
    }

    public static void onSubmitGeometry(SubmitCustomGeometryEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) {
            ClientCartLinks.clear();
            return;
        }
        float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 camera = event.getLevelRenderState().cameraRenderState.pos;
        PoseStack pose = event.getPoseStack();
        SubmitNodeCollector collector = event.getSubmitNodeCollector();
        ClientCartLinks.forEach((frontId, backId) -> {
            Entity front = level.getEntity(frontId);
            Entity back = level.getEntity(backId);
            if (!(front instanceof AbstractMinecart frontCart) || !(back instanceof AbstractMinecart backCart)
                    || front.isRemoved() || back.isRemoved()) {
                return false;
            }
            Vec3 frontPos = front.getPosition(partialTick);
            Vec3 backPos = back.getPosition(partialTick);
            Vec3 start = CartEnds.end(frontCart, frontPos, backPos).add(0.0, HEIGHT, 0.0);
            Vec3 end = CartEnds.end(backCart, backPos, frontPos).add(0.0, HEIGHT, 0.0);
            if (start.distanceToSqr(camera) < MAX_RENDER_DISTANCE * MAX_RENDER_DISTANCE) {
                submitChain(level, pose, collector, start.subtract(camera), end.subtract(start), start, end);
            }
            return true;
        });
    }

    private static void submitChain(ClientLevel level, PoseStack pose, SubmitNodeCollector collector, Vec3 origin,
                                    Vec3 span, Vec3 start, Vec3 end) {
        float dx = (float) span.x;
        float dy = (float) span.y;
        float dz = (float) span.z;
        float horizontal = Mth.sqrt(dx * dx + dz * dz);
        float sag = Math.min(MAX_SAG, SAG_PER_BLOCK * Mth.sqrt(dx * dx + dy * dy + dz * dz));
        // The side direction of the flat strip. A vertical chain uses the X axis.
        float sideX = horizontal > 1.0E-4F ? -dz / horizontal * HALF_WIDTH : HALF_WIDTH;
        float sideZ = horizontal > 1.0E-4F ? dx / horizontal * HALF_WIDTH : 0.0F;
        int startLight = LevelRenderer.getLightCoords(level, BlockPos.containing(start));
        int endLight = LevelRenderer.getLightCoords(level, BlockPos.containing(end));
        pose.pushPose();
        pose.translate(origin.x, origin.y, origin.z);
        // All the chains of a frame go in the same triangle strip.
        collector.submitCustomGeometry(pose, RenderTypes.leash(), (last, buffer) -> {
            Matrix4f matrix = last.pose();
            addStrip(buffer, matrix, dx, dy, dz, sag, sideX, 0.0F, sideZ, startLight, endLight);
            addStrip(buffer, matrix, dx, dy, dz, sag, 0.0F, HALF_WIDTH, 0.0F, startLight, endLight);
        });
        pose.popPose();
    }

    /**
     * Adds one strip. The first point and the last point are double: the triangles between two strips have no area.
     */
    private static void addStrip(VertexConsumer buffer, Matrix4f matrix, float dx, float dy, float dz, float sag,
                                 float offsetX, float offsetY, float offsetZ, int startLight, int endLight) {
        addPoint(buffer, matrix, dx, dy, dz, sag, 0, -offsetX, -offsetY, -offsetZ, startLight, endLight);
        for (int i = 0; i <= SEGMENTS; i++) {
            addPoint(buffer, matrix, dx, dy, dz, sag, i, -offsetX, -offsetY, -offsetZ, startLight, endLight);
            addPoint(buffer, matrix, dx, dy, dz, sag, i, offsetX, offsetY, offsetZ, startLight, endLight);
        }
        addPoint(buffer, matrix, dx, dy, dz, sag, SEGMENTS, offsetX, offsetY, offsetZ, startLight, endLight);
    }

    private static void addPoint(VertexConsumer buffer, Matrix4f matrix, float dx, float dy, float dz, float sag,
                                 int index, float offsetX, float offsetY, float offsetZ, int startLight, int endLight) {
        float f = (float) index / SEGMENTS;
        float x = dx * f;
        float y = dy * f - sag * 4.0F * f * (1.0F - f);
        float z = dz * f;
        int block = (int) Mth.lerp(f, LightCoordsUtil.block(startLight), LightCoordsUtil.block(endLight));
        int sky = (int) Mth.lerp(f, LightCoordsUtil.sky(startLight), LightCoordsUtil.sky(endLight));
        int light = LightCoordsUtil.pack(block, sky);
        // Light and dark links alternate, as the links of a chain.
        float shade = index % 2 == 0 ? 0.45F : 0.3F;
        buffer.addVertex(matrix, x + offsetX, y + offsetY, z + offsetZ).setColor(shade, shade, shade + 0.03F, 1.0F)
                .setLight(light);
    }
}

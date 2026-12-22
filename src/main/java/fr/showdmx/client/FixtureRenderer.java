package fr.showdmx.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import fr.showdmx.FixtureBlock;
import fr.showdmx.FixtureBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public class FixtureRenderer implements BlockEntityRenderer<FixtureBlockEntity> {
    private static final int[] COLORS = {0xFF2020, 0x20FF40, 0x2060FF, 0xFF20C0, 0xFFD020, 0xFFFFFF};

    public FixtureRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(FixtureBlockEntity be, float pt, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        int[] d = be.dmx;
        if (d[0] == 0 || be.getLevel() == null || !(be.getBlockState().getBlock() instanceof FixtureBlock block)) return;

        float time = (be.getLevel().getGameTime() % 24000) + pt;
        float t = time * d[4] * 0.04f;
        int index = be.getBlockPos().getX() + be.getBlockPos().getZ();
        if (d[2] == 1 && Math.floorMod((int) (time * d[4] / 10) - index, 4) != 0) return;
        if (d[2] == 2 && ((int) (time * d[4] / 3)) % 2 != 0) return;
        int color = d[2] == 3 ? Mth.hsvToRgb(Mth.frac(t * 0.15f + index * 0.1f), 1f, 1f)
                              : COLORS[Math.floorMod(d[1], COLORS.length)];
        int alpha = 30 * d[5];

        VertexConsumer vc = buffers.getBuffer(RenderType.lightning());
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(be.getBlockState().getValue(FixtureBlock.FACING).getRotation());

        switch (block.type) {
            case PAR -> beam(pose, vc, 8, 0.25f, 2.2f, color, alpha);
            case LYRE -> {
                float tiltX = 0, tiltZ = 0;
                if (d[3] == 1) { tiltX = Mth.cos(t) * 35; tiltZ = Mth.sin(t) * 35; }
                if (d[3] == 2) { tiltZ = Mth.sin(t) * 55; }
                if (d[3] == 3) { tiltZ = Mth.sin(t) * 45; tiltX = Mth.sin(t * 2) * 25; }
                pose.mulPose(Axis.XP.rotationDegrees(tiltX));
                pose.mulPose(Axis.ZP.rotationDegrees(tiltZ));
                beam(pose, vc, 18, 0.15f, 0.9f, color, Math.min(255, alpha + 40));
            }
            case DERBY -> {
                pose.mulPose(Axis.YP.rotation(t));
                for (int i = 0; i < 10; i++) {
                    pose.pushPose();
                    pose.mulPose(Axis.YP.rotationDegrees(i * 36));
                    pose.mulPose(Axis.ZP.rotationDegrees(i % 2 == 0 ? 22 : 42));
                    beam(pose, vc, 10, 0.04f, 0.3f, i % 2 == 0 ? color : COLORS[(d[1] + 2) % COLORS.length], alpha);
                    pose.popPose();
                }
            }
            case LASER -> {
                pose.mulPose(Axis.YP.rotationDegrees(d[3] == 1 ? t * 30 : 0));
                if (d[3] >= 2) pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(t) * 30));
                float spread = d[3] == 3 ? 6 + 5 * Mth.sin(t * 2) : 8;
                for (int i = -4; i <= 4; i++) {
                    pose.pushPose();
                    pose.mulPose(Axis.ZP.rotationDegrees(i * spread));
                    beam(pose, vc, 28, 0.015f, 0.015f, color, 230);
                    pose.popPose();
                }
            }
        }
        pose.popPose();
    }

    // Faisceau conique le long de +Y, qui s'estompe au bout
    private static void beam(PoseStack pose, VertexConsumer vc, float len, float r0, float r1, int color, int alpha) {
        Matrix4f m = pose.last().pose();
        int r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255;
        int sides = 8;
        for (int i = 0; i < sides; i++) {
            float a = Mth.TWO_PI * i / sides, n = Mth.TWO_PI * (i + 1) / sides;
            float[][] q = {
                {Mth.cos(a) * r0, 0.2f, Mth.sin(a) * r0, alpha},
                {Mth.cos(n) * r0, 0.2f, Mth.sin(n) * r0, alpha},
                {Mth.cos(n) * r1, len, Mth.sin(n) * r1, 0},
                {Mth.cos(a) * r1, len, Mth.sin(a) * r1, 0}};
            for (int k = 0; k < 4; k++) vertex(vc, m, q[k], r, g, b);
            for (int k = 3; k >= 0; k--) vertex(vc, m, q[k], r, g, b);
        }
    }
    private static void vertex(VertexConsumer vc, Matrix4f m, float[] v, int r, int g, int b) {
        vc.vertex(m, v[0], v[1], v[2]).color(r, g, b, (int) v[3]).endVertex();
    }

    @Override
    public boolean shouldRenderOffScreen(FixtureBlockEntity be) {
        return true;
    }
    @Override
    public int getViewDistance() {
        return 128;
    }
}

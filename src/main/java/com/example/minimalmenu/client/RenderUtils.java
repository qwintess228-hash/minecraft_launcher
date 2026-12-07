package com.example.minimalmenu.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldVertexBufferUploader;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.vector.Matrix4f;
import org.lwjgl.opengl.GL11;

public final class RenderUtils {

    private RenderUtils() {
    }

    public static void drawVerticalGradient(MatrixStack matrixStack, int width, int height, int topColor, int bottomColor) {
        float a1 = (topColor >> 24 & 255) / 255.0F;
        float r1 = (topColor >> 16 & 255) / 255.0F;
        float g1 = (topColor >> 8 & 255) / 255.0F;
        float b1 = (topColor & 255) / 255.0F;

        float a2 = (bottomColor >> 24 & 255) / 255.0F;
        float r2 = (bottomColor >> 16 & 255) / 255.0F;
        float g2 = (bottomColor >> 8 & 255) / 255.0F;
        float b2 = (bottomColor & 255) / 255.0F;

        RenderSystem.disableTexture();
        RenderSystem.enableBlend();
        RenderSystem.disableAlphaTest();
        RenderSystem.defaultBlendFunc();
        RenderSystem.shadeModel(GL11.GL_SMOOTH);

        Matrix4f matrix = matrixStack.last().pose();
        BufferBuilder buffer = Tessellator.getInstance().getBuilder();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        buffer.vertex(matrix, width, 0.0F, 0.0F).color(r1, g1, b1, a1).endVertex();
        buffer.vertex(matrix, 0.0F, 0.0F, 0.0F).color(r1, g1, b1, a1).endVertex();
        buffer.vertex(matrix, 0.0F, height, 0.0F).color(r2, g2, b2, a2).endVertex();
        buffer.vertex(matrix, width, height, 0.0F).color(r2, g2, b2, a2).endVertex();
        buffer.end();
        WorldVertexBufferUploader.end(buffer);

        RenderSystem.shadeModel(GL11.GL_FLAT);
        RenderSystem.disableBlend();
        RenderSystem.enableAlphaTest();
        RenderSystem.enableTexture();
    }

    public static void drawCircle(MatrixStack matrixStack, float centerX, float centerY, float radius, int color) {
        float a = (color >> 24 & 255) / 255.0F;
        float r = (color >> 16 & 255) / 255.0F;
        float g = (color >> 8 & 255) / 255.0F;
        float b = (color & 255) / 255.0F;

        RenderSystem.disableTexture();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        Matrix4f matrix = matrixStack.last().pose();
        BufferBuilder buffer = Tessellator.getInstance().getBuilder();
        buffer.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        buffer.vertex(matrix, centerX, centerY, 0.0F).color(r, g, b, a).endVertex();

        int segments = 64;
        for (int i = 0; i <= segments; i++) {
            double angle = (Math.PI * 2.0 * i) / segments;
            float x = centerX + (float) (Math.cos(angle) * radius);
            float y = centerY + (float) (Math.sin(angle) * radius);
            buffer.vertex(matrix, x, y, 0.0F).color(r, g, b, a).endVertex();
        }
        buffer.end();
        WorldVertexBufferUploader.end(buffer);

        RenderSystem.disableBlend();
        RenderSystem.enableTexture();
    }

    public static void drawRing(MatrixStack matrixStack, float centerX, float centerY, float innerRadius, float outerRadius, int color) {
        float a = (color >> 24 & 255) / 255.0F;
        float r = (color >> 16 & 255) / 255.0F;
        float g = (color >> 8 & 255) / 255.0F;
        float b = (color & 255) / 255.0F;

        RenderSystem.disableTexture();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        Matrix4f matrix = matrixStack.last().pose();
        BufferBuilder buffer = Tessellator.getInstance().getBuilder();
        buffer.begin(GL11.GL_TRIANGLE_STRIP, DefaultVertexFormats.POSITION_COLOR);

        int segments = 64;
        for (int i = 0; i <= segments; i++) {
            double angle = (Math.PI * 2.0 * i) / segments;
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);
            buffer.vertex(matrix, centerX + cos * outerRadius, centerY + sin * outerRadius, 0.0F).color(r, g, b, a).endVertex();
            buffer.vertex(matrix, centerX + cos * innerRadius, centerY + sin * innerRadius, 0.0F).color(r, g, b, a).endVertex();
        }
        buffer.end();
        WorldVertexBufferUploader.end(buffer);

        RenderSystem.disableBlend();
        RenderSystem.enableTexture();
    }

    public static void drawRect(MatrixStack matrixStack, float x1, float y1, float x2, float y2, int color) {
        float a = (color >> 24 & 255) / 255.0F;
        float r = (color >> 16 & 255) / 255.0F;
        float g = (color >> 8 & 255) / 255.0F;
        float b = (color & 255) / 255.0F;

        RenderSystem.disableTexture();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        Matrix4f matrix = matrixStack.last().pose();
        BufferBuilder buffer = Tessellator.getInstance().getBuilder();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        buffer.vertex(matrix, x2, y1, 0.0F).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, x1, y1, 0.0F).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, x1, y2, 0.0F).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, x2, y2, 0.0F).color(r, g, b, a).endVertex();
        buffer.end();
        WorldVertexBufferUploader.end(buffer);

        RenderSystem.disableBlend();
        RenderSystem.enableTexture();
    }

    public static void drawTriangle(MatrixStack matrixStack, float x1, float y1, float x2, float y2, float x3, float y3, int color) {
        float a = (color >> 24 & 255) / 255.0F;
        float r = (color >> 16 & 255) / 255.0F;
        float g = (color >> 8 & 255) / 255.0F;
        float b = (color & 255) / 255.0F;

        RenderSystem.disableTexture();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        Matrix4f matrix = matrixStack.last().pose();
        BufferBuilder buffer = Tessellator.getInstance().getBuilder();
        buffer.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
        buffer.vertex(matrix, x1, y1, 0.0F).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, x2, y2, 0.0F).color(r, g, b, a).endVertex();
        buffer.vertex(matrix, x3, y3, 0.0F).color(r, g, b, a).endVertex();
        buffer.end();
        WorldVertexBufferUploader.end(buffer);

        RenderSystem.disableBlend();
        RenderSystem.enableTexture();
    }
}

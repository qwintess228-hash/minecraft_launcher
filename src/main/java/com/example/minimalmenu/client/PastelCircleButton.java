package com.example.minimalmenu.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.ITextComponent;

public class PastelCircleButton extends Button {

    public enum IconType {
        SINGLEPLAYER,
        MULTIPLAYER,
        OPTIONS,
        QUIT
    }

    private final IconType iconType;
    private float hoverScale = 1.0F;
    private float labelAlpha = 0.0F;
    private long lastRenderNanos = System.nanoTime();

    public PastelCircleButton(int centerX, int centerY, int diameter, ITextComponent label, IconType iconType, IPressable onPress) {
        super(centerX - diameter / 2, centerY - diameter / 2, diameter, diameter, label, onPress);
        this.iconType = iconType;
    }

    @Override
    protected boolean clicked(double mouseX, double mouseY) {
        if (!this.active || !this.visible) {
            return false;
        }
        return isPointInsideCircle(mouseX, mouseY);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return this.active && this.visible && isPointInsideCircle(mouseX, mouseY);
    }

    private boolean isPointInsideCircle(double mouseX, double mouseY) {
        float cx = this.x + this.width / 2.0F;
        float cy = this.y + this.height / 2.0F;
        float radius = (this.width / 2.0F) * this.hoverScale;
        double dx = mouseX - cx;
        double dy = mouseY - cy;
        return (dx * dx + dy * dy) <= (radius * radius);
    }

    @Override
    public void renderButton(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        long now = System.nanoTime();
        float deltaSeconds = Math.min((now - lastRenderNanos) / 1_000_000_000.0F, 0.1F);
        lastRenderNanos = now;

        this.isHovered = isPointInsideCircle(mouseX, mouseY);

        float targetScale = this.isHovered ? 1.16F : 1.0F;
        float targetAlpha = this.isHovered ? 1.0F : 0.0F;
        float speed = 12.0F * deltaSeconds;

        this.hoverScale += (targetScale - this.hoverScale) * Math.min(speed, 1.0F);
        this.labelAlpha += (targetAlpha - this.labelAlpha) * Math.min(speed, 1.0F);

        float cx = this.x + this.width / 2.0F;
        float cy = this.y + this.height / 2.0F;
        float baseRadius = this.width / 2.0F;

        matrixStack.pushPose();
        matrixStack.translate(cx, cy, 0.0D);
        matrixStack.scale(this.hoverScale, this.hoverScale, 1.0F);

        // Мягкая тень под кнопкой
        RenderUtils.drawCircle(matrixStack, 0.0F, 2.5F, baseRadius, 0x331B2A40);

        // Пастельный круг кнопки (#A8C7FA)
        int fillColor = this.isHovered ? 0xFFBCD6FF : 0xFFA8C7FA;
        RenderUtils.drawCircle(matrixStack, 0.0F, 0.0F, baseRadius, fillColor);

        // Тонкий светлый контур
        RenderUtils.drawRing(matrixStack, 0.0F, 0.0F, baseRadius - 1.2F, baseRadius, 0x55FFFFFF);

        // Иконка через OpenGL
        drawIcon(matrixStack, fillColor);

        matrixStack.popPose();

        // Плавное появление подписи снизу при наведении
        if (this.labelAlpha > 0.04F) {
            FontRenderer font = Minecraft.getInstance().font;
            int alphaByte = Math.min(255, Math.max(8, (int) (this.labelAlpha * 255.0F)));
            int textColor = (alphaByte << 24) | 0x00F4F8FF;
            float labelY = cy + baseRadius * this.hoverScale + 8.0F;
            float textWidth = font.width(this.getMessage());
            font.drawShadow(matrixStack, this.getMessage(), cx - textWidth / 2.0F, labelY, textColor);
        }
    }

    private void drawIcon(MatrixStack matrixStack, int fillColor) {
        int iconColor = 0xFF1E3557;
        switch (this.iconType) {
            case SINGLEPLAYER:
                // Иконка Play (треугольник)
                RenderUtils.drawTriangle(
                        matrixStack,
                        -4.0F, -6.5F,
                        -4.0F, 6.5F,
                        7.0F, 0.0F,
                        iconColor
                );
                break;

            case MULTIPLAYER:
                // Два силуэта игроков
                RenderUtils.drawCircle(matrixStack, -3.5F, -3.0F, 2.6F, iconColor);
                RenderUtils.drawRect(matrixStack, -7.2F, 1.0F, 0.2F, 6.0F, iconColor);

                RenderUtils.drawCircle(matrixStack, 3.8F, -2.2F, 2.2F, iconColor);
                RenderUtils.drawRect(matrixStack, 1.0F, 1.4F, 6.8F, 6.0F, iconColor);
                break;

            case OPTIONS:
                // Шестеренка (кольцо + зубцы)
                RenderUtils.drawRing(matrixStack, 0.0F, 0.0F, 2.8F, 5.4F, iconColor);
                for (int i = 0; i < 8; i++) {
                    matrixStack.pushPose();
                    matrixStack.mulPose(net.minecraft.util.math.vector.Vector3f.ZP.rotationDegrees(i * 45.0F));
                    RenderUtils.drawRect(matrixStack, -1.1F, -7.2F, 1.1F, -4.8F, iconColor);
                    matrixStack.popPose();
                }
                break;

            case QUIT:
                // Иконка питания (разомкнутое кольцо + вертикальный штрих)
                RenderUtils.drawRing(matrixStack, 0.0F, 0.5F, 4.2F, 6.2F, iconColor);
                RenderUtils.drawRect(matrixStack, -2.5F, -6.5F, 2.5F, 0.0F, fillColor);
                RenderUtils.drawRect(matrixStack, -1.1F, -7.0F, 1.1F, 0.5F, iconColor);
                break;
        }
    }
}

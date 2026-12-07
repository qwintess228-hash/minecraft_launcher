package com.example.minimalmenu.mixin;

import com.example.minimalmenu.client.RenderUtils;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.WorldLoadProgressScreen;
import net.minecraft.util.text.ITextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldLoadProgressScreen.class)
public abstract class WorldLoadProgressScreenMixin extends Screen {

    protected WorldLoadProgressScreenMixin(ITextComponent title) {
        super(title);
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void minimalmenu$onRender(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        // Тот же мягкий пастельный градиент (#7A94B8 -> #4E6788) без карты чанков
        RenderUtils.drawVerticalGradient(matrixStack, this.width, this.height, 0xFF7A94B8, 0xFF4E6788);

        float centerX = this.width / 2.0F;
        float centerY = this.height / 2.0F - 10.0F;

        // Плавная пульсация круга
        double timeSec = System.nanoTime() / 1_000_000_000.0D;
        float pulse = (float) ((Math.sin(timeSec * 3.0D) + 1.0D) * 0.5D);

        float outerRadius = 18.0F + pulse * 10.0F;
        int outerAlpha = (int) ((1.0F - pulse) * 110.0F) + 25;
        int outerColor = (outerAlpha << 24) | 0x00A8C7FA;

        float innerRadius = 12.0F + pulse * 3.0F;

        RenderUtils.drawCircle(matrixStack, centerX, centerY, outerRadius, outerColor);
        RenderUtils.drawCircle(matrixStack, centerX, centerY, innerRadius, 0xFFA8C7FA);

        // Надпись "Загрузка мира..." по центру
        String loadingText = "Загрузка мира...";
        int textWidth = this.font.width(loadingText);
        this.font.draw(matrixStack, loadingText, centerX - textWidth / 2.0F, centerY + 34.0F, 0xFFF4F8FF);

        ci.cancel();
    }
}

package com.example.minimalmenu.mixin;

import com.example.minimalmenu.client.PastelCircleButton;
import com.example.minimalmenu.client.RenderUtils;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.client.gui.screen.MultiplayerScreen;
import net.minecraft.client.gui.screen.OptionsScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.WorldSelectionScreen;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Mixin(MainMenuScreen.class)
public abstract class MainMenuScreenMixin extends Screen {

    @Unique
    private static final Locale MINIMAL_RU_LOCALE = new Locale("ru", "RU");

    @Unique
    private static final DateTimeFormatter MINIMAL_TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    @Unique
    private static final DateTimeFormatter MINIMAL_DAY_FORMAT = DateTimeFormatter.ofPattern("EEEE", MINIMAL_RU_LOCALE);

    @Unique
    private static final DateTimeFormatter MINIMAL_DATE_FORMAT = DateTimeFormatter.ofPattern("d MMMM yyyy", MINIMAL_RU_LOCALE);

    protected MainMenuScreenMixin(ITextComponent title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void minimalmenu$onInit(CallbackInfo ci) {
        this.buttons.clear();
        this.children.clear();

        int buttonDiameter = 34;
        int spacing = 22;
        int count = 4;
        int totalWidth = count * buttonDiameter + (count - 1) * spacing;
        int startCenterX = (this.width - totalWidth) / 2 + buttonDiameter / 2;
        int centerY = this.height / 2 + 44;

        this.addButton(new PastelCircleButton(
                startCenterX,
                centerY,
                buttonDiameter,
                new TranslationTextComponent("menu.singleplayer"),
                PastelCircleButton.IconType.SINGLEPLAYER,
                btn -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new WorldSelectionScreen(this));
                    }
                }
        ));

        this.addButton(new PastelCircleButton(
                startCenterX + (buttonDiameter + spacing),
                centerY,
                buttonDiameter,
                new TranslationTextComponent("menu.multiplayer"),
                PastelCircleButton.IconType.MULTIPLAYER,
                btn -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new MultiplayerScreen(this));
                    }
                }
        ));

        this.addButton(new PastelCircleButton(
                startCenterX + (buttonDiameter + spacing) * 2,
                centerY,
                buttonDiameter,
                new TranslationTextComponent("menu.options"),
                PastelCircleButton.IconType.OPTIONS,
                btn -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options));
                    }
                }
        ));

        this.addButton(new PastelCircleButton(
                startCenterX + (buttonDiameter + spacing) * 3,
                centerY,
                buttonDiameter,
                new TranslationTextComponent("menu.quit"),
                PastelCircleButton.IconType.QUIT,
                btn -> {
                    if (this.minecraft != null) {
                        this.minecraft.stop();
                    }
                }
        ));
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void minimalmenu$onRender(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        // Плавный пастельный градиент #7A94B8 -> #4E6788
        RenderUtils.drawVerticalGradient(matrixStack, this.width, this.height, 0xFF7A94B8, 0xFF4E6788);

        // Виджет времени и даты по центру выше кнопок
        minimalmenu$renderClockWidget(matrixStack);

        // Отрисовка только наших 4 круглых кнопок
        for (Widget widget : this.buttons) {
            widget.render(matrixStack, mouseX, mouseY, partialTicks);
        }

        ci.cancel();
    }

    @Unique
    private void minimalmenu$renderClockWidget(MatrixStack matrixStack) {
        LocalDateTime now = LocalDateTime.now();
        String timeStr = now.format(MINIMAL_TIME_FORMAT);
        String dayStr = minimalmenu$capitalize(now.format(MINIMAL_DAY_FORMAT));
        String dateStr = now.format(MINIMAL_DATE_FORMAT);

        float centerX = this.width / 2.0F;
        float clockCenterY = this.height / 2.0F - 36.0F;

        // День недели сверху мелким текстом
        float dayWidth = this.font.width(dayStr);
        this.font.draw(matrixStack, dayStr, centerX - dayWidth / 2.0F, clockCenterY - 26.0F, 0xDCE8F8);

        // Крупный виджет времени (HH:mm), первая цифра #1A73E8, остальные белые
        float timeScale = 3.8F;
        String firstDigit = timeStr.substring(0, 1);
        String restDigits = timeStr.substring(1);

        int firstWidth = this.font.width(firstDigit);
        int restWidth = this.font.width(restDigits);
        float totalTimeWidth = (firstWidth + restWidth) * timeScale;

        matrixStack.pushPose();
        matrixStack.translate(centerX - totalTimeWidth / 2.0F, clockCenterY - 12.0F, 0.0D);
        matrixStack.scale(timeScale, timeScale, 1.0F);

        this.font.draw(matrixStack, firstDigit, 0.0F, 0.0F, 0xFF1A73E8);
        this.font.draw(matrixStack, restDigits, (float) firstWidth, 0.0F, 0xFFFFFFFF);
        matrixStack.popPose();

        // Дата снизу мелким текстом
        float dateWidth = this.font.width(dateStr);
        this.font.draw(matrixStack, dateStr, centerX - dateWidth / 2.0F, clockCenterY + 24.0F, 0xDCE8F8);
    }

    @Unique
    private static String minimalmenu$capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase(MINIMAL_RU_LOCALE) + text.substring(1);
    }
}

package dev.kryptz.client;

import dev.kryptz.client.ui.Keyframe;
import dev.kryptz.client.ui.UiTheme;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class KryptzScreen extends Screen {
    private static final int PANEL_WIDTH = 430;
    private static final int PANEL_HEIGHT = 270;

    private UiTheme theme = UiTheme.BLUISH_ORANGE;
    private final Keyframe entrance = new Keyframe(0.0, 1.0, 360);
    private Keyframe toggleAnimation = new Keyframe(0.0, 0.0, 1);
    private boolean settingsOpen;
    private boolean closing;
    private long closeStarted;

    public KryptzScreen() {
        super(Component.literal("Kryptz"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (closing && System.nanoTime() - closeStarted > 190_000_000L) {
            Minecraft.getInstance().setScreen(null);
            return;
        }

        double progress = closing
                ? Math.max(0.0, 1.0 - (double) (System.nanoTime() - closeStarted) / 190_000_000L)
                : entrance.value();
        double eased = 1.0 - Math.pow(1.0 - progress, 3.0);

        int x = (width - PANEL_WIDTH) / 2;
        int y = (height - PANEL_HEIGHT) / 2 + (int) ((1.0 - eased) * 18.0);
        int alpha = (int) (eased * 255.0);

        g.fill(0, 0, width, height, withAlpha(0xB9080D14, alpha));
        shadow(g, x - 5, y - 5, PANEL_WIDTH + 10, PANEL_HEIGHT + 10, withAlpha(0x442A5C7D, alpha));
        roundedPanel(g, x, y, PANEL_WIDTH, PANEL_HEIGHT, theme.background, alpha);

        g.fill(x, y, x + 5, y + PANEL_HEIGHT, withAlpha(theme.accent, alpha));
        g.fill(x + 5, y + 48, x + PANEL_WIDTH, y + 49, withAlpha(0xFF34465A, alpha));
        g.drawString(font, "Kryptz", x + 22, y + 17, withAlpha(theme.text, alpha), false);
        g.drawString(font, "CLIENT INTERFACE  /  1.0.0", x + 22, y + 32, withAlpha(0xFF8295AA, alpha), false);
        g.drawString(font, "RIGHT ALT", x + PANEL_WIDTH - 76, y + 22, withAlpha(0xFF8295AA, alpha), false);

        int sideX = x + 15;
        int sideY = y + 63;
        String[] sections = {"Overview", "Modules", "Appearance"};
        for (int i = 0; i < sections.length; i++) {
            int rowY = sideY + i * 34;
            boolean selected = i == 1;
            g.fill(sideX, rowY - 5, sideX + 112, rowY + 22,
                    withAlpha(selected ? theme.surface : theme.background, alpha));
            if (selected) g.fill(sideX, rowY - 5, sideX + 3, rowY + 22, withAlpha(theme.accent, alpha));
            g.drawString(font, sections[i], sideX + 12, rowY + 4,
                    withAlpha(selected ? theme.accentBright : 0xFF91A1B4, alpha), false);
        }

        int contentX = x + 146;
        int contentY = y + 64;
        g.drawString(font, settingsOpen ? "Highlighter settings" : "Modules",
                contentX, contentY, withAlpha(theme.text, alpha), false);

        if (!settingsOpen) {
            g.drawString(font, "Client-side utilities and quality-of-life modules.",
                    contentX, contentY + 15, withAlpha(0xFF8295AA, alpha), false);
            int cardY = contentY + 42;
            roundedPanel(g, contentX, cardY, 264, 67, theme.panel, alpha);
            g.drawString(font, "Highlighter", contentX + 13, cardY + 13, withAlpha(theme.text, alpha), false);
            g.drawString(font, "Highlight loaded player entities", contentX + 13, cardY + 31,
                    withAlpha(0xFF8295AA, alpha), false);
            drawToggle(g, contentX + 211, cardY + 22, KryptzClient.HIGHLIGHTER.isEnabled(), alpha);
            g.drawString(font, "SETTINGS  >", contentX + 13, cardY + 82,
                    withAlpha(theme.accentBright, alpha), false);

            roundedPanel(g, contentX, cardY + 105, 264, 48, theme.panel, alpha);
            g.drawString(font, "More modules", contentX + 13, cardY + 116, withAlpha(theme.text, alpha), false);
            g.drawString(font, "Your utility modules can be added here.", contentX + 13, cardY + 133,
                    withAlpha(0xFF8295AA, alpha), false);
        } else {
            g.drawString(font, "Choose the outline color used for player entities.",
                    contentX, contentY + 17, withAlpha(0xFF8295AA, alpha), false);
            roundedPanel(g, contentX, contentY + 43, 264, 100, theme.panel, alpha);
            g.drawString(font, "Highlight color", contentX + 13, contentY + 56, withAlpha(theme.text, alpha), false);
            ChatFormatting[] colors = {
                    ChatFormatting.AQUA, ChatFormatting.LIGHT_PURPLE, ChatFormatting.GOLD,
                    ChatFormatting.GREEN, ChatFormatting.WHITE
            };
            int[] swatches = {0xFF55FFFF, 0xFFFF55FF, 0xFFFFAA00, 0xFF55FF55, 0xFFFFFFFF};
            for (int i = 0; i < swatches.length; i++) {
                int sx = contentX + 14 + i * 38;
                g.fill(sx, contentY + 83, sx + 25, contentY + 108, withAlpha(swatches[i], alpha));
                if (KryptzClient.HIGHLIGHTER.getColor() == colors[i]) {
                    g.fill(sx - 2, contentY + 80, sx + 27, contentY + 82, withAlpha(theme.accentBright, alpha));
                    g.fill(sx - 2, contentY + 109, sx + 27, contentY + 111, withAlpha(theme.accentBright, alpha));
                }
            }
            g.drawString(font, "Click a swatch to cycle to the next color.",
                    contentX + 13, contentY + 122, withAlpha(0xFF8295AA, alpha), false);
            g.drawString(font, "<  BACK TO MODULES", contentX, contentY + 160,
                    withAlpha(theme.accentBright, alpha), false);
        }

        int footerY = y + PANEL_HEIGHT - 28;
        g.fill(x + 1, footerY, x + PANEL_WIDTH - 1, footerY + 1, withAlpha(0xFF34465A, alpha));
        g.drawString(font, "THEME", x + 20, footerY + 10, withAlpha(0xFF8295AA, alpha), false);
        drawSwatch(g, x + 75, footerY + 7, 13, 13, 0xFFF28B43, alpha);
        drawSwatch(g, x + 95, footerY + 7, 13, 13, 0xFF3D9B70, alpha);
        drawSwatch(g, x + 115, footerY + 7, 13, 13, 0xFF9AA2AE, alpha);
        g.drawString(font, theme.name().replace('_', ' '), x + 139, footerY + 10,
                withAlpha(theme.text, alpha), false);
        g.drawString(font, "ESC  CLOSE", x + PANEL_WIDTH - 78, footerY + 10,
                withAlpha(0xFF8295AA, alpha), false);
    }

    private void drawToggle(GuiGraphics g, int x, int y, boolean enabled, int alpha) {
        double visual = toggleAnimation.value();
        int track = enabled ? theme.accent : 0xFF465160;
        g.fill(x, y, x + 38, y + 20, withAlpha(track, alpha));
        int knob = enabled ? x + 20 : x + 2;
        g.fill(knob, y + 2, knob + 16, y + 18, withAlpha(0xFFFFFFFF, alpha));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) return super.mouseClicked(event, doubleClick);

        double mouseX = event.x();
        double mouseY = event.y();
        int x = (width - PANEL_WIDTH) / 2;
        int y = (height - PANEL_HEIGHT) / 2;
        int contentX = x + 146;
        int contentY = y + 64;
        int cardY = contentY + 42;

        if (!settingsOpen) {
            if (mouseX >= contentX + 205 && mouseX <= contentX + 258
                    && mouseY >= cardY + 16 && mouseY <= cardY + 48) {
                KryptzClient.HIGHLIGHTER.toggle();
                toggleAnimation = new Keyframe(0.0, 1.0, 190);
                return true;
            }
            if (mouseX >= contentX && mouseX <= contentX + 150
                    && mouseY >= cardY + 72 && mouseY <= cardY + 101) {
                settingsOpen = true;
                return true;
            }
        } else {
            if (mouseY >= contentY + 77 && mouseY <= contentY + 113
                    && mouseX >= contentX + 10 && mouseX <= contentX + 210) {
                int index = Math.max(0, Math.min(4, (int) ((mouseX - (contentX + 14)) / 38)));
                while (KryptzClient.HIGHLIGHTER.getColorIndex() != index) {
                    KryptzClient.HIGHLIGHTER.cycleColor();
                }
                return true;
            }
            if (mouseY >= contentY + 148 && mouseY <= contentY + 180
                    && mouseX >= contentX && mouseX <= contentX + 180) {
                settingsOpen = false;
                return true;
            }
        }

        int footerY = y + PANEL_HEIGHT - 28;
        if (mouseY >= footerY && mouseY <= footerY + 25) {
            if (mouseX >= x + 70 && mouseX < x + 90) theme = UiTheme.BLUISH_ORANGE;
            if (mouseX >= x + 90 && mouseX < x + 110) theme = UiTheme.FOREST_GREEN;
            if (mouseX >= x + 110 && mouseX <= x + 135) theme = UiTheme.GRAPHITE;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
            if (settingsOpen) {
                settingsOpen = false;
            } else {
                closing = true;
                closeStarted = System.nanoTime();
            }
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static void roundedPanel(GuiGraphics g, int x, int y, int w, int h, int color, int alpha) {
        g.fill(x + 4, y, x + w - 4, y + h, withAlpha(color, alpha));
        g.fill(x, y + 4, x + w, y + h - 4, withAlpha(color, alpha));
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, withAlpha(color, alpha));
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, withAlpha(0x18FFFFFF, alpha));
    }

    private static void shadow(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 4, y + 4, x + w - 4, y + h - 4, color);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, color);
    }

    private static void drawSwatch(GuiGraphics g, int x, int y, int w, int h, int color, int alpha) {
        g.fill(x, y, x + w, y + h, withAlpha(color, alpha));
    }

    private static int withAlpha(int color, int alpha) {
        int sourceAlpha = color >>> 24;
        int combined = sourceAlpha * alpha / 255;
        return (color & 0x00FFFFFF) | (combined << 24);
    }
}

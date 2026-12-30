package dev.kryptz.client;

import dev.kryptz.client.module.PlaceholderModule;
import dev.kryptz.client.ui.Keyframe;
import dev.kryptz.client.ui.UiTheme;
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

    private final PlaceholderModule placeholder = new PlaceholderModule();
    private UiTheme theme = UiTheme.BLUISH_ORANGE;
    private Keyframe entrance = new Keyframe(0.0, 1.0, 360);
    private Keyframe toggleAnimation = new Keyframe(0.0, 0.0, 1);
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
        g.drawString(font, "RIGHT SHIFT", x + PANEL_WIDTH - 91, y + 22, withAlpha(0xFF8295AA, alpha), false);

        int sideX = x + 15;
        int sideY = y + 63;
        String[] sections = {"Overview", "Modules", "Appearance"};
        for (int i = 0; i < sections.length; i++) {
            int rowY = sideY + i * 34;
            boolean selected = i == 1;
            g.fill(sideX, rowY - 5, sideX + 112, rowY + 22,
                    withAlpha(selected ? theme.surface : theme.background, alpha));
            if (selected) {
                g.fill(sideX, rowY - 5, sideX + 3, rowY + 22, withAlpha(theme.accent, alpha));
            }
            g.drawString(font, sections[i], sideX + 12, rowY + 4,
                    withAlpha(selected ? theme.accentBright : 0xFF91A1B4, alpha), false);
        }

        int contentX = x + 146;
        int contentY = y + 64;
        g.drawString(font, "Modules", contentX, contentY, withAlpha(theme.text, alpha), false);
        g.drawString(font, "A clean workspace for your client modules.", contentX, contentY + 15,
                withAlpha(0xFF8295AA, alpha), false);

        int cardY = contentY + 42;
        roundedPanel(g, contentX, cardY, 264, 67, theme.panel, alpha);
        g.drawString(font, "Placeholder", contentX + 13, cardY + 13, withAlpha(theme.text, alpha), false);
        g.drawString(font, "Example module / no gameplay effect", contentX + 13, cardY + 31,
                withAlpha(0xFF8295AA, alpha), false);

        double visual = toggleAnimation.value();
        int toggleX = contentX + 211;
        int toggleY = cardY + 22;
        int track = placeholder.isEnabled() ? theme.accent : 0xFF465160;
        g.fill(toggleX, toggleY, toggleX + 38, toggleY + 20, withAlpha(track, alpha));
        g.fill(toggleX + 2 + (int) (visual * 18), toggleY + 2,
                toggleX + 18 + (int) (visual * 18), toggleY + 18, withAlpha(0xFFFFFFFF, alpha));

        int graphY = cardY + 83;
        roundedPanel(g, contentX, graphY, 264, 77, theme.panel, alpha);
        g.drawString(font, "Animation curve", contentX + 13, graphY + 9, withAlpha(theme.text, alpha), false);
        int gx = contentX + 14;
        int gy = graphY + 58;
        int[] points = {0, 27, 38, 43, 49, 57, 66, 76, 89, 105, 125, 146, 166, 184, 199, 210, 222, 234};
        for (int i = 0; i < points.length - 1; i++) {
            int px1 = gx + i * 13;
            int px2 = gx + (i + 1) * 13;
            int py1 = gy - points[i] / 5;
            int py2 = gy - points[i + 1] / 5;
            line(g, px1, py1, px2, py2, withAlpha(theme.accentBright, alpha));
        }
        g.fill(gx, graphY + 27, gx + 236, graphY + 28, withAlpha(0xFF394656, alpha));

        int footerY = y + PANEL_HEIGHT - 28;
        g.fill(x + 1, footerY, x + PANEL_WIDTH - 1, footerY + 1, withAlpha(0xFF34465A, alpha));
        g.drawString(font, "THEME", x + 20, footerY + 10, withAlpha(0xFF8295AA, alpha), false);
        drawSwatch(g, x + 75, footerY + 7, 13, 13, 0xFFF28B43, alpha);
        drawSwatch(g, x + 95, footerY + 7, 13, 13, 0xFF3D9B70, alpha);
        drawSwatch(g, x + 115, footerY + 7, 13, 13, 0xFF9AA2AE, alpha);
        g.drawString(font, theme.name().replace('_', ' '), x + 139, footerY + 10,
                withAlpha(theme.text, alpha), false);
        g.drawString(font, "ESC  CLOSE", x + PANEL_WIDTH - 91, footerY + 10,
                withAlpha(0xFF8295AA, alpha), false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(event, doubleClick);
        }

        double mouseX = event.x();
        double mouseY = event.y();
        int x = (width - PANEL_WIDTH) / 2;
        int y = (height - PANEL_HEIGHT) / 2;
        int contentX = x + 146;
        int cardY = y + 64 + 42;

        if (mouseX >= contentX + 205 && mouseX <= contentX + 254
                && mouseY >= cardY + 16 && mouseY <= cardY + 47) {
            placeholder.toggle();
            toggleAnimation = new Keyframe(
                    placeholder.isEnabled() ? 0.0 : 1.0,
                    placeholder.isEnabled() ? 1.0 : 0.0,
                    190
            );
            return true;
        }

        int footerY = y + PANEL_HEIGHT - 28;
        if (mouseY >= footerY && mouseY <= footerY + 25) {
            if (mouseX >= x + 70 && mouseX < x + 90) {
                theme = UiTheme.BLUISH_ORANGE;
                return true;
            }
            if (mouseX >= x + 90 && mouseX < x + 110) {
                theme = UiTheme.FOREST_GREEN;
                return true;
            }
            if (mouseX >= x + 110 && mouseX <= x + 135) {
                theme = UiTheme.GRAPHITE;
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
            closing = true;
            closeStarted = System.nanoTime();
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

    private static void line(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        for (int i = 0; i <= steps; i++) {
            double t = steps == 0 ? 0.0 : (double) i / steps;
            int px = (int) Math.round(x1 + (x2 - x1) * t);
            int py = (int) Math.round(y1 + (y2 - y1) * t);
            g.fill(px, py, px + 2, py + 2, color);
        }
    }

    private static int withAlpha(int color, int alpha) {
        int sourceAlpha = color >>> 24;
        int combined = sourceAlpha * alpha / 255;
        return (color & 0x00FFFFFF) | (combined << 24);
    }
}

package com.eternalvisual.gui;

import com.eternalvisual.EternalVisualMod;
import com.eternalvisual.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class EternalVisualScreen extends Screen {
    private static final int WIN_W = 420;
    private static final int WIN_H = 280;
    private static final int TITLE_H = 24;
    private static final int TAB_W = 80;
    private static final int TAB_H = 24;
    private static final int CONTENT_X = TAB_W + 4;
    private static final int BG = 0xAA3A3A3A;
    private static final int BORDER = 0xFF666666;
    private static final int TAB_ACTIVE = 0xFF555555;
    private static final int TAB_INACTIVE = 0xFF333333;
    private static final int TAB_HOVER = 0xFF444444;
    private static final int TEXT_DIM = 0xFF999999;

    private final ModConfig config;
    private int wx, wy;
    private boolean dragging;
    private int dragOffX, dragOffY;
    private int selTab = 0;
    private boolean langExpanded = false;

    private static final String[] TABS = {
        "\u0412\u0438\u0437\u0443\u0430\u043b\u044b",
        "\u041c\u0438\u0440",
        "\u0427\u0430\u0441\u0442\u0438\u0446\u044b",
        "\u041a\u043b\u0438\u0435\u043d\u0442",
        "\u041f\u0440\u043e\u0447\u0435\u0435",
        "\u0418\u043d\u0442\u0435\u0440\u0444\u0435\u0439\u0441"
    };

    public EternalVisualScreen() {
        super(Component.literal("Eternal Visual"));
        this.config = EternalVisualMod.get().getConfig();
    }

    @Override
    protected void init() {
        wx = (width - WIN_W) / 2;
        wy = (height - WIN_H) / 2;
        rebuild();
    }

    private void rebuild() {
        clearWidgets();
        int x = wx + CONTENT_X + 6;
        int y = wy + TITLE_H + 6;
        int w = WIN_W - CONTENT_X - 12;

        if (selTab == 3) {
            addWidget(new ArrowButton(x, y, w, 20, (langExpanded ? "\u25bc" : "\u25b6") + " Language: " + config.language, btn -> {
                langExpanded = !langExpanded;
                rebuild();
            }));
            if (langExpanded) {
                y += 24;
                y = addLangButton(x, y, w, "English", "en_us");
                addLangButton(x, y, w, "\u0420\u0443\u0441\u0441\u043a\u0438\u0439", "ru_ru");
            }
            y += 28;
            addRenderableWidget(Button.builder(
                Component.literal("\u00a7e[\u2714] Fake Player"),
                btn -> Minecraft.getInstance().setScreen(new FakePlayerScreen())
            ).bounds(x + 20, y, w - 20, 20).build());
        } else {
            addRenderableWidget(Button.builder(Component.literal("\u00a77---"), btn -> {}
            ).bounds(x, y, w, 20).build());
        }
    }

    private int addLangButton(int x, int y, int w, String label, String lang) {
        boolean active = config.language.equals(lang);
        addRenderableWidget(Button.builder(
                Component.literal((active ? "\u00a7a\u2713 " : "  ") + label),
                btn -> { config.language = lang; config.save(); rebuild(); }
        ).bounds(x + 20, y, w - 20, 18).build());
        return y + 20;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        renderBackground(g, mx, my, delta);
        drawWindow(g, mx, my);
        super.render(g, mx, my, delta);
    }

    private void drawWindow(GuiGraphics g, int mx, int my) {
        fillRound(g, wx, wy, WIN_W, WIN_H, BG);
        fillRound(g, wx, wy, WIN_W, TITLE_H, 0xFF555555);
        g.drawCenteredString(font, "\u00a7lEternal Visual", wx + WIN_W / 2, wy + 7, 0xFFFFFFFF);
        g.fill(wx, wy + TITLE_H, wx + WIN_W, wy + TITLE_H + 1, BORDER);

        for (int i = 0; i < 6; i++) {
            int tx = wx + 2;
            int ty = wy + TITLE_H + 4 + i * (TAB_H + 2);
            boolean hover = mx >= tx && mx < tx + TAB_W && my >= ty && my < ty + TAB_H;
            int bg = i == selTab ? TAB_ACTIVE : (hover ? TAB_HOVER : TAB_INACTIVE);
            g.fill(tx, ty, tx + TAB_W, ty + TAB_H, bg);
            if (i == selTab) g.fill(tx + TAB_W - 2, ty, tx + TAB_W, ty + TAB_H, 0xFFAAAAAA);
            g.drawCenteredString(font, TABS[i], tx + TAB_W / 2, ty + 6, i == selTab ? 0xFFFFFF : TEXT_DIM);
        }

        g.fill(wx + TAB_W + 2, wy + TITLE_H + 2, wx + TAB_W + 3, wy + WIN_H - 2, BORDER);
    }

    private void fillRound(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + h, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (btn == 0) {
            if (my >= wy && my < wy + TITLE_H && mx >= wx && mx < wx + WIN_W) {
                dragging = true;
                dragOffX = (int) (mx - wx);
                dragOffY = (int) (my - wy);
                return true;
            }
            int tabsBaseY = wy + TITLE_H + 4;
            if (mx >= wx + 2 && mx < wx + 2 + TAB_W && my >= tabsBaseY && my < tabsBaseY + 6 * (TAB_H + 2)) {
                int idx = (int) ((my - tabsBaseY) / (TAB_H + 2));
                if (idx >= 0 && idx < 6) {
                    selTab = idx;
                    langExpanded = false;
                    rebuild();
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        if (btn == 0) dragging = false;
        return super.mouseReleased(mx, my, btn);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (dragging && btn == 0) {
            wx = (int) (mx - dragOffX);
            wy = (int) (my - dragOffY);
            rebuild();
            return true;
        }
        return super.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    static class ArrowButton extends AbstractWidget {
        private final java.util.function.Consumer<ArrowButton> onClick;

        public ArrowButton(int x, int y, int w, int h, String text, java.util.function.Consumer<ArrowButton> onClick) {
            super(x, y, w, h, Component.literal(text));
            this.onClick = onClick;
        }

        @Override
        public void renderWidget(GuiGraphics g, int mx, int my, float delta) {
            int bg = isHoveredOrFocused() ? 0xFF444444 : 0xFF333333;
            g.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), bg);
            g.drawCenteredString(Minecraft.getInstance().font, getMessage(), getX() + getWidth() / 2, getY() + 5, 0xFFE0E0E0);
        }

        @Override
        public void onClick(double mx, double my) {
            onClick.accept(this);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput e) {}
    }
}

package com.eternalvisual.gui;

import com.eternalvisual.entity.FakePlayerManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.phys.Vec3;

public class FakePlayerScreen extends Screen {
    private static final int W = 260;
    private static final int H = 200;
    private static final int BG = 0xAA3A3A3A;

    private int wx, wy;
    private boolean dragging;
    private int dragOffX, dragOffY;

    public FakePlayerScreen() {
        super(Component.literal("Fake Player"));
    }

    @Override
    protected void init() {
        wx = (width - W) / 2;
        wy = (height - H) / 2;
        rebuild();
    }

    private void rebuild() {
        clearWidgets();
        int x = wx + 10;
        int y = wy + 30;
        int bw = W - 20;

        LivingEntity fp = FakePlayerManager.getActive();
        boolean alive = fp != null && fp.isAlive();

        addRenderableWidget(Button.builder(
            Component.literal(alive ? "\u00a7c[D] Destroy" : "\u00a7a[S] Spawn"),
            btn -> {
                if (alive) {
                    FakePlayerManager.reset();
                } else {
                    spawnFakePlayer();
                }
                rebuild();
            }
        ).bounds(x, y, bw, 20).build());

        y += 26;
        addRenderableWidget(Button.builder(
            Component.literal("Health: " + (alive ? (int)fp.getHealth() + "/20" : "---")),
            btn -> {}
        ).bounds(x, y, bw, 20).build());

        y += 26;
        int half = (bw - 4) / 2;
        addRenderableWidget(Button.builder(
            Component.literal("\u00a7bTotems: " + FakePlayerManager.getTotems()),
            btn -> { FakePlayerManager.setTotems(FakePlayerManager.getTotems() + 1); rebuild(); }
        ).bounds(x, y, half, 20).build());

        addRenderableWidget(Button.builder(
            Component.literal(FakePlayerManager.isRegen() ? "\u00a7aRegen \u2714" : "\u00a77Regen \u2718"),
            btn -> { FakePlayerManager.setRegen(!FakePlayerManager.isRegen()); rebuild(); }
        ).bounds(x + half + 4, y, half, 20).build());

        y += 26;
        if (alive) {
            addRenderableWidget(Button.builder(
                Component.literal("\u00a76XP: " + FakePlayerManager.getFakeXp()),
                btn -> {}
            ).bounds(x, y, bw, 20).build());

            y += 26;
            addRenderableWidget(Button.builder(
                Component.literal("\u00a7cSet Health 1"),
                btn -> { fp.setHealth(1f); rebuild(); }
            ).bounds(x, y, half, 20).build());
            addRenderableWidget(Button.builder(
                Component.literal("\u00a7aSet Health 20"),
                btn -> { fp.setHealth(20f); rebuild(); }
            ).bounds(x + half + 4, y, half, 20).build());
        }
    }

    private void spawnFakePlayer() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        Vec3 pos = mc.player.position().add(mc.player.getLookAngle().scale(3));
        Zombie zombie = new Zombie(mc.level);
        zombie.setPos(pos.x, pos.y, pos.z);
        zombie.setYRot(mc.player.getYRot());
        zombie.setCustomName(Component.literal("Fake Player"));
        zombie.setCustomNameVisible(true);
        zombie.setHealth(20f);
        zombie.setPersistenceRequired();
        mc.level.addFreshEntity(zombie);
        FakePlayerManager.setActive(zombie);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        renderBackground(g, mx, my, delta);
        g.fill(wx + 2, wy, wx + W - 2, wy + H, BG);
        g.fill(wx, wy + 2, wx + W, wy + H - 2, BG);
        g.fill(wx, wy, wx + W, wy + 24, 0xFF555555);
        g.drawCenteredString(font, "\u00a7lFake Player", wx + W / 2, wy + 7, 0xFFFFFFFF);
        super.render(g, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (btn == 0 && my >= wy && my < wy + 24 && mx >= wx && mx < wx + W) {
            dragging = true;
            dragOffX = (int) (mx - wx);
            dragOffY = (int) (my - wy);
            return true;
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

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(new EternalVisualScreen());
    }
}

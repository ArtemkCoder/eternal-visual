package com.eternalvisual.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;

public class FakePlayerManager {
    private static LivingEntity activeFakePlayer;
    private static int totems = 3;
    private static boolean regen = true;
    private static int fakeXp = 0;
    private static int regenCounter = 0;

    public static LivingEntity getActive() { return activeFakePlayer; }
    public static void setActive(LivingEntity e) { activeFakePlayer = e; }

    public static int getTotems() { return totems; }
    public static void setTotems(int t) { totems = t; }
    public static boolean isRegen() { return regen; }
    public static void setRegen(boolean r) { regen = r; }
    public static int getFakeXp() { return fakeXp; }
    public static void setFakeXp(int x) { fakeXp = x; }

    public static void tick() {
        if (activeFakePlayer == null || !activeFakePlayer.isAlive()) {
            activeFakePlayer = null;
            return;
        }

        if (activeFakePlayer.isDeadOrDying() && totems > 0) {
            totems--;
            activeFakePlayer.setHealth(1f);
            fakeXp += 100;
            return;
        }

        if (regen) {
            regenCounter++;
            if (regenCounter >= 40 && activeFakePlayer.getHealth() < activeFakePlayer.getMaxHealth()) {
                activeFakePlayer.heal(1f);
                regenCounter = 0;
            }
        }
    }

    public static void reset() {
        if (activeFakePlayer != null) {
            activeFakePlayer.remove(net.minecraft.world.entity.Entity.RemovalReason.KILLED);
            activeFakePlayer = null;
        }
        totems = 3;
        regen = true;
        fakeXp = 0;
        regenCounter = 0;
    }
}

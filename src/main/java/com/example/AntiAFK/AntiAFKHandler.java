package com.example.AntiAFK;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

@Mod.EventBusSubscriber(modid = AntiAFK.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class AntiAFKHandler {

    private static final Random RANDOM = new Random();

    public static boolean isEnabled = false;

    private static int ticksUntilNextChaos = getRandomWaitTicks();
    private static int chaosTicksRemaining = 0;

    private static boolean chaosForward = false;
    private static boolean chaosBack = false;
    private static boolean chaosLeft = false;
    private static boolean chaosRight = false;
    private static boolean chaosJump = false;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        if (isEnabled) {
            mc.options.pauseOnLostFocus = false;
        }

        if (!isEnabled) {
            // Only clear keys if chaos was actively running
            if (chaosTicksRemaining > 0) {
                clearChaosKeys(mc);
                chaosTicksRemaining = 0;
            }
            return;
        }

        if (chaosTicksRemaining > 0) {
            if (mc.screen instanceof PauseScreen) {
                mc.setScreen(null);
            }

            mc.options.keyUp.setDown(chaosForward);
            mc.options.keyDown.setDown(chaosBack);
            mc.options.keyLeft.setDown(chaosLeft);
            mc.options.keyRight.setDown(chaosRight);
            mc.options.keyJump.setDown(chaosJump);
            chaosTicksRemaining--;

            if (chaosTicksRemaining == 0) {
                clearChaosKeys(mc);
                ticksUntilNextChaos = getRandomWaitTicks();
            }
        } else {
            ticksUntilNextChaos--;
            if (ticksUntilNextChaos <= 0) {
                if (mc.screen instanceof PauseScreen) {
                    mc.setScreen(null);
                }
                activateChaos(mc);
            }
        }
    }

    private static void activateChaos(Minecraft mc) {
        chaosForward = false;
        chaosBack = false;
        chaosLeft = false;
        chaosRight = false;
        chaosJump = false;

        int move1 = RANDOM.nextInt(5);
        int move2;
        do {
            move2 = RANDOM.nextInt(5);
        } while (move2 == move1 || isOpposite(move1, move2));

        applyMove(move1);
        applyMove(move2);

        // 1-3 seconds
        chaosTicksRemaining = (1 + RANDOM.nextInt(3)) * 20;
    }

    private static void applyMove(int move) {
        switch (move) {
            case 0 -> chaosForward = true;
            case 1 -> chaosBack = true;
            case 2 -> chaosLeft = true;
            case 3 -> chaosRight = true;
            case 4 -> chaosJump = true;
        }
    }

    private static boolean isOpposite(int a, int b) {
        return (a == 0 && b == 1) || (a == 1 && b == 0) ||
                (a == 2 && b == 3) || (a == 3 && b == 2);
    }

    private static void clearChaosKeys(Minecraft mc) {
        mc.options.keyUp.setDown(false);
        mc.options.keyDown.setDown(false);
        mc.options.keyLeft.setDown(false);
        mc.options.keyRight.setDown(false);
        mc.options.keyJump.setDown(false);
    }

    private static int getRandomWaitTicks() {
        // 5-10 seconds
        return (5 + RANDOM.nextInt(6)) * 20;
    }
}
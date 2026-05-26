package com.farmautomod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3;
import org.lwjgl.glfw.GLFW;

public class FarmAutoModClient implements ClientModInitializer {
    private static KeyBinding toggleOnKey;
    private static KeyBinding toggleOffKey;
    private static boolean enabled = false;
    private static int sequenceStep = 0; // 0=left,1=forward,2=right,3=forward
    private static int cyclesCompleted = 0;
    private static final int TARGET_CYCLES = 9;
    private static final double SPEED = 0.15; // movement per tick

    @Override
    public void onInitializeClient() {
        toggleOnKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.farmautomod.toggle_on", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UP, "category.farmautomod"));
        toggleOffKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.farmautomod.toggle_off", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_DOWN, "category.farmautomod"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // handle toggle keys
            while (toggleOnKey.wasPressed()) enabled = true;
            while (toggleOffKey.wasPressed()) enabled = false;

            if (client.player == null || client.world == null) return;

            boolean leftPressed = GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            if (!enabled || !leftPressed) return;

            try {
                PlayerEntity player = client.player;
                Vec3 before = player.getPos();
                double yawRad = Math.toRadians(player.getYaw());
                Vec3 dir;

                switch (sequenceStep) {
                    case 0: // left
                        dir = new Vec3(-Math.sin(yawRad - Math.PI / 2.0), 0, Math.cos(yawRad - Math.PI / 2.0));
                        break;
                    case 1: // forward
                        dir = new Vec3(-Math.sin(yawRad), 0, Math.cos(yawRad));
                        break;
                    case 2: // right
                        dir = new Vec3(-Math.sin(yawRad + Math.PI / 2.0), 0, Math.cos(yawRad + Math.PI / 2.0));
                        break;
                    default: // 3 forward
                        dir = new Vec3(-Math.sin(yawRad), 0, Math.cos(yawRad));
                        break;
                }

                player.move(MovementType.SELF, dir.multiply(SPEED));

                Vec3 after = player.getPos();
                double moved = after.distanceTo(before);
                if (moved < 1e-4) {
                    sequenceStep = (sequenceStep + 1) % 4;
                    if (sequenceStep == 0) {
                        cyclesCompleted++;
                        if (cyclesCompleted >= TARGET_CYCLES) {
                            if (client.getNetworkHandler() != null) {
                                client.getNetworkHandler().sendChatMessage("/warp garden");
                            }
                            cyclesCompleted = 0;
                        }
                    }
                }
            } catch (Throwable t) {
                // avoid crashing client on unexpected errors
            }
        });
    }
}

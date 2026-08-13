package hylexclient.modules;

import net.minecraft.client.Minecraft;

public class Freecam extends ClientModule {
    private boolean toggled = false;
    private float cameraYaw = 0.0F;
    private float cameraPitch = 0.0F;
    private float prevCameraYaw = 0.0F;
    private float prevCameraPitch = 0.0F;
    private float savedYaw = 0.0F;
    private float savedPitch = 0.0F;
    private double savedX = 0.0D;
    private double savedY = 0.0D;
    private double savedZ = 0.0D;
    private int previousPerspective = 0;

    @Override
    public String getName() {
        return "Freecam";
    }

    @Override
    public String getCategory() {
        return "Utility";
    }

    @Override
    public boolean isToggled() {
        return toggled;
    }

    @Override
    public void toggle() {
        toggled = !toggled;
        Minecraft mc = Minecraft.getMinecraft();

        if (toggled) {
            onEnable();
        } else {
            onDisable();
        }

        if (mc.thePlayer != null) {
            if (toggled) {
                savedYaw = mc.thePlayer.rotationYaw;
                savedPitch = mc.thePlayer.rotationPitch;
                savedX = mc.thePlayer.posX;
                savedY = mc.thePlayer.posY;
                savedZ = mc.thePlayer.posZ;
                cameraYaw = savedYaw;
                cameraPitch = savedPitch;
                prevCameraYaw = savedYaw;
                prevCameraPitch = savedPitch;
                previousPerspective = mc.gameSettings.thirdPersonView;
                mc.gameSettings.thirdPersonView = 1;
            } else {
                mc.thePlayer.rotationYaw = savedYaw;
                mc.thePlayer.rotationPitch = savedPitch;
                mc.thePlayer.rotationYawHead = savedYaw;
                mc.thePlayer.renderYawOffset = savedYaw;
                mc.gameSettings.thirdPersonView = previousPerspective;
            }
        }
    }

    @Override
    public void onEnable() {}

    @Override
    public void onDisable() {}

    public void onUpdate() {
        Minecraft mc = Minecraft.getMinecraft();
        if (toggled && mc.thePlayer != null) {
            mc.thePlayer.setPosition(savedX, savedY, savedZ);
            mc.thePlayer.rotationYaw = savedYaw;
            mc.thePlayer.rotationPitch = savedPitch;
            mc.thePlayer.rotationYawHead = savedYaw;
            mc.thePlayer.renderYawOffset = savedYaw;

            mc.thePlayer.prevRotationYaw = savedYaw;
            mc.thePlayer.prevRotationPitch = savedPitch;
            mc.thePlayer.prevRotationYawHead = savedYaw;
            mc.thePlayer.prevRenderYawOffset = savedYaw;
            mc.thePlayer.lastTickPosX = savedX;
            mc.thePlayer.lastTickPosY = savedY;
            mc.thePlayer.lastTickPosZ = savedZ;

            mc.thePlayer.motionX = 0.0D;
            mc.thePlayer.motionY = 0.0D;
            mc.thePlayer.motionZ = 0.0D;

            mc.thePlayer.movementInput.moveForward = 0.0F;
            mc.thePlayer.movementInput.moveStrafe = 0.0F;
            mc.thePlayer.movementInput.jump = false;
            mc.thePlayer.movementInput.sneak = false;
        }
    }

    public float getCameraYaw(float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!toggled) {
            return mc.thePlayer != null ? mc.thePlayer.rotationYaw : 0.0F;
        }
        return prevCameraYaw + (cameraYaw - prevCameraYaw) * partialTicks;
    }

    public float getCameraPitch(float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!toggled) {
            return mc.thePlayer != null ? mc.thePlayer.rotationPitch : 0.0F;
        }
        return prevCameraPitch + (cameraPitch - prevCameraPitch) * partialTicks;
    }

    public float getCameraYaw() {
        return getCameraYaw(1.0F);
    }

    public float getCameraPitch() {
        return getCameraPitch(1.0F);
    }
    public void updateLook(float deltaX, float deltaY) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!toggled)
            return;

        prevCameraYaw = cameraYaw;
        prevCameraPitch = cameraPitch;

        float f1 = mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
        float f2 = f1 * f1 * f1 * 8.0F;
        float f3 = deltaX * f2;
        float f4 = deltaY * f2;

        cameraYaw += f3 * 0.15F;
        cameraPitch -= f4 * 0.15F;

        if (cameraPitch > 90.0F)
            cameraPitch = 90.0F;
        if (cameraPitch < -90.0F)
            cameraPitch = -90.0F;
    }
}
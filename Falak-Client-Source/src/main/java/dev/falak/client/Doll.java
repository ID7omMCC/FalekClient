package dev.falak.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

/** Your skin as a rag doll: grab it, swing it, throw it. */
public final class Doll {
    private static final int HEAD = 0, RIGHT_ARM = 1, LEFT_ARM = 2, RIGHT_LEG = 3, LEFT_LEG = 4;

    private final Supplier<PlayerSkin> skin;
    private final float[] angle = new float[5];
    private final float[] spin = new float[5];

    private float x, y, vx, vy, tilt, tiltSpin;
    private float homeX, homeY, size, wall, grabX, grabY;
    private boolean held, placed;
    private long last = System.nanoTime();

    public Doll() {
        Minecraft mc = Minecraft.getInstance();
        skin = mc.getSkinManager().createLookup(mc.getGameProfile(), false);
    }

    /** Where the doll stands. Call from the screen's init. */
    public void place(float centerX, float centerY, float scale, float screenWidth) {
        homeX = centerX;
        homeY = centerY;
        size = scale;
        wall = screenWidth;
        if (!placed) {
            x = homeX;
            y = homeY;
            placed = true;
        }
    }

    public boolean grab(double mouseX, double mouseY) {
        if (Math.abs(mouseX - x) > 11 * size || Math.abs(mouseY - y) > 19 * size) return false;
        held = true;
        grabX = (float) mouseX - x;
        grabY = (float) mouseY - y;
        return true;
    }

    public void release() {
        held = false;
    }

    private void update(float dt, int mouseX, int mouseY) {
        float oldVx = vx, oldVy = vy;
        if (held) {
            float nx = mouseX - grabX, ny = mouseY - grabY;
            vx += ((nx - x) / dt - vx) * 0.5F;
            vy += ((ny - y) / dt - vy) * 0.5F;
            x = nx;
            y = ny;
        } else {
            vy += 900 * dt;
            x += vx * dt;
            y += vy * dt;
            if (y >= homeY) { // the floor
                y = homeY;
                vy = vy > 120 ? -vy * 0.4F : 0;
                vx += ((homeX - x) * 14 - vx * 5) * dt; // hop back home
            }
            float margin = 8 * size;
            if (x < margin || x > wall - margin) {
                x = Math.max(margin, Math.min(wall - margin, x));
                vx = -vx * 0.6F;
            }
            if (y < 16 * size) {
                y = 16 * size;
                vy = Math.abs(vy) * 0.4F;
            }
        }
        vx = clamp(vx, 1500);
        vy = clamp(vy, 1500);
        float ax = clamp((vx - oldVx) / dt, 6000);
        float ay = clamp((vy - oldVy) / dt, 6000);

        // grabbed by the legs it hangs upside down
        boolean upsideDown = held && grabY > 5 * size;
        float target = (upsideDown ? (float) Math.PI : 0) + (held ? -clamp(vx * 0.0012F, 0.8F) : clamp(vx * 0.002F, 1.2F));
        float turn = (float) Math.atan2(Math.sin(target - tilt), Math.cos(target - tilt));
        tiltSpin += (turn * 55 - tiltSpin * 6) * dt;
        tilt += tiltSpin * dt;

        Emotes.Pose p = Emotes.pose(Models.time());
        float[] rest = {p.headZ, p.rightArmZ + 0.08F, p.leftArmZ - 0.08F, p.rightLegZ + p.rightLegX * 0.4F,
                p.leftLegZ + p.leftLegX * 0.4F};
        boolean loose = held || y < homeY - 2;
        for (int i = 0; i < 5; i++) {
            // loose limbs point to the ground, standing limbs hold the pose
            float aim = loose && i != HEAD ? -(float) Math.atan2(Math.sin(tilt), Math.cos(tilt)) : rest[i];
            float stiffness = i == HEAD ? 140 : loose ? 45 : 110;
            float swing = (float) (ax * Math.cos(angle[i] + tilt) + ay * Math.sin(angle[i] + tilt));
            if (i == HEAD) swing = -swing * 0.4F; // the head pivots at its bottom
            spin[i] += ((aim - angle[i]) * stiffness - spin[i] * (loose ? 4 : 12) + swing / (14 * size)) * dt;
            spin[i] = clamp(spin[i], 25);
            angle[i] += spin[i] * dt;
            float limit = i == HEAD ? 0.7F : 3.1F;
            if (Math.abs(angle[i]) > limit) {
                angle[i] = clamp(angle[i], limit);
                spin[i] *= -0.3F;
            }
        }
    }

    private static float clamp(float value, float limit) {
        return Math.max(-limit, Math.min(limit, value));
    }

    public void render(GuiGraphics g, int mouseX, int mouseY) {
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1.0e9F, 0.05F);
        last = now;
        int steps = 4;
        if (dt > 0) {
            for (int i = 0; i < steps; i++) update(dt / steps, mouseX, mouseY);
        }

        PlayerSkin look = skin.get();
        Identifier texture = look.body().texturePath();
        int arm = look.model() == PlayerModelType.SLIM ? 3 : 4;

        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().rotate(tilt);
        g.pose().scale(size, size);

        cosmetics(g, false, false); // wings and backpack, behind
        if (Config.on("cape")) {
            g.blit(RenderPipelines.GUI_TEXTURED, FalakClient.id("textures/cosmetic/cape.png"),
                    -5, -6, 1, 1, 10, 16, 64, 32);
        }

        // your right side is on the left of the screen
        part(g, texture, -2, 6, angle[RIGHT_LEG], -2, 0, 4, 12, 4, 20, 4, 36);
        part(g, texture, 2, 6, angle[LEFT_LEG], -2, 0, 4, 12, 20, 52, 4, 52);
        part(g, texture, 0, 0, 0, -4, -6, 8, 12, 20, 20, 20, 36);
        part(g, texture, -4, -5, angle[RIGHT_ARM], -arm, -1, arm, 12, 44, 20, 44, 36);
        part(g, texture, 4, -5, angle[LEFT_ARM], 0, -1, arm, 12, 36, 52, 52, 52);
        part(g, texture, 0, -6, angle[HEAD], -4, -8, 8, 8, 8, 8, 40, 8);

        cosmetics(g, true, false);
        cosmetics(g, false, true); // orbit stars, in front
        g.pose().popMatrix();
    }

    private static void part(GuiGraphics g, Identifier texture, float pivotX, float pivotY, float turn,
                             int left, int top, int width, int height, int u, int v, int outerU, int outerV) {
        g.pose().pushMatrix();
        g.pose().translate(pivotX, pivotY);
        g.pose().rotate(turn);
        g.blit(RenderPipelines.GUI_TEXTURED, texture, left, top, u, v, width, height, 64, 64);
        g.blit(RenderPipelines.GUI_TEXTURED, texture, left, top, outerU, outerV, width, height, 64, 64);
        g.pose().popMatrix();
    }

    /** Front view of the 3D cosmetics. */
    private void cosmetics(GuiGraphics g, boolean onHead, boolean front) {
        List<Models.Box> boxes = new ArrayList<>();
        for (Models.Cosmetic cosmetic : Models.ALL) {
            boolean isFront = cosmetic.key().equals("stars");
            if (Config.on(cosmetic.key()) && cosmetic.onHead() == onHead && isFront == front) {
                boxes.addAll(Models.boxes(cosmetic.key(), Models.time()));
            }
        }
        if (boxes.isEmpty()) return;
        boxes.sort(Comparator.comparingDouble((Models.Box b) -> b.z1()).reversed());

        g.pose().pushMatrix();
        g.pose().translate(0, -6); // neck and shoulders
        if (onHead) g.pose().rotate(angle[HEAD]);
        g.pose().scale(0.25F, 0.25F);
        for (Models.Box b : boxes) {
            g.fill(Math.round(b.x1() * 4), Math.round(b.y1() * 4),
                    Math.round(b.x2() * 4), Math.round(b.y2() * 4), b.color());
        }
        g.pose().popMatrix();
    }
}

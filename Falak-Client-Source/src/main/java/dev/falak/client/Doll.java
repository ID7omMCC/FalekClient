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
import org.joml.Matrix3x2f;

/**
 * Your skin as a 3D rag doll. Grab it and drop it anywhere: it falls to the floor,
 * lies there, and walks back home 3 seconds after you let go.
 * Every face of every box is drawn as a slanted 2D picture, which gives true 3D in a menu.
 */
public final class Doll {
    private static final int HEAD = 0, RIGHT_ARM = 1, LEFT_ARM = 2, RIGHT_LEG = 3, LEFT_LEG = 4;
    private static final float DOWN_TIME = 3.0F, RETURN_TIME = 0.6F;

    private enum State { HOME, HELD, DOWN, RETURNING }

    /** One visible box side, already turned into screen space. */
    private record Face(Matrix3x2f matrix, float depth, Identifier texture, int u, int v, int w, int h,
                        int texW, int texH, int color) {}

    private final Supplier<PlayerSkin> skin;
    private final float[] angle = new float[5];
    private final float[] spin = new float[5];
    private final List<Face> faces = new ArrayList<>();

    private State state = State.HOME;
    private float x, y, vx, vy, tilt, tiltSpin, yaw;
    private float lift, dance, lean, headTurn;
    private float homeX, homeY, size, wall, floor, grabX, grabY, timer, fromX, fromY, fromTilt;
    private boolean placed;
    private long last = System.nanoTime();

    public Doll() {
        Minecraft mc = Minecraft.getInstance();
        skin = mc.getSkinManager().createLookup(mc.getGameProfile(), false);
    }

    /** Where the doll stands. Call from the screen's init. */
    public void place(float centerX, float centerY, float scale, float screenWidth, float screenHeight) {
        homeX = centerX;
        homeY = centerY;
        size = scale;
        wall = screenWidth;
        floor = screenHeight - 2;
        if (!placed || state == State.HOME) {
            x = homeX;
            y = homeY;
            placed = true;
        }
    }

    public boolean grab(double mouseX, double mouseY) {
        if (Math.hypot(mouseX - x, mouseY - y) > 17 * size) return false;
        state = State.HELD;
        grabX = (float) mouseX - x;
        grabY = (float) mouseY - y;
        return true;
    }

    public void release() {
        if (state == State.HELD) {
            state = State.DOWN;
            timer = 0;
        }
    }

    /** How far the turned body reaches below its centre, in skin pixels. */
    private float reach() {
        float s = (float) Math.sin(tilt), c = (float) Math.cos(tilt);
        float lowest = 0;
        for (float cx : new float[] {-12, 12}) {
            for (float cy : new float[] {-14, 18}) {
                lowest = Math.max(lowest, cx * s + cy * c);
            }
        }
        return lowest;
    }

    private void update(float dt, int mouseX, int mouseY) {
        float oldVx = vx, oldVy = vy;
        boolean onFloor = false;

        if (state == State.HELD) {
            float nx = mouseX - grabX, ny = mouseY - grabY;
            vx += ((nx - x) / dt - vx) * 0.5F;
            vy += ((ny - y) / dt - vy) * 0.5F;
            x = nx;
            y = ny;
        } else if (state == State.DOWN) {
            timer += dt;
            vy += 900 * dt;
            x += vx * dt;
            y += vy * dt;
            float ground = floor - reach() * size;
            if (y >= ground) {
                y = ground;
                onFloor = true;
                vy = vy > 120 ? -vy * 0.3F : 0;
                vx *= (float) Math.pow(0.05, dt); // friction
            }
            float margin = 8 * size;
            if (x < margin || x > wall - margin) {
                x = Math.max(margin, Math.min(wall - margin, x));
                vx = -vx * 0.6F;
            }
            if (timer >= DOWN_TIME) {
                state = State.RETURNING;
                timer = 0;
                fromX = x;
                fromY = y;
                fromTilt = (float) Math.atan2(Math.sin(tilt), Math.cos(tilt));
            }
        } else if (state == State.RETURNING) {
            timer += dt;
            float t = Math.min(timer / RETURN_TIME, 1);
            float ease = t * t * (3 - 2 * t);
            x = fromX + (homeX - fromX) * ease;
            y = fromY + (homeY - fromY) * ease - (float) Math.sin(t * Math.PI) * 30; // a little hop
            tilt = fromTilt * (1 - ease);
            tiltSpin = 0;
            vx = 0;
            vy = 0;
            if (t >= 1) state = State.HOME;
        } else {
            x = homeX;
            y = homeY;
            vx = 0;
            vy = 0;
        }
        vx = clamp(vx, 1500);
        vy = clamp(vy, 1500);
        float ax = clamp((vx - oldVx) / dt, 6000);
        float ay = clamp((vy - oldVy) / dt, 6000);

        if (state != State.RETURNING) {
            float target = 0;
            if (state == State.HELD) {
                // grabbed by the legs it hangs upside down
                target = (grabY > 5 * size ? (float) Math.PI : 0) - clamp(vx * 0.0012F, 0.8F);
            } else if (state == State.DOWN) {
                if (onFloor) {
                    float side = Math.abs(tilt) > 0.05F ? Math.signum(tilt) : (homeX > x ? -1 : 1);
                    target = side * (float) Math.PI / 2; // tip over and lie down
                } else {
                    target = tilt + clamp(vx * 0.004F, 1.5F); // tumble while falling
                }
            }
            float turn = (float) Math.atan2(Math.sin(target - tilt), Math.cos(target - tilt));
            tiltSpin += (turn * 55 - tiltSpin * 7) * dt;
            tilt += tiltSpin * dt;
        }

        EmoteAnim.Pose p = Emotes.pose(Models.time());
        float[] rest = {p.headZ, p.rightArmZ + 0.08F, p.leftArmZ - 0.08F, p.rightLegZ, p.leftLegZ};
        boolean loose = state == State.HELD || state == State.DOWN;
        for (int i = 0; i < 5; i++) {
            float aim = rest[i];
            if (loose && i != HEAD) {
                // hanging limbs point down, limbs on the floor sprawl out
                float spread = (i == RIGHT_ARM || i == RIGHT_LEG) ? 0.5F : -0.5F;
                aim = onFloor ? spread : -(float) Math.atan2(Math.sin(tilt), Math.cos(tilt));
            }
            float stiffness = loose ? (i == HEAD ? 140 : 45) : 500;
            float swing = (float) (ax * Math.cos(angle[i] + tilt) + ay * Math.sin(angle[i] + tilt));
            if (i == HEAD) swing = -swing * 0.4F; // the head pivots at its bottom
            spin[i] += ((aim - angle[i]) * stiffness - spin[i] * (loose ? 4 : 38) + swing / (14 * size)) * dt;
            spin[i] = clamp(spin[i], 25);
            angle[i] += spin[i] * dt;
            float limit = i == HEAD ? 0.7F : 3.1F;
            if (Math.abs(angle[i]) > limit) {
                angle[i] = clamp(angle[i], limit);
                spin[i] *= -0.3F;
            }
        }

        float wantedYaw = state == State.HELD ? clamp(vx * 0.003F, 1.4F)
                : (float) Math.sin(Models.time() * 0.8F) * 0.55F;
        if (Emotes.current() != Emotes.Emote.NONE) wantedYaw *= 0.4F;
        yaw += (wantedYaw - yaw) * Math.min(1, 6 * dt);
    }

    private static float clamp(float value, float limit) {
        return Math.max(-limit, Math.min(limit, value));
    }

    public void render(GuiGraphics g, int mouseX, int mouseY) {
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1.0e9F, 0.05F);
        last = now;
        if (dt > 0) {
            for (int i = 0; i < 4; i++) update(dt / 4, mouseX, mouseY);
        }

        PlayerSkin look = skin.get();
        Identifier texture = look.body().texturePath();
        int arm = look.model() == PlayerModelType.SLIM ? 3 : 4;
        EmoteAnim.Pose p = Emotes.pose(Models.time());
        boolean standing = state == State.HOME;
        lift = standing ? p.lift : 0;
        dance = standing ? p.spin : 0;
        lean = standing ? p.lean : 0;
        boolean party = Emotes.current() != Emotes.Emote.NONE;
        faces.clear();

        // your right side is on the left of the screen
        limb(texture, -4, -5, p.rightArmX, angle[RIGHT_ARM], -arm, -1, -2, arm, 12, 4, 40, 16, 40, 32);
        limb(texture, 4, -5, p.leftArmX, angle[LEFT_ARM], 0, -1, -2, arm, 12, 4, 32, 48, 48, 48);
        limb(texture, -2, 6, p.rightLegX, angle[RIGHT_LEG], -2, 0, -2, 4, 12, 4, 0, 16, 0, 32);
        limb(texture, 2, 6, p.leftLegX, angle[LEFT_LEG], -2, 0, -2, 4, 12, 4, 16, 48, 0, 48);
        limb(texture, 0, 0, 0, 0, -4, -6, -2, 8, 12, 4, 16, 16, 16, 32);
        headTurn = p.headY;
        limb(texture, 0, -6, p.headX, angle[HEAD], -4, -8, -4, 8, 8, 8, 0, 0, 32, 0);
        headTurn = 0;

        if (Config.on("cape")) cape();
        for (Models.Cosmetic cosmetic : Models.ALL) {
            if (!Config.on(cosmetic.key())) continue;
            float turnX = cosmetic.onHead() ? p.headX : 0;
            float turnZ = cosmetic.onHead() ? angle[HEAD] : 0;
            headTurn = cosmetic.onHead() ? p.headY : 0;
            for (Models.Box b : Models.boxes(cosmetic.key(), Models.time(), party)) {
                solid(0, -6, turnX, turnZ, b);
            }
        }
        headTurn = 0;

        faces.sort(Comparator.comparingDouble((Face f) -> f.depth()).reversed());
        for (Face f : faces) {
            g.pose().pushMatrix();
            g.pose().mul(f.matrix());
            if (f.texture() == null) {
                g.fill(0, 0, f.w(), f.h(), f.color());
            } else {
                g.blit(RenderPipelines.GUI_TEXTURED, f.texture(), 0, 0, f.u(), f.v(), f.w(), f.h(),
                        f.texW(), f.texH(), f.color());
            }
            g.pose().popMatrix();
        }
    }

    /** One body part: the skin box plus its slightly bigger outer layer. */
    private void limb(Identifier texture, float pivotX, float pivotY, float turnX, float turnZ,
                      float left, float top, float front, int w, int h, int d,
                      int u, int v, int outerU, int outerV) {
        textured(texture, pivotX, pivotY, turnX, turnZ, left, top, front, w, h, d, u, v, 0, 0);
        textured(texture, pivotX, pivotY, turnX, turnZ, left, top, front, w, h, d, outerU, outerV, 0.3F, 0.05F);
    }

    private void textured(Identifier tex, float px, float py, float rx, float rz, float left, float top,
                          float front, int w, int h, int d, int u, int v, float grow, float bias) {
        float x0 = left - grow, y0 = top - grow, z0 = front - grow;
        float x1 = left + w + grow, y1 = top + h + grow, z1 = front + d + grow;
        float depth = turn(px, py, rx, rz, (x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2)[2] - bias;
        float[][][] sides = sides(x0, y0, z0, x1, y1, z1);
        int[][] uv = {
                {u + d, v + d, w, h},         // front
                {u + d + w + d, v + d, w, h}, // back
                {u, v + d, d, h},             // your right side
                {u + d + w, v + d, d, h},     // your left side
                {u + d, v, w, d},             // top
                {u + d + w, v, w, d}          // bottom
        };
        int[] shade = {0xFFFFFFFF, 0xFFCCCCCC, 0xFFBBBBBB, 0xFFBBBBBB, 0xFFFFFFFF, 0xFF999999};
        for (int i = 0; i < 6; i++) {
            face(px, py, rx, rz, sides[i], depth, tex, uv[i][0], uv[i][1], uv[i][2], uv[i][3], 64, 64, shade[i]);
        }
    }

    private void solid(float px, float py, float rx, float rz, Models.Box b) {
        float depth = turn(px, py, rx, rz, (b.x1() + b.x2()) / 2, (b.y1() + b.y2()) / 2,
                (b.z1() + b.z2()) / 2)[2] - 0.1F;
        float[][][] sides = sides(b.x1(), b.y1(), b.z1(), b.x2(), b.y2(), b.z2());
        float[] light = {1.0F, 0.8F, 0.72F, 0.72F, 1.0F, 0.6F};
        for (int i = 0; i < 6; i++) {
            float k = b.glow() ? 1 : light[i];
            int c = b.color();
            int color = 0xFF000000 | ((int) (((c >> 16) & 255) * k) << 16)
                    | ((int) (((c >> 8) & 255) * k) << 8) | (int) ((c & 255) * k);
            face(px, py, rx, rz, sides[i], depth, null, 0, 0, 16, 16, 16, 16, color);
        }
    }

    private void cape() {
        Identifier tex = FalakClient.id("textures/cosmetic/cape.png");
        float[][][] sides = sides(-5, -6, 2.4F, 5, 10, 3.0F);
        float depth = turn(0, 0, 0, 0, 0, 2, 2.7F)[2];
        face(0, 0, 0, 0, sides[0], depth, tex, 12, 1, 10, 16, 64, 32, 0xFFBBBBBB);
        face(0, 0, 0, 0, sides[1], depth, tex, 1, 1, 10, 16, 64, 32, 0xFFFFFFFF);
    }

    /** For each side: its top-left, top-right and bottom-left corner as seen from outside. */
    private static float[][][] sides(float x0, float y0, float z0, float x1, float y1, float z1) {
        return new float[][][] {
                {{x0, y0, z0}, {x1, y0, z0}, {x0, y1, z0}},
                {{x1, y0, z1}, {x0, y0, z1}, {x1, y1, z1}},
                {{x0, y0, z1}, {x0, y0, z0}, {x0, y1, z1}},
                {{x1, y0, z0}, {x1, y0, z1}, {x1, y1, z0}},
                {{x0, y0, z1}, {x1, y0, z1}, {x0, y0, z0}},
                {{x0, y1, z0}, {x1, y1, z0}, {x0, y1, z1}}
        };
    }

    /** Limb swing, then body turn, then the fall angle. Returns x, y and depth. */
    private float[] turn(float pivotX, float pivotY, float rx, float rz, float px, float py, float pz) {
        // turn the head left or right
        float cos = (float) Math.cos(headTurn), sin = (float) Math.sin(headTurn);
        float hx = px * cos - pz * sin;
        pz = px * sin + pz * cos;
        px = hx;
        // swing the limb forward or back
        cos = (float) Math.cos(rx);
        sin = (float) Math.sin(rx);
        float y1 = py * cos - pz * sin;
        float z1 = py * sin + pz * cos;
        // swing it sideways
        cos = (float) Math.cos(rz);
        sin = (float) Math.sin(rz);
        float x2 = px * cos - y1 * sin + pivotX;
        float y2 = px * sin + y1 * cos + pivotY;
        // turn the whole body around
        y2 -= lift;
        cos = (float) Math.cos(yaw + dance);
        sin = (float) Math.sin(yaw + dance);
        float x3 = x2 * cos + z1 * sin;
        float z3 = -x2 * sin + z1 * cos;
        // look down on it a little
        cos = (float) Math.cos(0.18F);
        sin = (float) Math.sin(0.18F);
        float y4 = y2 * cos - z3 * sin;
        float z4 = y2 * sin + z3 * cos;
        // tip it over
        cos = (float) Math.cos(tilt + lean);
        sin = (float) Math.sin(tilt + lean);
        return new float[] {x3 * cos - y4 * sin, x3 * sin + y4 * cos, z4};
    }

    private void face(float px, float py, float rx, float rz, float[][] corners, float depth, Identifier tex,
                      int u, int v, int w, int h, int texW, int texH, int color) {
        float[] a = turn(px, py, rx, rz, corners[0][0], corners[0][1], corners[0][2]);
        float[] b = turn(px, py, rx, rz, corners[1][0], corners[1][1], corners[1][2]);
        float[] c = turn(px, py, rx, rz, corners[2][0], corners[2][1], corners[2][2]);
        float ax = (b[0] - a[0]) * size / w, ay = (b[1] - a[1]) * size / w;
        float bx = (c[0] - a[0]) * size / h, by = (c[1] - a[1]) * size / h;
        if (ax * by - ay * bx <= 0.0001F) return; // facing away
        Matrix3x2f matrix = new Matrix3x2f(ax, ay, bx, by, x + a[0] * size, y + a[1] * size);
        faces.add(new Face(matrix, depth, tex, u, v, w, h, texW, texH, color));
    }
}

package de.coldessential;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Nur Animationen auf durchsichtigem Fenster */
public class Backgrounds {
    public static final String[] NAMES = {"Ohne", "Sakura", "Silvester", "Schnee", "Sterne", "Aurora", "Galaxie", "Regen", "Glühwürmchen", "Unterwasser"};

    public static void window(DrawContext c, int width, int height, int theme) {
        int l = 8, t = 4, w = width - 16, h = height - 8;
        c.fill(l - 1, t - 1, l + w + 1, t, 0xC07FD4FF);
        c.fill(l - 1, t + h, l + w + 1, t + h + 1, 0xC07FD4FF);
        c.fill(l - 1, t, l, t + h, 0xC07FD4FF);
        c.fill(l + w, t, l + w + 1, t + h, 0xC07FD4FF);
        c.fill(l, t, l + w, t + h, 0x50080C14);
        c.enableScissor(l, t, l + w, t + h);
        c.getMatrices().pushMatrix();
        c.getMatrices().translate((float) l, (float) t);
        draw(c, w, h, theme, System.currentTimeMillis() % 1_000_000 / 1000.0);
        c.getMatrices().popMatrix();
        c.disableScissor();
    }

    private static Identifier tex(String name) {
        return Identifier.of("coldessential", "textures/" + name + ".png");
    }

    // Weiches Bild um den Mittelpunkt, gedreht und flach gedrückt
    private static void sprite(DrawContext c, String name, int x, int y, int size, float squash, float angle, int color) {
        var m = c.getMatrices();
        m.pushMatrix();
        m.translate((float) x, (float) y);
        m.scale(1f, squash);
        m.rotate(angle);
        c.drawTexture(RenderPipelines.GUI_TEXTURED, tex(name), -size / 2, -size / 2, 0f, 0f, size, size, size, size, color);
        m.popMatrix();
    }

    private static int rnd(int i, int max) {
        return Math.floorMod((i * 0x9E3779B9) >>> 7, Math.max(1, max));
    }

    private static int a(double alpha, int rgb) {
        return ((int) Math.max(0, Math.min(255, alpha)) << 24) | rgb;
    }

    // Weicher runder Punkt mit Leuchtrand
    private static void dot(DrawContext c, int x, int y, int r, int rgb, int alpha) {
        c.fill(x - r - 1, y - r + 1, x + r + 1, y + r - 1, a(alpha / 5.0, rgb));
        c.fill(x - r + 1, y - r - 1, x + r - 1, y + r + 1, a(alpha / 5.0, rgb));
        c.fill(x - r, y - r + 1, x + r, y + r - 1, a(alpha * 0.6, rgb));
        c.fill(x - r + 1, y - r, x + r - 1, y + r, a(alpha, rgb));
    }

    private static void draw(DrawContext c, int w, int h, int theme, double t) {
        switch (theme) {
            case 1 -> {
                for (int i = 0; i < 55; i++) {
                    int z = 1 + i % 3, y = (int) ((rnd(i, h) + t * (9 + z * 9)) % (h + 30)) - 15;
                    int x = (int) ((rnd(i + 99, w) + t * z * 8 + Math.sin(t * 1.3 + i) * 12) % w);
                    float flip = 0.3f + 0.7f * (float) Math.abs(Math.sin(t * 1.8 + i));
                    sprite(c, "petal", x, y, 4 + z * 3, flip, (float) (t * (0.4 + i % 4 * 0.2) + i), a(100 + z * 50, 0xFFFFFF));
                }
            }
            case 2 -> {
                int[] col = {0xFF6666, 0xFFC0F0, 0x66FFAA, 0x66CCFF, 0xCC88FF};
                for (int i = 0; i < 6; i++) {
                    double p = (t * 0.3 + i * 0.41) % 1.0;
                    int x = 30 + rnd(i * 31 + 5, w - 60), peak = 30 + rnd(i, h / 3);
                    if (p < 0.45) {
                        double q = 1 - p / 0.45;
                        int y = peak + (int) ((h - peak) * q * q);
                        for (int k = 0; k < 14; k++) c.fill(x, y + k * 2, x + 1, y + k * 2 + 2, a(255 - k * 18, 0xFFD090));
                    } else {
                        double e = (p - 0.45) / 0.55, g = 1 - Math.pow(1 - e, 3);
                        sprite(c, "glow", x, peak, 120, 1f, 0, a(90 * (1 - e), col[i % 5]));
                        for (int k = 0; k < 60; k++) {
                            double an = k * 0.1047, r = g * (30 + rnd(k + i * 60, 40));
                            for (int tail = 0; tail < 4; tail++) {
                                double s = r * (1 - tail * 0.07);
                                int px = x + (int) (Math.cos(an) * s), py = peak + (int) (Math.sin(an) * s + e * e * 35);
                                c.fill(px, py, px + 1, py + 1, a(255 * (1 - e) / (tail + 1), col[i % 5]));
                            }
                        }
                    }
                }
            }
            case 3 -> {
                for (int i = 0; i < 120; i++) {
                    int z = 1 + (i % 11 == 0 ? 2 : i % 4 == 0 ? 1 : 0);
                    int y = (int) ((rnd(i, h) + t * (9 + z * 11)) % (h + 16)) - 8;
                    int x = rnd(i + 99, w) + (int) (Math.sin(t * 0.7 + i) * 9);
                    sprite(c, z == 3 ? "flake" : "glow", x, y, z == 3 ? 11 : 2 + z * 2, 1f, z == 3 ? (float) (t * 0.5 + i) : 0, a(110 + z * 48, 0xFFFFFF));
                }
            }
            case 4 -> {
                for (int i = 0; i < 80; i++)
                    sprite(c, i % 9 == 0 ? "star" : "glow", rnd(i + 7, w), rnd(i + 333, h), i % 9 == 0 ? 14 : 3 + i % 3, 1f, 0,
                            a(140 + 110 * Math.sin(t * (1 + i % 3) + i), 0xE8F0FF));
            }
            case 5 -> {
                int[] col = {0x40FFB0, 0x40C8FF, 0xA060FF};
                for (int i = 0; i < 3; i++) {
                    int x = -40 + (int) (Math.sin(t * 0.25 + i * 2) * 36), y = 4 + i * 34 + (int) (Math.sin(t * 0.4 + i) * 8);
                    c.drawTexture(RenderPipelines.GUI_TEXTURED, tex("aurora"), x, y, 0f, 0f, w + 80, 140, w + 80, 140, a(190, col[i]));
                }
            }
            case 6 -> {
                sprite(c, "galaxy", w / 2, h / 2, 250, 0.62f, (float) (t * 0.08), 0xE0FFFFFF);
            }
            case 7 -> {
                for (int i = 0; i < 160; i++) {
                    int z = 1 + i % 3, y = (int) ((rnd(i, h) + t * (120 + z * 50)) % h), x = rnd(i + 99, w);
                    c.fillGradient(x, y, x + 1, y + 4 + z * 3, 0x00A0C8FF, a(60 + z * 40, 0xC8E0FF));
                }
            }
            case 8 -> {
                for (int i = 0; i < 36; i++) {
                    int x = rnd(i, w) + (int) (Math.sin(t * 0.7 + i) * 18), y = rnd(i + 77, h) + (int) (Math.cos(t * 0.5 + i * 2) * 12);
                    double p = 0.5 + 0.5 * Math.sin(t * 2 + i);
                    sprite(c, "glow", x, y, 14, 1f, 0, a(110 * p, 0xA8FF60));
                    sprite(c, "glow", x, y, 4, 1f, 0, a(120 + 135 * p, 0xF0FFC0));
                }
            }
            case 9 -> {
                for (int i = 0; i < 40; i++) {
                    int r = 4 + i % 5 * 3, y = h + 10 - (int) ((rnd(i, h) + t * (14 + r)) % (h + 20));
                    sprite(c, "bubble", rnd(i + 5, w) + (int) (Math.sin(t + i) * 5), y, r, 1f, 0, 0xD0D0F4FF);
                }
            }
            default -> { }
        }
    }
}

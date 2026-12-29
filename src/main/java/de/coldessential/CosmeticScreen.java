package de.coldessential;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

public class CosmeticScreen extends ListScreen {
    static final String[] NAMES = {"Keins", "Heiligenschein", "Herz-Aura", "Flammen-Spur", "Schnee-Aura", "Sternen-Flügel"};

    public CosmeticScreen() { super("Cosmetics"); }

    protected void header(int l, int t) {
        var field = new net.minecraft.client.gui.widget.TextFieldWidget(textRenderer, l + 24, t + 20, 160, 18, net.minecraft.text.Text.literal("Tiername"));
        field.setMaxLength(20);
        field.setText(Config.data.petName);
        field.setPlaceholder(net.minecraft.text.Text.literal("Name fürs Haustier"));
        field.setChangedListener(v -> {
            Config.data.petName = v;
            Config.save();
        });
        addDrawableChild(field);
        button(Config.data.babyPet ? "Baby: AN" : "Baby: AUS", l + 190, t + 20, 110, () -> {
            Config.data.babyPet = !Config.data.babyPet;
            Config.save();
            clearAndInit();
        });
    }

    protected List<Row> rows() {
        List<Row> out = new ArrayList<>();
        for (int i = 0; i < NAMES.length; i++) {
            int n = i;
            out.add(new Row((Config.data.cosmetic == n ? "§a✔ " : "") + NAMES[n], new ItemStack(Items.ELYTRA),
                    () -> Config.data.cosmetic = n));
        }
        for (int i = 0; i < Pets.NAMES.length; i++) {
            int n = i;
            out.add(new Row((Config.data.pet == n ? "§a✔ " : "") + "Haustier: " + Pets.NAMES[n], new ItemStack(Items.BONE),
                    () -> Config.data.pet = n));
        }
        return out;
    }

    private static void spawn(MinecraftClient client, ParticleEffect type, double x, double y, double z) {
        client.particleManager.addParticle(type, x, y, z, 0, 0, 0);
    }

    // Wird jeden Tick aufgerufen; in der Ich-Perspektive ausgeblendet, damit nichts die Sicht stört
    static void tick(MinecraftClient client) {
        var p = client.player;
        int c = Config.data.cosmetic;
        if (!Config.data.enabled || c == 0 || p == null || client.isPaused() || client.options.getPerspective().isFirstPerson()) return;
        double a = p.age * 0.35, x = p.getX(), y = p.getY(), z = p.getZ(), h = p.getHeight();
        var gold = new net.minecraft.particle.DustParticleEffect(0xFFD860, 0.6f);
        var ice = new net.minecraft.particle.DustParticleEffect(0x9FE4FF, 0.7f);
        if (c == 1 && p.age % 3 == 0)
            for (int k = 0; k < 18; k++) spawn(client, gold, x + Math.cos(k * 0.349) * 0.32, y + h + 0.3, z + Math.sin(k * 0.349) * 0.32);
        if (c == 2 && p.age % 5 == 0) spawn(client, ParticleTypes.HEART, x + Math.cos(a) * 0.7, y + 1, z + Math.sin(a) * 0.7);
        if (c == 3) for (int k = 0; k < 2; k++)
            spawn(client, ParticleTypes.FLAME, x + Math.cos(a + k * Math.PI) * 0.45, y + (p.age % 30) / 15.0, z + Math.sin(a + k * Math.PI) * 0.45);
        if (c == 4) for (int k = 0; k < 3; k++)
            spawn(client, ParticleTypes.SNOWFLAKE, x + Math.cos(a + k * 2.1) * 0.8, y + h, z + Math.sin(a + k * 2.1) * 0.8);
        if (c == 5 && p.age % 3 == 0) {
            double yaw = Math.toRadians(p.bodyYaw), fx = -Math.sin(yaw), fz = Math.cos(yaw), flap = Math.sin(p.age * 0.25) * 0.12;
            for (int side = -1; side <= 1; side += 2) for (int k = 1; k <= 8; k++) for (int f = 0; f < 3; f++) {
                double out = side * k * 0.12, back = 0.3 + k * flap * 0.3;
                double up = 1.15 + Math.sin(k * 0.38) * 0.55 - f * (0.1 + k * 0.025);
                spawn(client, ice, x - fx * back + fz * out, y + up, z - fz * back - fx * out);
            }
        }
    }
}

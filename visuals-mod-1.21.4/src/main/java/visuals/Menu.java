package visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.function.Supplier;
import static visuals.Visuals.*;

public class Menu extends Screen {
    private int slot;

    public Menu() { super(Text.literal("Visuals Einstellungen")); }

    @Override
    protected void init() {
        slot = 0;
        add(() -> "Animation: " + ANIMS[cfg.anim], () -> cfg.anim = (cfg.anim + 1) % ANIMS.length);
        add(() -> "Partikel: " + NAMES[cfg.particle], () -> cfg.particle = (cfg.particle + 1) % NAMES.length);
        add(() -> "Menge: " + cfg.amount + "x", () -> cfg.amount = cfg.amount % 5 + 1);
        add(() -> "Kill-Engel: " + on(cfg.kill), () -> cfg.kill = !cfg.kill);
        add(() -> "Himmel: " + COLORS[cfg.sky], () -> cfg.sky = (cfg.sky + 1) % COLORS.length);
        add(() -> "Zeit: " + TIMES[cfg.time], () -> cfg.time = (cfg.time + 1) % TIMES.length);
        add(() -> "Flügel: " + on(cfg.wings), () -> cfg.wings = !cfg.wings);
        add(() -> "Heiligenschein: " + on(cfg.halo), () -> cfg.halo = !cfg.halo);
        add(() -> "Hut: " + on(cfg.hat), () -> cfg.hat = !cfg.hat);
        add(() -> "Farbe: " + (cfg.color == 0 ? "Weiß" : COLORS[cfg.color]), () -> cfg.color = (cfg.color + 1) % COLORS.length);
        add(() -> "Spur: " + (cfg.trail == 0 ? "Aus" : NAMES[cfg.trail - 1]), () -> cfg.trail = (cfg.trail + 1) % (NAMES.length + 1));
        add(() -> "Fertig", this::close);
    }

    private static String on(boolean b) { return b ? "An" : "Aus"; }

    private void add(Supplier<String> label, Runnable click) {
        int x = width / 2 - 155 + slot % 2 * 160, y = 35 + slot / 2 * 24;
        slot++;
        addDrawableChild(ButtonWidget.builder(Text.literal(label.get()), b -> {
            click.run();
            b.setMessage(Text.literal(label.get()));
        }).dimensions(x, y, 150, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 15, 0xFFFFFF);
    }

    @Override
    public void close() {
        save();
        super.close();
    }

    @Override
    public boolean shouldPause() { return false; }
}

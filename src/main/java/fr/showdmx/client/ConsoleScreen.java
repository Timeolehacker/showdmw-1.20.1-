package fr.showdmx.client;

import fr.showdmx.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public class ConsoleScreen extends Screen {
    private static int target = 0;
    private static final String[] TARGETS = {"TOUT", "PAR", "DERBY", "LYRES", "LASERS"};
    private final BlockPos pos;

    private ConsoleScreen(BlockPos pos) {
        super(Component.literal("Console DMX"));
        this.pos = pos;
    }
    public static void open(BlockPos pos) {
        Minecraft.getInstance().setScreen(new ConsoleScreen(pos));
    }

    @Override
    protected void init() {
        for (int i = 0; i < TARGETS.length; i++) {
            final int t = i;
            String label = (t == target ? "> " : "") + TARGETS[i];
            addRenderableWidget(Button.builder(Component.literal(label), b -> { target = t; rebuildWidgets(); })
                .bounds(width / 2 - 150 + i * 60, 30, 58, 20).build());
        }
        row(55, 0, 0, "ON", "BLACKOUT:0");
        row(80, 1, 0, "Rouge", "Vert", "Bleu", "Rose", "Jaune", "Blanc");
        row(105, 2, 0, "Fixe", "Chenillard", "Strobe", "Arc-en-ciel");
        row(130, 3, 0, "Immobile", "Cercle", "Balayage", "Huit");
        row(155, 4, 1, "Vit. 1", "Vit. 2", "Vit. 3", "Vit. 4", "Vit. 5");
        row(180, 5, 1, "25%", "50%", "75%", "100%");
    }

    private void row(int y, int channel, int first, String... names) {
        int w = 300 / names.length;
        for (int i = 0; i < names.length; i++) {
            String name = names[i];
            int value = channel == 0 ? (i == 0 ? 1 : 0) : first + i;
            addRenderableWidget(Button.builder(Component.literal(name.replace(":0", "")),
                    b -> Network.CHANNEL.sendToServer(new Network.Command(pos, target, channel, value)))
                .bounds(width / 2 - 150 + i * w, y, w - 2, 20).build());
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fill(width / 2 - 158, 8, width / 2 + 158, 208, 0xB0101018);
        g.drawCenteredString(font, title, width / 2, 16, 0x55FFFF);
        super.render(g, mx, my, pt);
    }
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

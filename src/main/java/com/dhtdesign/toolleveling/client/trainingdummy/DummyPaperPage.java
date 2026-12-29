package com.dhtdesign.toolleveling.client.trainingdummy;

import static com.dhtdesign.toolleveling.client.trainingdummy.TrainingDummyScreen.WIDTH;
import static com.dhtdesign.toolleveling.client.trainingdummy.TrainingDummyScreen.X;
import static com.dhtdesign.toolleveling.client.trainingdummy.TrainingDummyScreen.text;

import com.dhtdesign.toolleveling.network.trainingdummy.DummyPaperPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.CommonComponents;

/** Where you give the pose a name and save it on a paper. With that paper you right-click other dummies. */
final class DummyPaperPage {

    private static final int PICTURE_Y = 20;
    private static final int PICTURE_HEIGHT = 92;
    private static final int NAME_Y = 130;

    private final TrainingDummyScreen screen;
    private final DummyPosePage page;
    private String name = "";
    private Steel.SteelButton save;

    DummyPaperPage(TrainingDummyScreen screen, DummyPosePage page) {
        this.screen = screen;
        this.page = page;
    }

    void open() {
        name = text("pose." + screen.settings().posture().pose().getSerializedName()).getString();
    }

    void init() {
        EditBox box = new EditBox(Minecraft.getInstance().font, screen.left() + X, screen.top() + NAME_Y, WIDTH, 18, text("paper.pose_name"));
        box.setMaxLength(DummyPaperPayload.LONGEST_NAME);
        box.setValue(name);
        box.setResponder(typed -> name = typed);
        screen.add(box);
        save = screen.button(X, 212, 142, 20, text("paper.save"), this::save);
        screen.button(X + 146, 212, WIDTH - 146, 20, CommonComponents.GUI_BACK, page::back);
    }

    private void save() {
        screen.saveOnPaper(name);
        page.back();
    }

    void draw(GuiGraphicsExtractor graphics, float partialTick) {
        Steel.box(graphics, screen.left() + X, screen.top() + PICTURE_Y, WIDTH, PICTURE_HEIGHT);
        page.picture(graphics, screen.settings().posture().pose(), screen.left() + X + 1, screen.top() + PICTURE_Y + 1, WIDTH - 2, PICTURE_HEIGHT - 2, partialTick);
        screen.label(graphics, text("paper.pose_name"), X, NAME_Y - 11, Steel.LABEL);

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        int papers = DummyPaperPayload.blankPapers(player.getInventory());
        save.active = papers > 0 || player.hasInfiniteMaterials();
        screen.label(graphics, text("paper.cost", papers), X, 157, save.active ? Steel.LABEL : Steel.LABEL_RED);
        screen.label(graphics, text("paper.info"), X, 175, Steel.LABEL);
        screen.label(graphics, text("paper.info_2"), X, 187, Steel.LABEL);
    }
}

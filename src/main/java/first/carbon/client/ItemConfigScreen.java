package first.carbon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import first.carbon.Carbon;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class ItemConfigScreen extends Screen {
    private final Screen parent;

    public ItemConfigScreen(Screen parent) {
        super(Component.translatable("carbon.configuration.title", "Carbon"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        var settings = List.of(Carbon.CONFIG.enabled,
                Carbon.CONFIG.optimizeDroppedItems, Carbon.CONFIG.physicalDroppedItems, Carbon.CONFIG.skipVisibilityChecks);
        String[] names = {"enabled", "optimizeDroppedItems", "physicalDroppedItems", "skipVisibilityChecks"};
        for (int i = 0; i < settings.size(); i++) {
            var setting = settings.get(i);
            String key = names[i];
            addRenderableWidget(CycleButton.onOffBuilder(setting.get())
                    .withTooltip(value -> font.split(Component.translatable("carbon.configuration." + key + ".tooltip"), 200))
                    .create(width / 2 - 100, height / 2 - 48 + i * 24, 200, 20,
                            Component.translatable("carbon.configuration." + key), (button, value) -> {
                                setting.set(value);
                                Carbon.CONFIG.save();
                                Carbon.Client.RENDERER.invalidate();
                                Carbon.Client.DROPPED_RENDERER.invalidate();
                            }));
        }
        addRenderableWidget(new AbstractSliderButton(width / 2 - 100, height / 2 + 48, 200, 20,
                Component.translatable("carbon.configuration.cacheUpdateBudgetMs").append(": " + Carbon.CONFIG.cacheUpdateBudgetMs.get() + " ms"),
                Carbon.CONFIG.cacheUpdateBudgetMs.get() / 20) {
            @Override
            protected void updateMessage() {
                setMessage(Component.translatable("carbon.configuration.cacheUpdateBudgetMs").append(": " + Math.round(value * 200) / 10.0 + " ms"));
            }

            @Override
            protected void applyValue() {
                Carbon.CONFIG.cacheUpdateBudgetMs.set(Math.round(value * 200) / 10.0);
                Carbon.CONFIG.save();
            }
        });
        addRenderableWidget(new Button(width / 2 - 100, height - 40, 200, 20, CommonComponents.GUI_DONE, button -> onClose()));
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        super.render(pose, mouseX, mouseY, partialTick);
        font.drawShadow(pose, title, width / 2 - font.width(title) / 2, 30, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }
}
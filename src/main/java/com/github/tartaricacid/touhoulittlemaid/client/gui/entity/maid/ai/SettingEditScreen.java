package com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.ai;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.ai.manager.entity.MaidAIChatManager;
import com.github.tartaricacid.touhoulittlemaid.ai.manager.setting.CharacterSetting;
import com.github.tartaricacid.touhoulittlemaid.ai.manager.setting.SettingReader;
import com.github.tartaricacid.touhoulittlemaid.ai.manager.setting.bean.MetaData;
import com.github.tartaricacid.touhoulittlemaid.client.gui.widget.button.FlatColorButton;
import com.github.tartaricacid.touhoulittlemaid.client.resource.CustomPackLoader;
import com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.MaidModelInfo;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.SaveMaidAIDataPackage;
import com.github.tartaricacid.touhoulittlemaid.util.EntityCacheUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.sdl.SDLDialog;
import org.lwjgl.sdl.SDL_DialogFileCallback;
import org.lwjgl.sdl.SDL_DialogFileFilter;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

import javax.annotation.Nullable;
import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import static com.github.tartaricacid.touhoulittlemaid.client.event.SpecialMaidRenderEvent.EASTER_EGG_MODEL;
import static com.github.tartaricacid.touhoulittlemaid.util.EntityCacheUtil.clearMaidDataResidue;
import net.minecraft.world.entity.EntitySpawnReason;

public class SettingEditScreen extends Screen {
    private static final long MAX_TIP_TIME = 2000;

    private final @Nullable Screen parent;
    private final EntityMaid maid;
    private final MaidAIChatManager manager;

    private EditBox ownerName;
    private MultiLineEditBox customSetting;
    private long tipTimestamp = -1;

    public SettingEditScreen(EntityMaid maid) {
        this(null, maid);
    }

    public SettingEditScreen(@Nullable Screen parent, EntityMaid maid) {
        super(Component.literal("Setting Edit Screen"));
        this.parent = parent;
        this.maid = maid;
        this.manager = maid.getAiChatManager();
    }

    @Override
    protected void init() {
        this.clearWidgets();

        int posX = this.width / 2 - 195;
        int boxWidth = 256;

        this.ownerName = this.addRenderableWidget(new EditBox(font, posX + 1, 30,
                boxWidth - 2, 20, Component.literal("Owner Name Box")));
        this.ownerName.setValue(manager.ownerName);
        this.ownerName.setMaxLength(128);
        this.ownerName.setResponder(s -> manager.ownerName = s);

        this.customSetting = this.addRenderableWidget(MultiLineEditBox.builder()
                .setX(posX)
                .setY(70)
                .setPlaceholder(Component.translatable("gui.touhou_little_maid.button.maid_ai_chat_config.edit_custom_setting.edit"))
                .build(font, boxWidth, this.height - 100, Component.literal("Custom Setting Box")));
        this.customSetting.setValue(manager.customSetting);
        this.customSetting.setCharacterLimit(4096);
        this.customSetting.setValueListener(s -> manager.customSetting = s);

        MutableComponent export = Component.translatable("gui.touhou_little_maid.button.maid_ai_chat_config.edit_custom_setting.export");
        this.addRenderableWidget(new FlatColorButton(posX + 265, ownerName.getY(), 128, 20, export,
                b -> exportSetting()));

        this.addRenderableWidget(new FlatColorButton(posX + 265, customSetting.getY(), 128, 20,
                Component.translatable("selectWorld.edit.save"), b -> {
            this.saveConfig();
            this.tipTimestamp = System.currentTimeMillis();
        }));

        MutableComponent saveQuit = Component.translatable("gui.touhou_little_maid.button.maid_ai_chat_config.edit_custom_setting.save_and_quit");
        this.addRenderableWidget(new FlatColorButton(posX + 265, customSetting.getY() + 25, 128, 20, saveQuit, b -> {
            this.saveConfig();
            this.onClose();
        }));

        this.addRenderableWidget(new FlatColorButton(posX + 265, customSetting.getY() + 50, 128, 20,
                Component.translatable("gui.back"), b -> this.onClose()));
    }

    // ---- SDL 文件对话框资源：异步回调期间必须保持强引用，回调触发后再释放 ----
    @Nullable
    private static SDL_DialogFileCallback saveDialogCallback;
    @Nullable
    private static SDL_DialogFileFilter.Buffer saveDialogFilters;
    @Nullable
    private static ByteBuffer dialogFilterName;
    @Nullable
    private static ByteBuffer dialogFilterPattern;
    @Nullable
    private static ByteBuffer dialogDefaultPath;

    private void exportSetting() {
        // 26.3 随 GLFW 一并移除了 tinyfd（Mojang 的 LWJGL 模块清单里已无 lwjgl-tinyfd），
        // 文件对话框改用 SDL3（lwjgl-sdl）。注意：SDL 的对话框 API 不支持自定义标题。
        String defaultFileName = "%s.yml".formatted(this.maid.getName().getString());
        String defaultPath = SettingReader.getSettingsFolder().resolve(defaultFileName).toString();
        String filterName = Component.translatable("gui.touhou_little_maid.button.maid_ai_chat_config.edit_custom_setting.export.format").getString();

        if (saveDialogCallback != null) {
            return;
        }
        dialogFilterName = MemoryUtil.memUTF8(filterName);
        dialogFilterPattern = MemoryUtil.memUTF8("*.yml");
        dialogDefaultPath = MemoryUtil.memUTF8(defaultPath);
        saveDialogFilters = SDL_DialogFileFilter.calloc(1);
        saveDialogFilters.name(dialogFilterName).pattern(dialogFilterPattern);

        saveDialogCallback = SDL_DialogFileCallback.create((userdata, filelist, filter) -> {
            // 回调可能来自 SDL 自己的线程：此处只读取指针，随后切回客户端线程再动游戏状态
            String chosen = null;
            if (filelist != MemoryUtil.NULL) {
                long first = MemoryUtil.memGetAddress(filelist);
                if (first != MemoryUtil.NULL) {
                    chosen = MemoryUtil.memUTF8(first);
                }
            }
            String result = chosen;
            Minecraft.getInstance().schedule(() -> {
                freeDialogResources();
                if (StringUtils.isNotBlank(result)) {
                    this.saveSettingFile(result);
                }
            });
        });
        SDLDialog.SDL_ShowSaveFileDialog(saveDialogCallback, Minecraft.getInstance().getWindow().handle(),
                MemoryUtil.NULL, saveDialogFilters, dialogDefaultPath);
    }

    private static void freeDialogResources() {
        if (saveDialogCallback != null) {
            saveDialogCallback.free();
            saveDialogCallback = null;
        }
        if (saveDialogFilters != null) {
            saveDialogFilters.free();
            saveDialogFilters = null;
        }
        dialogFilterName = freeBuffer(dialogFilterName);
        dialogFilterPattern = freeBuffer(dialogFilterPattern);
        dialogDefaultPath = freeBuffer(dialogDefaultPath);
    }

    @Nullable
    private static ByteBuffer freeBuffer(@Nullable ByteBuffer buffer) {
        if (buffer != null) {
            MemoryUtil.memFree(buffer);
        }
        return null;
    }

    private void saveSettingFile(String path) {
        try {
            File exportFile = new File(path);
            MetaData metaData = getMetaData();
            CharacterSetting setting = new CharacterSetting(metaData, this.customSetting.getValue());
            setting.save(exportFile);

            if (this.getMinecraft().player != null) {
                Component tip = Component.translatable("gui.touhou_little_maid.button.maid_ai_chat_config.edit_custom_setting.export.success", path)
                        .withStyle(ChatFormatting.GRAY);
                this.getMinecraft().player.sendSystemMessage(tip);
            }
        } catch (IOException e) {
            TouhouLittleMaid.LOGGER.error("Error saving setting", e);
        }
    }

    @NotNull
    private MetaData getMetaData() {
        String lang = this.getMinecraft().getLanguageManager().getSelected();
        String author = "Unknown";
        if (this.getMinecraft().player != null) {
            author = this.getMinecraft().player.getScoreboardName();
        }
        String modelId = this.maid.getModelId();
        return new MetaData(0, author, Collections.singletonList(modelId), lang);
    }

    @Override
    public void resize(int pWidth, int pHeight) {
        String ownerNameValue = this.ownerName.getValue();
        String customSettingValue = this.customSetting.getValue();
        super.resize(pWidth, pHeight);
        this.ownerName.setValue(ownerNameValue);
        this.customSetting.setValue(customSettingValue);
    }

    @Override
    public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
        return super.mouseReleased(event) || this.customSetting.mouseReleased(event);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTicks);
        graphics.text(font, Component.translatable("gui.touhou_little_maid.button.maid_ai_chat_config.owner_name"),
                ownerName.getX() + 2, ownerName.getY() - 12, 0xFFFFFFFF);
        graphics.text(font, Component.translatable("gui.touhou_little_maid.button.maid_ai_chat_config.custom_setting"),
                customSetting.getX() + 2, customSetting.getY() - 12, 0xFFFFFFFF);
        drawMaid(graphics, customSetting.getX() + customSetting.getWidth() + 73, customSetting.getY() + 96, maid);

        long time = System.currentTimeMillis() - this.tipTimestamp;
        if (time < MAX_TIP_TIME) {
            double value = (double) (time) / MAX_TIP_TIME * Math.PI;
            int alpha = (int) (Math.sin(value) * 0xFF);
            alpha = Mth.clamp(alpha, 15, 240);
            graphics.centeredText(font, Component.translatable("gui.touhou_little_maid.button.maid_ai_chat_config.edit_custom_setting.saved"),
                    customSetting.getX() + customSetting.getWidth() + 73, customSetting.getY() - 12, (alpha << 24) + 0xFF1111);
        }
    }

    private void drawMaid(GuiGraphicsExtractor graphics, int posX, int posY, EntityMaid rawMaid) {
        Level world = getMinecraft().level;
        if (world == null) {
            return;
        }
        Optional<MaidModelInfo> info = CustomPackLoader.MAID_MODELS.getInfo(rawMaid.getModelId());
        if (info.isEmpty()) {
            return;
        }
        MaidModelInfo modelInfo = info.get();

        EntityMaid maid;
        try {
            maid = (EntityMaid) EntityCacheUtil.ENTITY_CACHE.get(EntityMaid.TYPE, () -> {
                Entity e = EntityMaid.TYPE.create(world, EntitySpawnReason.NATURAL);
                EntityMaid result = (EntityMaid) Objects.requireNonNullElseGet(e, () -> new EntityMaid(world));
                result.setId(-1);
                return result;
            });
        } catch (ExecutionException | ClassCastException e) {
            e.fillInStackTrace();
            return;
        }

        clearMaidDataResidue(maid, false);
        if (modelInfo.getEasterEgg() != null) {
            maid.setModelId(EASTER_EGG_MODEL);
        } else {
            maid.setModelId(modelInfo.getModelId().toString());
        }
        // 女仆换皮肤界面需要指定 YSM 渲染为空
        maid.setIsYsmModel(false);
        float renderItemScale = modelInfo.getRenderItemScale();
        InventoryScreen.extractEntityInInventoryFollowsMouse(
                graphics,
                posX - 45,
                posY - 45,
                posX + 45,
                posY + 55,
                (int) (25 * renderItemScale),
                0.1F,
                posX - 15,
                posY,
                maid);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            Screen screen = Objects.requireNonNullElse(this.parent, new AIChatScreen(this.maid));
            this.minecraft.setScreenAndShow(screen);
        }
    }

    private void saveConfig() {
        ClientPacketDistributor.sendToServer(new SaveMaidAIDataPackage(this.maid.getId(), this.manager));
    }
}

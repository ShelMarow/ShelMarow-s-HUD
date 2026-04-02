package net.shelmarow.shel_hud.config;

import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;

public class HUDConfig {
    public static final ForgeConfigSpec CLIENT_CONFIG;

    public static final ForgeConfigSpec.BooleanValue HUD_ENABLED;
    public static final ForgeConfigSpec.EnumValue<StatusBarType> STATUS_BAR_TYPE;

    public static final ForgeConfigSpec.BooleanValue ENABLE_STATUS_BAR;
    public static final ForgeConfigSpec.BooleanValue ENABLE_HOTBAR;
    public static final ForgeConfigSpec.EnumValue<ShowText> SHOW_TEXT;
    public static final ForgeConfigSpec.BooleanValue HOTBAR_AVOID;
    public static final ForgeConfigSpec.BooleanValue BOSS_BAR_INVERT;
    public static final ForgeConfigSpec.IntValue BOSS_BAR_Y_OFFSET;

    public static final ForgeConfigSpec.EnumValue<HUDPosition> HUD_POSITION;
    public static final ForgeConfigSpec.IntValue BAR_OFFSET_X;
    public static final ForgeConfigSpec.IntValue BAR_OFFSET_Y;
    public static final ForgeConfigSpec.IntValue HOTBAR_OFFSET_X;
    public static final ForgeConfigSpec.IntValue HOTBAR_OFFSET_Y;

    public static final ForgeConfigSpec.DoubleValue BAR_SCALE;
    public static final ForgeConfigSpec.DoubleValue HOTBAR_SCALE;
    public static final ForgeConfigSpec.DoubleValue PIX_PER_HEALTH;
    public static final ForgeConfigSpec.IntValue MAX_HEALTH_WIDTH;
    public static final ForgeConfigSpec.DoubleValue PIX_PER_MANA;
    public static final ForgeConfigSpec.IntValue MAX_MANA_WIDTH;
    public static final ForgeConfigSpec.DoubleValue PIX_PER_STAMINA;
    public static final ForgeConfigSpec.IntValue MAX_STAMINA_WIDTH;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("HUD Settings");

        HUD_ENABLED = builder
                .comment("是否启用HUD")
                .define("hud_enabled", true);

        STATUS_BAR_TYPE = builder
                .comment("状态条风格")
                .defineEnum("status_bar_type", StatusBarType.SOUL_LIKE);

        ENABLE_STATUS_BAR = builder
                .comment("显示状态条")
                .define("enable_status_bar", true);

        ENABLE_HOTBAR = builder
                .comment("显示物品栏")
                .define("enable_hotbar", true);

        HUD_POSITION = builder
                .comment("HUD 显示位置")
                .defineEnum("position", HUDPosition.TOP_LEFT);

        SHOW_TEXT = builder
                .comment("文字显示")
                .defineEnum("show_text", ShowText.NAME_AND_VALUE);

        BAR_SCALE = builder
                .comment("BAR 尺寸")
                .defineInRange("bar_scale", 1.0, 0.0, 10.0);

        BAR_OFFSET_X = builder
                .comment("BAR X偏移位置")
                .defineInRange("bar_offsetX", 0, -Integer.MAX_VALUE, Integer.MAX_VALUE);

        BAR_OFFSET_Y = builder
                .comment("BAR Y偏移位置")
                .defineInRange("bar_offsetY", 0, -Integer.MAX_VALUE, Integer.MAX_VALUE);

        HOTBAR_SCALE = builder
                .comment("HOTBAR 尺寸")
                .defineInRange("hotbar_scale", 1.0, 0.0, 10.0);

        HOTBAR_OFFSET_X = builder
                .comment("HOTBAR X偏移位置")
                .defineInRange("hotbar_offsetX", 30, -Integer.MAX_VALUE, Integer.MAX_VALUE);

        HOTBAR_OFFSET_Y = builder
                .comment("HOTBAR Y偏移位置")
                .defineInRange("hotbar_offsetY", 0, -Integer.MAX_VALUE, Integer.MAX_VALUE);

        HOTBAR_AVOID = builder
                .comment("快捷栏是否会避让状态条（只在位置为top时生效）")
                .define("hotbar_avoid", false);

        PIX_PER_HEALTH = builder
                .comment("每点生命值所占的像素宽度")
                .defineInRange("pix_per_health", 6D, 0.1D, Integer.MAX_VALUE);

        MAX_HEALTH_WIDTH = builder
                .comment("生命值条的最大宽度")
                .defineInRange("max_health_width", 420, 6, Integer.MAX_VALUE);

        PIX_PER_MANA = builder
                .comment("每点魔力值所占的像素宽度")
                .defineInRange("pix_per_mana", 0.8D, 0.1D, Integer.MAX_VALUE);

        MAX_MANA_WIDTH = builder
                .comment("魔力值条的最大宽度")
                .defineInRange("max_mana_width", 380, 6, Integer.MAX_VALUE);

        PIX_PER_STAMINA = builder
                .comment("每点耐力值所占的像素宽度")
                .defineInRange("pix_per_stamina", 10D, 0.1D, Integer.MAX_VALUE);

        MAX_STAMINA_WIDTH = builder
                .comment("耐力值条的最大宽度")
                .defineInRange("max_stamina_width", 340, 6, Integer.MAX_VALUE);

        BOSS_BAR_INVERT = builder
                .comment("反转BOSS血条的垂直位置")
                .define("boss_bar_invert", true);

        BOSS_BAR_Y_OFFSET = builder
                .comment("BOSS 血条的垂直偏移量")
                .defineInRange("boss_bar_y_offset", 40, -Integer.MAX_VALUE, Integer.MAX_VALUE);

        builder.pop();
        CLIENT_CONFIG = builder.build();
    }

    public enum HUDPosition {
        TOP_LEFT(Component.translatable("shelmarow_hud.config.position.top_left")),
        TOP_RIGHT(Component.translatable("shelmarow_hud.config.position.top_right")),
        BOTTOM_LEFT(Component.translatable("shelmarow_hud.config.position.bottom_left")),
        BOTTOM_RIGHT(Component.translatable("shelmarow_hud.config.position.bottom_right")),;

        private final Component name;

        HUDPosition(Component name) {
            this.name = name;
        }

        public Component getName() {
            return name;
        }

        public boolean isRightAligned() {
            return this == TOP_RIGHT || this == BOTTOM_RIGHT;
        }

        public boolean isBottom() {
            return this == BOTTOM_LEFT || this == BOTTOM_RIGHT;
        }
    }

    public enum ShowText{
        NONE(Component.translatable("shelmarow_hud.config.show_text.none")),
        NAME(Component.translatable("shelmarow_hud.config.show_text.name")),
        VALUE(Component.translatable("shelmarow_hud.config.show_text.value")),
        NAME_AND_VALUE(Component.translatable("shelmarow_hud.config.show_text.name_and_value")),;

        private final Component name;

        ShowText(Component name) {
            this.name = name;
        }

        public Component getName() {
            return name;
        }
    }

    public enum StatusBarType{
        SIMPLE(Component.translatable("shelmarow_hud.status_bar_type.simple")),
        SOUL_LIKE(Component.translatable("shelmarow_hud.status_bar_type.soul_like")),
        ;

        private final Component name;

        StatusBarType(Component name) {
            this.name = name;
        }

        public Component getName() {
            return name;
        }
    }
}

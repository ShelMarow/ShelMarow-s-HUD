package net.shelmarow.shel_hud.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.shelmarow.shel_hud.client.hud.Anchor;
import net.shelmarow.shel_hud.client.hud.ExpBarType;
import net.shelmarow.shel_hud.client.hud.FoodBarType;

public class HUDConfig {
    public static final ForgeConfigSpec CLIENT_CONFIG;

    public static final ForgeConfigSpec.BooleanValue HUD_ENABLED;

    public static final ForgeConfigSpec.BooleanValue ENABLE_STATUS_BAR;
    public static final ForgeConfigSpec.BooleanValue ENABLE_STATUS_INFO;
    public static final ForgeConfigSpec.BooleanValue ENABLE_AIR_BAR;
    public static final ForgeConfigSpec.BooleanValue ENABLE_MOUNT_BAR;
    public static final ForgeConfigSpec.BooleanValue DISPLAY_NAME;
    public static final ForgeConfigSpec.BooleanValue DISPLAY_HEALTH_VALUE;
    public static final ForgeConfigSpec.BooleanValue BOSS_BAR_INVERT;
    public static final ForgeConfigSpec.IntValue BOSS_BAR_Y_OFFSET;

    public static final ForgeConfigSpec.EnumValue<Anchor> BAR_ANCHOR;
    public static final ForgeConfigSpec.DoubleValue BAR_SCALE;
    public static final ForgeConfigSpec.IntValue BAR_OFFSET_X;
    public static final ForgeConfigSpec.IntValue BAR_OFFSET_Y;

    public static final ForgeConfigSpec.EnumValue<Anchor> INFO_ANCHOR;
    public static final ForgeConfigSpec.DoubleValue INFO_SCALE;
    public static final ForgeConfigSpec.IntValue INFO_OFFSET_X;
    public static final ForgeConfigSpec.IntValue INFO_OFFSET_Y;

    public static final ForgeConfigSpec.EnumValue<Anchor> AIR_ANCHOR;
    public static final ForgeConfigSpec.DoubleValue AIR_SCALE;
    public static final ForgeConfigSpec.IntValue AIR_OFFSET_X;
    public static final ForgeConfigSpec.IntValue AIR_OFFSET_Y;

    public static final ForgeConfigSpec.EnumValue<Anchor> MOUNT_ANCHOR;
    public static final ForgeConfigSpec.DoubleValue MOUNT_SCALE;
    public static final ForgeConfigSpec.IntValue MOUNT_OFFSET_X;
    public static final ForgeConfigSpec.IntValue MOUNT_OFFSET_Y;


    public static final ForgeConfigSpec.EnumValue<ExpBarType> EXP_BAR_TYPE;
    public static final ForgeConfigSpec.EnumValue<FoodBarType> FOOD_BAR_TYPE;

    public static final ForgeConfigSpec.DoubleValue PIX_PER_HEALTH;
    public static final ForgeConfigSpec.IntValue MAX_HEALTH_WIDTH;
    public static final ForgeConfigSpec.DoubleValue PIX_PER_EXP;
    public static final ForgeConfigSpec.IntValue MAX_MANA_WIDTH;
    public static final ForgeConfigSpec.DoubleValue PIX_PER_STAMINA;
    public static final ForgeConfigSpec.IntValue MAX_STAMINA_WIDTH;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("HUD Settings");

        HUD_ENABLED = builder
                .comment("是否启用HUD")
                .define("hud_enabled", true);

        ENABLE_STATUS_BAR = builder
                .comment("显示状态条")
                .define("enable_status_bar", true);

        ENABLE_STATUS_INFO = builder
                .comment("显示额外状态信息（护甲值，饱食度、经验值）")
                .define("enable_status_info", true);

        ENABLE_MOUNT_BAR = builder
                .comment("显示骑乘实体血量信息")
                .define("enable_mount_bar", true);

        ENABLE_AIR_BAR = builder
                .comment("显示氧气条")
                .define("enable_air_bar", true);

        DISPLAY_NAME = builder
                .comment("显示玩家名称")
                .define("display_name", true);

        DISPLAY_HEALTH_VALUE = builder
                .comment("显示血量数字")
                .define("display_health_value", true);

        BAR_ANCHOR = builder
                .comment("BAR 对齐位置")
                .defineEnum("bar_anchor", Anchor.TOP_LEFT);

        BAR_SCALE = builder
                .comment("BAR 缩放")
                .defineInRange("bar_scale", 1.0, 0.0, 10.0);

        BAR_OFFSET_X = builder
                .comment("BAR X偏移位置")
                .defineInRange("bar_offsetX", 0, -Integer.MAX_VALUE, Integer.MAX_VALUE);

        BAR_OFFSET_Y = builder
                .comment("BAR Y偏移位置")
                .defineInRange("bar_offsetY", 0, -Integer.MAX_VALUE, Integer.MAX_VALUE);

        INFO_ANCHOR = builder
                .comment("玩家信息 对齐位置")
                .defineEnum("info_anchor", Anchor.TOP_LEFT);

        INFO_SCALE = builder
                .comment("玩家信息 缩放")
                .defineInRange("info_scale", 1.0, 0.0, 10.0);

        INFO_OFFSET_X = builder
                .comment("玩家信息 X偏移")
                .defineInRange("info_offsetX", 0, -Integer.MAX_VALUE, Integer.MAX_VALUE);

        INFO_OFFSET_Y = builder
                .comment("玩家信息 Y偏移")
                .defineInRange("info_offsetY", 54, -Integer.MAX_VALUE, Integer.MAX_VALUE);

        AIR_ANCHOR = builder
                .comment("氧气条 对齐位置")
                .defineEnum("air_anchor", Anchor.BOTTOM_CENTER);

        AIR_SCALE = builder
                .comment("氧气条 缩放")
                .defineInRange("air_scale", 1.0, 0.0, 10.0);

        AIR_OFFSET_X = builder
                .comment("氧气条 X偏移位置")
                .defineInRange("air_offsetX", -61, -Integer.MAX_VALUE, Integer.MAX_VALUE);

        AIR_OFFSET_Y = builder
                .comment("氧气条 Y偏移位置")
                .defineInRange("air_offsetY", -36, -Integer.MAX_VALUE, Integer.MAX_VALUE);

        MOUNT_ANCHOR = builder
                .comment("骑乘生物血量 对齐位置")
                .defineEnum("mount_anchor", Anchor.TOP_LEFT);

        MOUNT_SCALE = builder
                .comment("骑乘生物血量 缩放")
                .defineInRange("mount_scale", 1.0, 0.0, 10.0);

        MOUNT_OFFSET_X = builder
                .comment("骑乘生物血量 X偏移位置")
                .defineInRange("mount_offsetX", 2, -Integer.MAX_VALUE, Integer.MAX_VALUE);

        MOUNT_OFFSET_Y = builder
                .comment("骑乘生物血量 Y偏移位置")
                .defineInRange("mount_offsetY", 100, -Integer.MAX_VALUE, Integer.MAX_VALUE);

        EXP_BAR_TYPE = builder
                .comment("经验条兼容替换类型")
                .defineEnum("exp_bar_type", ExpBarType.EXP);

        FOOD_BAR_TYPE = builder
                .comment("饱食度条兼容替换类型")
                .defineEnum("food_bar_type", FoodBarType.FOOD);

        PIX_PER_HEALTH = builder
                .comment("每点生命值所占的像素宽度")
                .defineInRange("pix_per_health", 10D, 0.1D, Integer.MAX_VALUE);

        MAX_HEALTH_WIDTH = builder
                .comment("生命值条的最大宽度")
                .defineInRange("max_health_width", 380, 24, Integer.MAX_VALUE);

        PIX_PER_EXP = builder
                .comment("每点经验值所占的像素宽度")
                .defineInRange("pix_per_mana", 8D, 0.1D, Integer.MAX_VALUE);

        MAX_MANA_WIDTH = builder
                .comment("魔力值条的最大宽度")
                .defineInRange("max_mana_width", 340, 20, Integer.MAX_VALUE);

        PIX_PER_STAMINA = builder
                .comment("每点耐力值所占的像素宽度")
                .defineInRange("pix_per_stamina", 10D, 0.1D, Integer.MAX_VALUE);

        MAX_STAMINA_WIDTH = builder
                .comment("耐力值条的最大宽度")
                .defineInRange("max_stamina_width", 300, 20, Integer.MAX_VALUE);

        BOSS_BAR_INVERT = builder
                .comment("反转BOSS血条的垂直位置")
                .define("boss_bar_invert", true);

        BOSS_BAR_Y_OFFSET = builder
                .comment("BOSS 血条的垂直偏移量")
                .defineInRange("boss_bar_y_offset", 40, -Integer.MAX_VALUE, Integer.MAX_VALUE);

        builder.pop();
        CLIENT_CONFIG = builder.build();
    }

}

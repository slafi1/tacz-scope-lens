package dev.scopelens;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Все настройки. Файл появится в папке config/taczscopelens-client.toml */
public final class Config {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLED = B
            .comment("Главный выключатель мода")
            .define("enabled", true);

    public static final ModConfigSpec.BooleanValue DEBUG_ALWAYS_ON = B
            .comment("ТЕСТ: показывать эффекты всегда, даже без прицеливания. Нужно, чтобы подогнать размер линзы.")
            .define("debugAlwaysOn", false);

    public static final ModConfigSpec.BooleanValue DEBUG_OUTLINE = B
            .comment("ТЕСТ: рисовать белое кольцо по краю линзы, чтобы совместить его с настоящей линзой прицела")
            .define("debugOutline", false);

    public static final ModConfigSpec.DoubleValue LENS_RADIUS = B
            .comment("Радиус линзы как доля высоты экрана (0.28 = 28% высоты). Подбирайте под свой прицел.")
            .defineInRange("lensRadius", 0.28, 0.05, 0.6);

    public static final ModConfigSpec.DoubleValue LENS_OFFSET_X = B
            .comment("Сдвиг центра линзы по горизонтали (доля высоты экрана, + вправо)")
            .defineInRange("lensOffsetX", 0.0, -0.5, 0.5);

    public static final ModConfigSpec.DoubleValue LENS_OFFSET_Y = B
            .comment("Сдвиг центра линзы по вертикали (доля высоты экрана, + вниз)")
            .defineInRange("lensOffsetY", 0.0, -0.5, 0.5);

    public static final ModConfigSpec.DoubleValue SHADOW_STRENGTH = B
            .comment("Насколько тёмная тень-полумесяц (0 = выкл, 1 = чёрная)")
            .defineInRange("shadowStrength", 0.9, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue SHADOW_FEATHER = B
            .comment("Мягкость края тени")
            .defineInRange("shadowFeather", 0.12, 0.01, 0.6);

    public static final ModConfigSpec.DoubleValue SWAY_SENSITIVITY = B
            .comment("Насколько сильно тень смещается при поворотах мыши")
            .defineInRange("swaySensitivity", 1.0, 0.0, 5.0);

    public static final ModConfigSpec.DoubleValue MAX_SHIFT = B
            .comment("Максимальное смещение глаза (в радиусах линзы). Больше = толще полумесяц.")
            .defineInRange("maxShift", 0.55, 0.05, 0.95);

    public static final ModConfigSpec.DoubleValue IDLE_DRIFT = B
            .comment("Медленное «дыхание»: лёгкое покачивание тени, даже когда стоите")
            .defineInRange("idleDrift", 0.6, 0.0, 3.0);

    public static final ModConfigSpec.DoubleValue VIGNETTE_STRENGTH = B
            .comment("Затемнение краёв линзы (0 = выкл)")
            .defineInRange("vignetteStrength", 0.55, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue VIGNETTE_WIDTH = B
            .comment("Ширина затемнения от края к центру (доля радиуса)")
            .defineInRange("vignetteWidth", 0.30, 0.02, 0.9);

    public static final ModConfigSpec.DoubleValue CA_STRENGTH = B
            .comment("Цветная кайма по краю линзы (0 = выкл). Это упрощённая имитация, не настоящая хроматическая аберрация.")
            .defineInRange("chromaticStrength", 0.35, 0.0, 1.0);

    public static final ModConfigSpec SPEC = B.build();

    private Config() {}
}

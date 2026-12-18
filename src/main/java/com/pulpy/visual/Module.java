package com.pulpy.visual;

public enum Module {
    ANIMATIONS("Animations", "Плавный хотбар и камера"),
    BLOCK_OVERLAY("Block Overlay", "Обводка и заливка блока"),
    HIT_COLOR("Hit Color", "Цвет врага при ударе"),
    FULLBRIGHT("Fullbright", "Яркость в тёмных местах"),
    TARGET_ESP("Target ESP", "Эффект вокруг цели"),
    CHINA_HAT("China Hat", "Китайская шляпа над головой"),
    JUMP_CIRCLES("Jump Circles", "Круги при прыжке"),
    NIMBUS("Nimbus", "Ангельский нимб"),
    FREELOOK("Freelook", "Удерживай Alt для обзора"),
    FPS_COUNTER("FPS Counter", "Счётчик FPS на экране"),
    PLAYER_MODEL("Player Model", "Модель Among Us"),
    RAINBOW("Rainbow", "Радужные цвета эффектов");

    public final String title;
    public final String desc;

    Module(String title, String desc) {
        this.title = title;
        this.desc = desc;
    }
}

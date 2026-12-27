package dev.vexffa;

public record Theme(String name, int accent, int text, int panel, int top, int bottom) {
    public static final Theme[] ALL = {
        new Theme("Glacier", 0xFF7FDBFF, 0xFFE8FAFF, 0x90081C30, 0xE0061426, 0xE0124A73),
        new Theme("Frostbite", 0xFFB8F1FF, 0xFFFFFFFF, 0x90102A3A, 0xE00B1E2D, 0xE03C7A94),
        new Theme("Aurora", 0xFF7DFFD4, 0xFFEFFFFA, 0x90071F24, 0xE0050F1F, 0xE0135E5A)
    };
    public static Theme current() {
        return ALL[Math.floorMod(VexClient.config.theme, ALL.length)];
    }
}

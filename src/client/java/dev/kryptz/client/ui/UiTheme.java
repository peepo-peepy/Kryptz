package dev.kryptz.client.ui;

public enum UiTheme {
    BLUISH_ORANGE(
            0xFF101827, 0xFF172438, 0xFF20334A, 0xFFF28B43, 0xFFFFB16E, 0xFFB8C8DA
    ),
    FOREST_GREEN(
            0xFF101A18, 0xFF172720, 0xFF20372D, 0xFF3D9B70, 0xFF72C69A, 0xFFB8CEC2
    ),
    GRAPHITE(
            0xFF17191D, 0xFF22252B, 0xFF2D3139, 0xFF9AA2AE, 0xFFC5CBD3, 0xFFD0D4DA
    );

    public final int background;
    public final int panel;
    public final int surface;
    public final int accent;
    public final int accentBright;
    public final int text;

    UiTheme(int background, int panel, int surface, int accent, int accentBright, int text) {
        this.background = background;
        this.panel = panel;
        this.surface = surface;
        this.accent = accent;
        this.accentBright = accentBright;
        this.text = text;
    }

    public UiTheme next() {
        UiTheme[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}

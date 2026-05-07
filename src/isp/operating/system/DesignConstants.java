package isp.operating.system;

import java.awt.*;
import java.awt.Font;

public final class DesignConstants {
    public static final Color PRIMARY_BLUE = new Color(30, 64, 175);
    public static final Color BACKGROUND_COLOR = new Color(243, 244, 246);
    public static final Color SURFACE_COLOR = Color.WHITE;
    public static final Color TEXT_COLOR = new Color(26, 27, 34);
    public static final Color TEXT_MUTED = new Color(107, 114, 128);
    public static final Color SIDEBAR_TEXT_COLOR = Color.WHITE;
    public static final Color HOVER_COLOR = new Color(40, 80, 200);
    public static final Color ACTIVE_COLOR = new Color(50, 90, 210);
    public static final Color DANGER_COLOR = new Color(220, 38, 38);
    public static final Color SUCCESS_COLOR = new Color(22, 163, 74);
    public static final Color WARNING_COLOR = new Color(161, 98, 7);
    public static final Color BORDER_COLOR = new Color(229, 231, 235);
    public static final Color INPUT_BORDER = new Color(209, 213, 219);
    public static final Color SELECTION_BG = new Color(238, 242, 255);

    public static final Color[] TIER_COLORS = {
        new Color(59, 130, 246), new Color(99, 102, 241),
        new Color(139, 92, 246), new Color(30, 64, 175)
    };

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_HEADER = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_LABEL = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_BRAND = new Font("SansSerif", Font.BOLD, 24);

    private DesignConstants() {}
}

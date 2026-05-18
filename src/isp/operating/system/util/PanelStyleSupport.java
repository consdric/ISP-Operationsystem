package isp.operating.system.util;

import isp.operating.system.DesignConstants;
import isp.operating.system.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Dimension;

/**
 * Shared styling for data-list panels (root, header, search, add-button, card, pagination).
 * <p>
 * Call these once in each panel's {@code setupHeader()} / {@code initPage()}.
 * The methods only set colours, fonts, borders, and sizes — never business logic.
 */
public final class PanelStyleSupport {

    private PanelStyleSupport() {
    }

    // ---------- root panel ----------

    /** Standard page background + padding for every list panel. */
    public static void styleRootPanel(javax.swing.JPanel panel) {
        panel.setBackground(DesignConstants.BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
    }

    // ---------- header labels (usually in generated code, but call here for safety) ----------

    /** Title label: bold 24px, dark. */
    public static void styleTitleLabel(JLabel label) {
        label.setFont(DesignConstants.FONT_TITLE);
        label.setForeground(DesignConstants.TEXT_COLOR);
    }

    /** Subtitle label: 14px muted. */
    public static void styleSubtitleLabel(JLabel label) {
        label.setFont(DesignConstants.FONT_SUBTITLE);
        label.setForeground(DesignConstants.TEXT_MUTED);
    }

    // ---------- add / "Tambah" button ----------

    /**
     * Standard blue "Tambah …" button shown on every list-header.
     * Matches the generated code pattern: 160×36, primary blue, white text.
     */
    public static void styleAddButton(JButton button) {
        button.setBackground(DesignConstants.PRIMARY_BLUE);
        button.setFont(DesignConstants.FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setMinimumSize(new Dimension(160, 36));
        button.setPreferredSize(new Dimension(160, 36));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
    }

    // ---------- search field ----------

    /** Standard search-field border and tooltip. Call after {@code initComponents()}. */
    public static void styleSearchField(JTextField field, String tooltip) {
        field.setText("");
        field.setToolTipText(tooltip);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(209, 213, 219)),
            BorderFactory.createEmptyBorder(0, 12, 0, 12)
        ));
    }

    // ---------- card / rounded panel ----------

    /**
     * Standard styling for the white rounded card that wraps the table.
     * Call on the {@code RoundedPanel} after it's been constructed.
     */
    public static void styleCardPanel(RoundedPanel card) {
        card.setBackground(DesignConstants.SURFACE_COLOR);
        card.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    }

    // ---------- pagination ----------

    /** Page-info label: small muted text. */
    public static void stylePageInfoLabel(JLabel label) {
        label.setFont(DesignConstants.FONT_SMALL);
        label.setForeground(DesignConstants.TEXT_MUTED);
    }

    /** Prev / Next pagination buttons: white surface, body font, dark text. */
    public static void stylePaginationButton(JButton button) {
        button.setBackground(DesignConstants.SURFACE_COLOR);
        button.setFont(DesignConstants.FONT_BODY);
        button.setForeground(DesignConstants.TEXT_COLOR);
    }

    /** Styling for the "Export Data" button used in report panels. */
    public static void styleExportButton(JButton button) {
        button.setBackground(DesignConstants.SUCCESS_COLOR);
        button.setFont(DesignConstants.FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setMinimumSize(new Dimension(120, 36));
        button.setPreferredSize(new Dimension(120, 36));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
    }
}

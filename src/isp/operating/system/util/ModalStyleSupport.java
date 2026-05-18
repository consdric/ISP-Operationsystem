package isp.operating.system.util;

import isp.operating.system.DesignConstants;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;

/**
 * Shared styling helpers for all modal form dialogs.
 * Call these in each form's setup methods to keep styling consistent.
 */
public final class ModalStyleSupport {

    /** Minimum dialog width so modals don't look squeezed. */
    private static final int DIALOG_MIN_WIDTH = 420;

    /** Standard form button dimensions. */
    private static final int BUTTON_WIDTH = 120;
    private static final int BUTTON_HEIGHT = 36;

    /** Default column count for text fields — gives a comfortable read width. */
    private static final int TEXT_FIELD_COLUMNS = 25;

    private ModalStyleSupport() {
    }

    /**
     * Standard dialog background + minimum width so the modal is never
     * narrower than ~3 button widths.
     */
    public static void styleDialog(JDialog dialog) {
        dialog.getContentPane().setBackground(DesignConstants.SURFACE_COLOR);
        dialog.setMinimumSize(new Dimension(DIALOG_MIN_WIDTH, 0));
    }

    /**
     * Standard content panel: white surface, 24px padding on all sides.
     */
    public static void styleDialogContent(JPanel panel) {
        panel.setBackground(DesignConstants.SURFACE_COLOR);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));
    }

    /**
     * Standard form button width × height.
     * Call AFTER stylePrimaryButton / styleCancelButton / styleDangerButton.
     */
    public static void styleFormButton(JButton button) {
        button.setPreferredSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT));
        button.setMinimumSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT));
    }

    /** Styles a field label: bold small font, muted color. */
    public static void styleLabel(JLabel label) {
        label.setFont(DesignConstants.FONT_LABEL);
        label.setForeground(DesignConstants.TEXT_MUTED);
    }

    /**
     * Styles a text input field: body font, bordered appearance,
     * and a sensible column count so the dialog doesn't collapse.
     */
    public static void styleTextField(JTextField field) {
        field.setFont(DesignConstants.FONT_BODY);
        field.setColumns(TEXT_FIELD_COLUMNS);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DesignConstants.INPUT_BORDER),
            new EmptyBorder(8, 8, 8, 8)
        ));
    }

    /** Styles the primary save/action button: blue background, white text. */
    public static void stylePrimaryButton(JButton button) {
        button.setFont(DesignConstants.FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setBackground(DesignConstants.PRIMARY_BLUE);
        button.setBorder(new EmptyBorder(8, 16, 8, 16));
        button.setFocusPainted(false);
        button.setOpaque(true);
    }

    /** Styles the cancel button: neutral appearance, no fill. */
    public static void styleCancelButton(JButton button) {
        button.setFont(DesignConstants.FONT_BUTTON);
        button.setBorder(new EmptyBorder(8, 16, 8, 16));
        button.setFocusPainted(false);
    }

    /** Styles a danger/delete button: red tones. */
    public static void styleDangerButton(JButton button) {
        button.setFont(DesignConstants.FONT_BUTTON);
        button.setForeground(DesignConstants.DANGER_COLOR);
        button.setBackground(new Color(254, 226, 226));
        button.setBorder(new EmptyBorder(6, 12, 6, 12));
        button.setFocusPainted(false);
        button.setOpaque(true);
    }

    // ---------- combo box ----------

    /** Styles a dropdown/combo box: body font + hand cursor. */
    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(DesignConstants.FONT_BODY);
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // ---------- batch helpers ----------

    /** Styles a varargs of labels at once. */
    public static void styleLabels(JLabel... labels) {
        for (JLabel label : labels) {
            styleLabel(label);
        }
    }

    /** Styles a varargs of text fields at once. */
    public static void styleTextFields(JTextField... fields) {
        for (JTextField field : fields) {
            styleTextField(field);
        }
    }

    /** Styles a varargs of combo boxes at once. */
    public static void styleComboBoxes(JComboBox<?>... combos) {
        for (JComboBox<?> combo : combos) {
            styleComboBox(combo);
        }
    }

    /** Styles the cancel + save button row in one call. */
    public static void styleButtonRow(JButton cancelBtn, JButton saveBtn) {
        styleCancelButton(cancelBtn);
        styleFormButton(cancelBtn);

        stylePrimaryButton(saveBtn);
        styleFormButton(saveBtn);
    }

    /**
     * Call at the very end of {@code setupForm()} instead of the
     * repetitive pack / setLocationRelativeTo / setVisible triplet.
     */
    public static void finishSetup(JDialog dialog) {
        dialog.pack();
        dialog.setLocationRelativeTo(dialog.getOwner());
        dialog.setVisible(true);
    }
}

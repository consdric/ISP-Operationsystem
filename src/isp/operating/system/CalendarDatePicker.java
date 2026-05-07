package isp.operating.system;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class CalendarDatePicker extends JPanel {
    private JPopupMenu calendarPopup;
    private JLabel monthYearLabel;
    private JPanel daysPanel;
    private Calendar cal;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    private static final String[] BULAN = {
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };
    private static final String[] HARI = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};

    public CalendarDatePicker() {
        this(null);
    }

    public CalendarDatePicker(Date value) {
        cal = Calendar.getInstance();
        if (value != null) cal.setTime(value);
        initComponents();
        myInit();
    }

    private void myInit() {
        setOpaque(false);

        dateField.setText(sdf.format(cal.getTime()));
        dateField.setEditable(false);
        dateField.setFont(DesignConstants.FONT_BODY);
        dateField.setBackground(DesignConstants.SURFACE_COLOR);
        dateField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DesignConstants.INPUT_BORDER), new EmptyBorder(6, 8, 6, 8)));

        btnCal.setFont(new Font("SansSerif", Font.PLAIN, 16));
        btnCal.setBackground(DesignConstants.SURFACE_COLOR);
        btnCal.setBorder(BorderFactory.createLineBorder(DesignConstants.INPUT_BORDER));
        btnCal.setFocusPainted(false);
        btnCal.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCal.setOpaque(true);
        
        btnCal.addActionListener(e -> {
            try { cal.setTime(sdf.parse(dateField.getText())); } catch (Exception ex) { cal = Calendar.getInstance(); }
            refreshCalendar();
            calendarPopup.show(btnCal, 0, btnCal.getHeight() + 2);
        });

        buildCalendarPopup();
    }

    public String getText() { return dateField.getText(); }
    
    public void setDate(Date date) {
        if (date != null) {
            cal.setTime(date);
            dateField.setText(sdf.format(date));
        }
    }

    private void buildCalendarPopup() {
        calendarPopup = new JPopupMenu();
        calendarPopup.setBackground(DesignConstants.SURFACE_COLOR);
        calendarPopup.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DesignConstants.BORDER_COLOR, 1), new EmptyBorder(8, 8, 8, 8)));
        calendarPopup.setLayout(new BorderLayout(0, 8));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JButton btnPrev = makeNavBtn("\u25C0");
        btnPrev.addActionListener(e -> { cal.add(Calendar.MONTH, -1); refreshCalendar(); });
        JButton btnNext = makeNavBtn("\u25B6");
        btnNext.addActionListener(e -> { cal.add(Calendar.MONTH, 1); refreshCalendar(); });

        monthYearLabel = new JLabel("", SwingConstants.CENTER);
        monthYearLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        monthYearLabel.setForeground(DesignConstants.TEXT_COLOR);

        header.add(btnPrev, BorderLayout.WEST);
        header.add(monthYearLabel, BorderLayout.CENTER);
        header.add(btnNext, BorderLayout.EAST);
        calendarPopup.add(header, BorderLayout.NORTH);

        daysPanel = new JPanel(new GridLayout(0, 7, 2, 2));
        daysPanel.setOpaque(false);
        calendarPopup.add(daysPanel, BorderLayout.CENTER);
        refreshCalendar();
    }

    private JButton makeNavBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setForeground(DesignConstants.TEXT_MUTED);
        btn.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(false);
        return btn;
    }

    private void refreshCalendar() {
        daysPanel.removeAll();
        monthYearLabel.setText(BULAN[cal.get(Calendar.MONTH)] + " " + cal.get(Calendar.YEAR));

        for (String h : HARI) {
            JLabel lbl = new JLabel(h, SwingConstants.CENTER);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
            lbl.setForeground(DesignConstants.TEXT_MUTED);
            daysPanel.add(lbl);
        }

        Calendar today = Calendar.getInstance();
        Calendar temp = (Calendar) cal.clone();
        temp.set(Calendar.DAY_OF_MONTH, 1);
        int dow = temp.get(Calendar.DAY_OF_WEEK);
        int offset = (dow == Calendar.SUNDAY) ? 6 : dow - Calendar.MONDAY;
        for (int i = 0; i < offset; i++) daysPanel.add(new JLabel(""));

        boolean isToday = cal.get(Calendar.MONTH) == today.get(Calendar.MONTH) && cal.get(Calendar.YEAR) == today.get(Calendar.YEAR);

        for (int d = 1; d <= temp.getActualMaximum(Calendar.DAY_OF_MONTH); d++) {
            int day = d;
            JButton dayBtn = new JButton(String.valueOf(d));
            dayBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
            dayBtn.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            dayBtn.setFocusPainted(false);
            dayBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            dayBtn.setOpaque(true);

            boolean todayFlag = isToday && d == today.get(Calendar.DAY_OF_MONTH);
            if (todayFlag) {
                dayBtn.setBackground(DesignConstants.PRIMARY_BLUE);
                dayBtn.setForeground(Color.WHITE);
                dayBtn.setFont(dayBtn.getFont().deriveFont(Font.BOLD));
            } else {
                dayBtn.setBackground(DesignConstants.SURFACE_COLOR);
                dayBtn.setForeground(DesignConstants.TEXT_COLOR);
            }

            dayBtn.addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { if (!todayFlag) dayBtn.setBackground(DesignConstants.SELECTION_BG); }
                @Override public void mouseExited(MouseEvent e) { if (!todayFlag) dayBtn.setBackground(DesignConstants.SURFACE_COLOR); }
            });
            dayBtn.addActionListener(e -> { cal.set(Calendar.DAY_OF_MONTH, day); dateField.setText(sdf.format(cal.getTime())); calendarPopup.setVisible(false); });
            daysPanel.add(dayBtn);
        }
        calendarPopup.revalidate();
        calendarPopup.pack();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        dateField = new javax.swing.JTextField();
        btnCal = new javax.swing.JButton();

        dateField.setPreferredSize(new java.awt.Dimension(262, 36));

        btnCal.setText("\uD83D\uDCC5");
        btnCal.setPreferredSize(new java.awt.Dimension(36, 36));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(dateField, javax.swing.GroupLayout.DEFAULT_SIZE, 262, Short.MAX_VALUE)
                .addGap(0, 0, 0)
                .addComponent(btnCal, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(dateField, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(btnCal, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCal;
    private javax.swing.JTextField dateField;
    // End of variables declaration//GEN-END:variables
}

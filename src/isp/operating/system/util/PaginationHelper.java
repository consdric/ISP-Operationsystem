package isp.operating.system.util;

import javax.swing.JButton;

/**
 * Stateless page-calculation helpers used by every list panel.
 * <p>
 * Each panel keeps its own {@code currentPage}, {@code list}, and {@code ROWS_PER_PAGE}
 * fields.  These methods just do the maths so the same formulas aren't
 * copy-pasted six times.
 */
public final class PaginationHelper {

    private PaginationHelper() {
    }

    /** Total number of pages for the given list size. */
    public static int totalPages(int listSize, int rowsPerPage) {
        return Math.max(1, (int) Math.ceil((double) listSize / rowsPerPage));
    }

    /** Clamp {@code page} into [1 … totalPages]. */
    public static int clampPage(int page, int totalPages) {
        return Math.max(1, Math.min(page, totalPages));
    }

    /** First data-index for the given page (0-based). */
    public static int startIndex(int page, int rowsPerPage) {
        return (page - 1) * rowsPerPage;
    }

    /** Last data-index for the given page (exclusive). */
    public static int endIndex(int page, int rowsPerPage, int listSize) {
        return Math.min(startIndex(page, rowsPerPage) + rowsPerPage, listSize);
    }

    /** One-line enable/disable of prev / next buttons. */
    public static void updateButtons(JButton prev, JButton next, int currentPage, int totalPages) {
        prev.setEnabled(currentPage > 1);
        next.setEnabled(currentPage < totalPages);
    }

    /**
     * Standard page-info text e.g.
     * "Menampilkan 1-15 dari 42 data  |  Halaman 1 / 3"
     */
    public static String pageInfoText(int startIdx, int endIdx, int listSize,
                                      int currentPage, int totalPages) {
        int firstRow = listSize == 0 ? 0 : startIdx + 1;
        return "Menampilkan " + firstRow + "-" + endIdx + " dari " + listSize
            + " data  |  Halaman " + currentPage + " / " + totalPages;
    }
}

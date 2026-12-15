package com.factory.gui;

import javax.swing.JTable;
import javax.swing.table.JTableHeader;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;

public final class GuiUtils {
    private GuiUtils() {
    }

    /**
     * Рекурсивно задаёт компонентам шрифт базового размера.
     */
    public static void scaleFonts(Component component, float baseSize) {
        Font current = component.getFont();
        if (current != null) {
            component.setFont(current.deriveFont(baseSize));
        }
        if (component instanceof JTable table) {
            Font base = table.getFont();
            JTableHeader header = table.getTableHeader();
            if (header != null) {
                header.setFont(base.deriveFont(Font.BOLD, baseSize));
            }
            table.setRowHeight(Math.max(32, Math.round(baseSize * 2f)));
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                scaleFonts(child, baseSize);
            }
        }
    }
}

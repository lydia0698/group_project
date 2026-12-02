package view.components;

import view.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;
import java.awt.Dimension;

/** JTable configured with the shared inventory/dashboard appearance. */
public class StyledTable extends JTable {

    private static final int HEADER_HEIGHT = 44;

    public StyledTable(TableModel model) {
        super(model);
        setFont(UITheme.BODY_FONT);
        setForeground(UITheme.TEXT_PRIMARY);
        setBackground(UITheme.CARD_BG);
        setSelectionBackground(UITheme.SELECTED_BG);
        setSelectionForeground(UITheme.TEXT_PRIMARY);
        setRowHeight(UITheme.TABLE_ROW_HEIGHT);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(UITheme.BORDER);
        setIntercellSpacing(new Dimension(0, 1));
        setFillsViewportHeight(true);
        setBorder(BorderFactory.createEmptyBorder());

        JTableHeader header = getTableHeader();
        header.setFont(UITheme.BUTTON_FONT);
        header.setForeground(UITheme.TEXT_PRIMARY);
        header.setBackground(UITheme.SIDEBAR_BG);
        header.setPreferredSize(new Dimension(0, HEADER_HEIGHT));
        header.setReorderingAllowed(false);
    }
}

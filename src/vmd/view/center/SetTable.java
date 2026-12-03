package vmd.view.center;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// 표(JTable) 모양을 한곳에서 맞춘다.
// 도서관리 코드는 패널마다 같은 설정 코드를 반복했는데, 여기서는 메서드 하나로 재사용한다.
public class SetTable {

    // 셀을 직접 고칠 수 없는 표 모델
    public static DefaultTableModel createModel(String[] header) {
        return new DefaultTableModel(header, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable createTable(DefaultTableModel model, int[] widths, int[] centerColumns) {
        JTable table = new JTable(model);

        // 글꼴 및 행 높이
        table.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        table.setRowHeight(28);

        // 헤더 설정
        table.getTableHeader().setFont(new Font("맑은 고딕", Font.BOLD, 13));
        table.getTableHeader().setPreferredSize(new Dimension(0, 32));
        table.getTableHeader().setReorderingAllowed(false);

        // 한 번에 한 행만 선택
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 컬럼 너비
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // 가운데 정렬
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i : centerColumns) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        table.setFillsViewportHeight(true);
        return table;
    }
}

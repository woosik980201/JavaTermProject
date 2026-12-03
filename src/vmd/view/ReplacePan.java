package vmd.view;

import vmd.domain.ComboItem;
import vmd.domain.Placement;
import vmd.view.center.SetTable;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

// 탭 3. 상품 교체: 현재 착장 중 하나를 골라 새 상품으로 교체한다. (트랜잭션)
public class ReplacePan extends JPanel {

    // DB의 CHECK 제약조건과 같은 값 목록
    private static final String[] FIT_PARTS = {"상의", "하의", "아우터", "원피스", "신발", "액세서리"};
    private static final String[] END_REASONS = {"라스트피스", "시즌종료", "연출변경", "상품손상", "기타"};

    // 상단: 매장 → 마네킹 선택
    private final JComboBox<ComboItem> comboStore = new JComboBox<>();
    private final JComboBox<ComboItem> comboMannequin = new JComboBox<>();

    // 가운데: 현재 착장
    private final String[] tableHeader = {
            "배치ID", "착장부위", "상품ID", "상품코드", "스타일명", "색상", "사이즈", "착장 시작"
    };
    private final DefaultTableModel model = SetTable.createModel(tableHeader);
    private final JTable table;

    // 하단: 교체 입력
    private final JTextField tfSelected = new JTextField(20);
    private final JComboBox<ComboItem> comboNewProduct = new JComboBox<>();
    private final JComboBox<String> comboFitPart = new JComboBox<>(FIT_PARTS);
    private final JComboBox<String> comboEndReason = new JComboBox<>(END_REASONS);
    private final JTextField tfTaskDesc = new JTextField(30);
    private final JButton btnReplace = new JButton("교체");

    // 선택한 행의 배치ID와 상품ID (화면 표시용 텍스트와 따로 보관)
    private String selectedPlacementId = "";
    private String selectedProductId = "";

    public ReplacePan() {
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 상단
        JPanel panN = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        comboStore.setPreferredSize(new Dimension(160, 28));
        comboMannequin.setPreferredSize(new Dimension(260, 28));
        panN.add(new JLabel("매장"));
        panN.add(comboStore);
        panN.add(new JLabel("마네킹"));
        panN.add(comboMannequin);
        add(panN, BorderLayout.NORTH);

        // 가운데
        table = SetTable.createTable(model,
                new int[]{70, 80, 70, 130, 160, 90, 70, 150},
                new int[]{0, 1, 2, 5, 6, 7});

        // 교체할 배치를 고르면 착장부위를 기존 값으로 맞춰 둔다. (같은 자리에 새 상품을 입히는 경우가 많음)
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row < 0) return;

                selectedPlacementId = String.valueOf(model.getValueAt(row, 0));
                selectedProductId = String.valueOf(model.getValueAt(row, 2));
                tfSelected.setText(selectedPlacementId + "  " + model.getValueAt(row, 4)
                        + " / " + model.getValueAt(row, 5));
                comboFitPart.setSelectedItem(model.getValueAt(row, 1));
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("현재 착장 (교체할 배치를 선택하세요)"));
        add(scroll, BorderLayout.CENTER);

        // 하단
        JPanel panS = new JPanel(new GridBagLayout());
        panS.setBorder(BorderFactory.createTitledBorder("상품 교체"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        tfSelected.setEditable(false);

        addField(panS, gbc, 0, 0, "교체할 배치", tfSelected);
        addField(panS, gbc, 2, 0, "새 상품", comboNewProduct);
        addField(panS, gbc, 0, 1, "착장부위", comboFitPart);
        addField(panS, gbc, 2, 1, "종료 사유", comboEndReason);
        addField(panS, gbc, 0, 2, "작업 내용", tfTaskDesc);

        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        btnReplace.setPreferredSize(new Dimension(200, 32));
        panS.add(btnReplace, gbc);

        add(panS, BorderLayout.SOUTH);
    }

    private void addField(JPanel form, GridBagConstraints gbc, int x, int y,
                          String label, JComponent field) {
        gbc.gridwidth = 1;
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = 0;
        form.add(new JLabel(label), gbc);

        gbc.gridx = x + 1;
        gbc.weightx = 1;
        field.setPreferredSize(new Dimension(260, 28));
        form.add(field, gbc);
    }

    public void setCurrentList(ArrayList<Placement> list) {
        model.setRowCount(list.size());

        for (int i = 0; i < list.size(); i++) {
            Placement p = list.get(i);
            model.setValueAt(p.getPlacementId(), i, 0);
            model.setValueAt(p.getFitPart(), i, 1);
            model.setValueAt(p.getProductId(), i, 2);
            model.setValueAt(p.getProductCode(), i, 3);
            model.setValueAt(p.getStyleName(), i, 4);
            model.setValueAt(p.getColor(), i, 5);
            model.setValueAt(p.getProductSize(), i, 6);
            model.setValueAt(p.getStartDate(), i, 7);
        }

        // 목록이 바뀌면 이전 선택은 지운다.
        clearSelection();
    }

    public void setProductList(ArrayList<ComboItem> productList) {
        comboNewProduct.removeAllItems();
        for (ComboItem item : productList) {
            comboNewProduct.addItem(item);
        }
    }

    public void clearSelection() {
        selectedPlacementId = "";
        selectedProductId = "";
        tfSelected.setText("");
        tfTaskDesc.setText("");
        table.clearSelection();
    }

    public String getSelectedPlacementId() {
        return selectedPlacementId;
    }

    public String getSelectedProductId() {
        return selectedProductId;
    }

    public ComboItem getNewProduct() {
        return (ComboItem) comboNewProduct.getSelectedItem();
    }

    public String getFitPart() {
        return (String) comboFitPart.getSelectedItem();
    }

    public String getEndReason() {
        return (String) comboEndReason.getSelectedItem();
    }

    public String getTaskDesc() {
        return tfTaskDesc.getText().trim();
    }

    public JComboBox<ComboItem> getComboStore() {
        return comboStore;
    }

    public JComboBox<ComboItem> getComboMannequin() {
        return comboMannequin;
    }

    public JButton getBtnReplace() {
        return btnReplace;
    }
}

package vmd.view;

import vmd.domain.ComboItem;
import vmd.domain.Product;
import vmd.view.center.SetTable;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

// 탭 1. 상품(SKU) 관리: 검색(R), 추가(C), 수정(U), 삭제(D)
public class ProductPan extends JPanel {

    // 상단 검색 영역
    private final JTextField searchField = new JTextField(20);
    private final JComboBox<String> searchCombo =
            new JComboBox<>(new String[]{"상품코드", "스타일명", "색상"});
    private final JButton btnSearch = new JButton("검색");
    private final JButton btnShowAll = new JButton("전체보기");

    // 가운데 목록
    private final String[] tableHeader = {
            "상품ID", "상품코드", "스타일코드", "스타일명", "브랜드", "색상", "사이즈"
    };
    private final DefaultTableModel model = SetTable.createModel(tableHeader);
    private final JTable table;

    // 하단 입력 영역
    private final JTextField tfProductId = new JTextField(15);
    private final JTextField tfProductCode = new JTextField(15);
    private final JComboBox<ComboItem> comboStyle = new JComboBox<>();
    private final JTextField tfColor = new JTextField(15);
    private final JTextField tfSize = new JTextField(15);

    private final JButton btnInsert = new JButton("추가");
    private final JButton btnUpdate = new JButton("수정");
    private final JButton btnDelete = new JButton("삭제");
    private final JButton btnClear = new JButton("입력 초기화");

    public ProductPan() {
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 상단: 검색
        JPanel panN = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        panN.add(new JLabel("검색어:"));
        panN.add(searchField);
        panN.add(searchCombo);
        panN.add(btnSearch);
        panN.add(btnShowAll);
        add(panN, BorderLayout.NORTH);

        // 가운데: 상품 목록
        table = SetTable.createTable(model,
                new int[]{70, 130, 90, 160, 130, 90, 70},
                new int[]{0, 2, 5, 6});

        // 목록에서 행을 클릭하면 입력칸에 채운다. (수정·삭제할 상품 선택)
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row < 0) return;

                tfProductId.setText(String.valueOf(model.getValueAt(row, 0)));
                tfProductCode.setText(String.valueOf(model.getValueAt(row, 1)));
                ComboItem.selectById(comboStyle, String.valueOf(model.getValueAt(row, 2)));
                tfColor.setText(String.valueOf(model.getValueAt(row, 5)));
                tfSize.setText(String.valueOf(model.getValueAt(row, 6)));

                // 상품ID는 기본키라 수정하지 않는다.
                tfProductId.setEditable(false);
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // 하단: 입력 폼과 버튼
        JPanel panS = new JPanel(new BorderLayout());
        panS.setBorder(BorderFactory.createTitledBorder("상품 정보 입력"));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addField(form, gbc, 0, 0, "상품ID", tfProductId);
        addField(form, gbc, 2, 0, "상품코드", tfProductCode);
        addField(form, gbc, 0, 1, "스타일", comboStyle);
        addField(form, gbc, 2, 1, "색상", tfColor);
        addField(form, gbc, 0, 2, "사이즈", tfSize);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        buttons.add(btnInsert);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        panS.add(form, BorderLayout.CENTER);
        panS.add(buttons, BorderLayout.SOUTH);
        add(panS, BorderLayout.SOUTH);

        // 입력 초기화는 이 화면 안에서만 처리하면 되므로 여기서 연결한다.
        btnClear.addActionListener(e -> clearForm());
    }

    // 라벨 + 입력칸 한 쌍을 폼에 배치
    private void addField(JPanel form, GridBagConstraints gbc, int x, int y,
                          String label, JComponent field) {
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = 0;
        form.add(new JLabel(label), gbc);

        gbc.gridx = x + 1;
        gbc.weightx = 1;
        field.setPreferredSize(new Dimension(220, 28));
        form.add(field, gbc);
    }

    public void setProductList(ArrayList<Product> productList) {
        model.setRowCount(productList.size());

        for (int i = 0; i < productList.size(); i++) {
            Product product = productList.get(i);

            model.setValueAt(product.getProductId(), i, 0);
            model.setValueAt(product.getProductCode(), i, 1);
            model.setValueAt(product.getStyleCode(), i, 2);
            model.setValueAt(product.getStyleName(), i, 3);
            model.setValueAt(product.getBrand(), i, 4);
            model.setValueAt(product.getColor(), i, 5);
            model.setValueAt(product.getProductSize(), i, 6);
        }
    }

    public void setStyleList(ArrayList<ComboItem> styleList) {
        comboStyle.removeAllItems();
        for (ComboItem item : styleList) {
            comboStyle.addItem(item);
        }
    }

    // 입력칸의 값으로 Product 객체를 만든다. 앞뒤 공백은 지운다.
    public Product getProduct() {
        Product product = new Product();
        product.setProductId(tfProductId.getText().trim());
        product.setProductCode(tfProductCode.getText().trim());
        product.setColor(tfColor.getText().trim());
        product.setProductSize(tfSize.getText().trim());

        ComboItem style = (ComboItem) comboStyle.getSelectedItem();
        product.setStyleCode(style == null ? "" : style.getId());

        return product;
    }

    // 목록에서 선택해 불러온 상품이 있는지 (수정·삭제는 선택한 상품에만)
    public boolean isSelectedMode() {
        return !tfProductId.isEditable();
    }

    public void clearForm() {
        tfProductId.setText("");
        tfProductCode.setText("");
        tfColor.setText("");
        tfSize.setText("");
        if (comboStyle.getItemCount() > 0) {
            comboStyle.setSelectedIndex(0);
        }
        tfProductId.setEditable(true);
        table.clearSelection();
    }

    public String getSearchWord() {
        return searchField.getText().trim();
    }

    public void clearSearchWord() {
        searchField.setText("");
    }

    public int getSearchIndex() {
        return searchCombo.getSelectedIndex();
    }

    public JButton getBtnSearch() {
        return btnSearch;
    }

    public JButton getBtnShowAll() {
        return btnShowAll;
    }

    public JButton getBtnInsert() {
        return btnInsert;
    }

    public JButton getBtnUpdate() {
        return btnUpdate;
    }

    public JButton getBtnDelete() {
        return btnDelete;
    }
}

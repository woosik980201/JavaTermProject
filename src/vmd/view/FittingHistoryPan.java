package vmd.view;

import vmd.domain.ComboItem;
import vmd.domain.Placement;
import vmd.view.center.SetTable;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

// 탭 2. 마네킹 착장 조회: 현재 착장(Q-02), 전체 이력(Q-03), 재착장 확인(Q-04)
public class FittingHistoryPan extends JPanel {

    // 상단: 매장 → 마네킹 선택
    private final JComboBox<ComboItem> comboStore = new JComboBox<>();
    private final JComboBox<ComboItem> comboMannequin = new JComboBox<>();

    // 가운데: 현재 착장 표
    private final String[] currentHeader = {
            "배치ID", "착장부위", "상품코드", "스타일명", "색상", "사이즈", "착장 시작"
    };
    private final DefaultTableModel currentModel = SetTable.createModel(currentHeader);

    // 가운데: 전체 이력 표
    private final String[] historyHeader = {
            "배치ID", "착장부위", "상품코드", "스타일명", "색상", "시작", "종료", "종료사유"
    };
    private final DefaultTableModel historyModel = SetTable.createModel(historyHeader);

    // 하단: 재착장 확인
    private final JComboBox<ComboItem> comboCandidate = new JComboBox<>();
    private final JButton btnCheck = new JButton("재착장 확인");
    private final JLabel lblResult = new JLabel("후보 상품을 고르고 재착장 확인을 누르세요.");

    public FittingHistoryPan() {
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

        // 가운데: 표 두 개를 위아래로
        JTable currentTable = SetTable.createTable(currentModel,
                new int[]{70, 80, 130, 160, 90, 70, 150},
                new int[]{0, 1, 4, 5, 6});
        JTable historyTable = SetTable.createTable(historyModel,
                new int[]{70, 80, 130, 160, 90, 150, 150, 90},
                new int[]{0, 1, 4, 5, 6, 7});

        JScrollPane currentScroll = new JScrollPane(currentTable);
        currentScroll.setBorder(BorderFactory.createTitledBorder("현재 착장"));
        JScrollPane historyScroll = new JScrollPane(historyTable);
        historyScroll.setBorder(BorderFactory.createTitledBorder("전체 착장 이력 (종료된 배치도 삭제하지 않고 보존)"));

        JPanel panC = new JPanel(new GridLayout(2, 1, 0, 10));
        panC.add(currentScroll);
        panC.add(historyScroll);
        add(panC, BorderLayout.CENTER);

        // 하단
        JPanel panS = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panS.setBorder(BorderFactory.createTitledBorder("재착장 확인: 이 상품을 이 마네킹에 입힌 적이 있나?"));
        comboCandidate.setPreferredSize(new Dimension(300, 28));
        panS.add(new JLabel("후보 상품"));
        panS.add(comboCandidate);
        panS.add(btnCheck);
        panS.add(lblResult);
        add(panS, BorderLayout.SOUTH);
    }

    public void setCurrentList(ArrayList<Placement> list) {
        currentModel.setRowCount(list.size());

        for (int i = 0; i < list.size(); i++) {
            Placement p = list.get(i);
            currentModel.setValueAt(p.getPlacementId(), i, 0);
            currentModel.setValueAt(p.getFitPart(), i, 1);
            currentModel.setValueAt(p.getProductCode(), i, 2);
            currentModel.setValueAt(p.getStyleName(), i, 3);
            currentModel.setValueAt(p.getColor(), i, 4);
            currentModel.setValueAt(p.getProductSize(), i, 5);
            currentModel.setValueAt(p.getStartDate(), i, 6);
        }
    }

    public void setHistoryList(ArrayList<Placement> list) {
        historyModel.setRowCount(list.size());

        for (int i = 0; i < list.size(); i++) {
            Placement p = list.get(i);
            historyModel.setValueAt(p.getPlacementId(), i, 0);
            historyModel.setValueAt(p.getFitPart(), i, 1);
            historyModel.setValueAt(p.getProductCode(), i, 2);
            historyModel.setValueAt(p.getStyleName(), i, 3);
            historyModel.setValueAt(p.getColor(), i, 4);
            historyModel.setValueAt(p.getStartDate(), i, 5);
            // 종료일이 없으면 지금 착장 중
            historyModel.setValueAt(p.getEndDate() == null ? "착장 중" : p.getEndDate(), i, 6);
            historyModel.setValueAt(p.getEndReason() == null ? "" : p.getEndReason(), i, 7);
        }
    }

    public void setCandidateList(ArrayList<ComboItem> productList) {
        comboCandidate.removeAllItems();
        for (ComboItem item : productList) {
            comboCandidate.addItem(item);
        }
    }

    public void setResultText(String text) {
        lblResult.setText(text);
    }

    public JComboBox<ComboItem> getComboStore() {
        return comboStore;
    }

    public JComboBox<ComboItem> getComboMannequin() {
        return comboMannequin;
    }

    public JComboBox<ComboItem> getComboCandidate() {
        return comboCandidate;
    }

    public JButton getBtnCheck() {
        return btnCheck;
    }
}

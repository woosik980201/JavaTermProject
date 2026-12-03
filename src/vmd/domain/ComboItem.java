package vmd.domain;

import javax.swing.JComboBox;

// 콤보박스 항목. 화면에는 이름을 보여 주고, 프로그램은 ID를 쓴다.
// 도서관리처럼 이름 → ID를 switch로 하드코딩하지 않기 위해 DB에서 읽어 만든다.
public class ComboItem {
    private final String id;
    private final String name;

    public ComboItem(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    // JComboBox는 항목의 toString() 결과를 화면에 표시한다.
    @Override
    public String toString() {
        return name;
    }

    // 콤보박스에서 ID가 같은 항목을 찾아 선택한다.
    public static void selectById(JComboBox<ComboItem> combo, String id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId().equals(id)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }
}

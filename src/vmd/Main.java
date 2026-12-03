package vmd;

import vmd.controller.VmdController;

import javax.swing.*;

// 프로그램 시작점
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new VmdController();
            } catch (RuntimeException e) {
                // 첫 화면을 만들 때 DB에 연결하지 못하면 이유를 보여 주고 끝낸다.
                String detail = e.getCause() == null ? "" : "\n\n" + e.getCause().getMessage();
                JOptionPane.showMessageDialog(null,
                        "DB에 연결하지 못했습니다. Oracle 실행 여부와 db.properties를 확인하세요."
                                + detail,
                        "시작 오류", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}

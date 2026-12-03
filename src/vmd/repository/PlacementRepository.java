package vmd.repository;

import vmd.domain.Placement;
import vmd.domain.ReuseResult;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// 상품 배치(착장) 조회와 상품 교체 트랜잭션: placement, vmd_task 테이블
public class PlacementRepository {

    // 화면에 보여 줄 날짜 형식
    private static final String DATE_FORMAT = "'YYYY-MM-DD HH24:MI'";

    // Q-02 특정 마네킹의 현재 착장 (종료일이 없는 배치)
    public ArrayList<Placement> selectCurrent(String fixtureId) {
        String sql =
                "SELECT p.placement_id, p.display_id, p.product_id, pr.product_code, " +
                        "st.style_name, pr.color, pr.product_size, p.fit_part, " +
                        "TO_CHAR(p.start_date, " + DATE_FORMAT + ") AS start_date, " +
                        "NULL AS end_date, NULL AS end_reason " +
                        "FROM placement p " +
                        "JOIN product pr ON p.product_id = pr.product_id " +
                        "JOIN style st ON pr.style_code = st.style_code " +
                        "WHERE p.fixture_id = ? AND p.end_date IS NULL " +
                        "ORDER BY p.fit_part, p.placement_id";
        return selectPlacements(sql, fixtureId);
    }

    // Q-03 특정 마네킹의 전체 착장 이력 (종료된 배치 포함)
    public ArrayList<Placement> selectHistory(String fixtureId) {
        String sql =
                "SELECT p.placement_id, p.display_id, p.product_id, pr.product_code, " +
                        "st.style_name, pr.color, pr.product_size, p.fit_part, " +
                        "TO_CHAR(p.start_date, " + DATE_FORMAT + ") AS start_date, " +
                        "TO_CHAR(p.end_date, " + DATE_FORMAT + ") AS end_date, " +
                        "p.end_reason " +
                        "FROM placement p " +
                        "JOIN product pr ON p.product_id = pr.product_id " +
                        "JOIN style st ON pr.style_code = st.style_code " +
                        "WHERE p.fixture_id = ? " +
                        "ORDER BY p.start_date, p.placement_id";
        return selectPlacements(sql, fixtureId);
    }

    // Q-04 후보 상품을 이 마네킹에 입힌 적이 있는지: SKU 기준과 스타일 기준
    public ReuseResult checkReuse(String fixtureId, String productId) {
        String sql =
                "SELECT " +
                        "CASE WHEN EXISTS (SELECT 1 FROM placement p " +
                        "WHERE p.fixture_id = ? AND p.product_id = c.product_id) " +
                        "THEN 'Y' ELSE 'N' END AS sku_used, " +
                        "CASE WHEN EXISTS (SELECT 1 FROM placement p " +
                        "JOIN product x ON p.product_id = x.product_id " +
                        "WHERE p.fixture_id = ? AND x.style_code = c.style_code) " +
                        "THEN 'Y' ELSE 'N' END AS style_used " +
                        "FROM product c " +
                        "WHERE c.product_id = ?";

        try (
                Connection con = JDBCConnector.getConnection();
                PreparedStatement pstmt = con.prepareStatement(sql)
        ) {
            pstmt.setString(1, fixtureId);
            pstmt.setString(2, fixtureId);
            pstmt.setString(3, productId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) {
                    return new ReuseResult(false, false);
                }
                return new ReuseResult(
                        rs.getString("sku_used").equals("Y"),
                        rs.getString("style_used").equals("Y")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("재착장 확인 실패", e);
        }
    }

    // 상품 교체: 아래 세 작업을 하나의 트랜잭션으로 처리한다.
    //   1) vmd_task에 '상품교체' 작업 추가        (C)
    //   2) 기존 배치에 종료일·종료작업·종료사유 기록 (U)
    //   3) 같은 마네킹에 새 배치 추가              (C)
    // 하나라도 실패하면 rollback해서 아무것도 바뀌지 않게 한다.
    // 기존 배치는 삭제하지 않고 '종료'로 남긴다. (BR-12 배치 이력 보존)
    // 반환값: {새 작업ID, 새 배치ID}
    public String[] replace(String oldPlacementId, String newProductId,
                            String fitPart, String endReason, String taskDesc) {

        try (Connection con = JDBCConnector.getConnection()) {

            // 자동 커밋을 끄면 commit()을 부르기 전까지 변경이 확정되지 않는다.
            con.setAutoCommit(false);

            try {
                // 0) 교체할 배치가 아직 현재 착장인지 확인하고, 디스플레이·집기 정보를 가져온다.
                String displayId;
                String fixtureId;
                String findSql =
                        "SELECT display_id, fixture_id FROM placement " +
                                "WHERE placement_id = ? AND end_date IS NULL";
                try (PreparedStatement pstmt = con.prepareStatement(findSql)) {
                    pstmt.setString(1, oldPlacementId);
                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("이미 종료되었거나 없는 배치입니다: " + oldPlacementId);
                        }
                        displayId = rs.getString("display_id");
                        fixtureId = rs.getString("fixture_id");
                    }
                }

                // 1) 상품교체 작업 추가. 새 배치와 같은 디스플레이의 작업이어야 한다. (복합 FK, BR-22)
                String taskId = nextId(con, "vmd_task", "task_id", "T");
                String taskSql =
                        "INSERT INTO vmd_task " +
                                "(task_id, display_id, task_type, task_desc, plan_date, done_date, status) " +
                                "VALUES (?, ?, '상품교체', ?, TRUNC(SYSDATE), SYSDATE, '완료')";
                try (PreparedStatement pstmt = con.prepareStatement(taskSql)) {
                    pstmt.setString(1, taskId);
                    pstmt.setString(2, displayId);
                    pstmt.setString(3, taskDesc);
                    pstmt.executeUpdate();
                }

                // 2) 기존 배치 종료
                String endSql =
                        "UPDATE placement " +
                                "SET end_date = SYSDATE, end_task_id = ?, end_reason = ? " +
                                "WHERE placement_id = ? AND end_date IS NULL";
                try (PreparedStatement pstmt = con.prepareStatement(endSql)) {
                    pstmt.setString(1, taskId);
                    pstmt.setString(2, endReason);
                    pstmt.setString(3, oldPlacementId);
                    if (pstmt.executeUpdate() != 1) {
                        throw new SQLException("기존 배치를 종료하지 못했습니다: " + oldPlacementId);
                    }
                }

                // 3) 새 배치 추가
                String placementId = nextId(con, "placement", "placement_id", "PL");
                String insertSql =
                        "INSERT INTO placement " +
                                "(placement_id, display_id, fixture_id, product_id, " +
                                "start_date, qty, fit_part, start_task_id) " +
                                "VALUES (?, ?, ?, ?, SYSDATE, 1, ?, ?)";
                try (PreparedStatement pstmt = con.prepareStatement(insertSql)) {
                    pstmt.setString(1, placementId);
                    pstmt.setString(2, displayId);
                    pstmt.setString(3, fixtureId);
                    pstmt.setString(4, newProductId);
                    pstmt.setString(5, fitPart);
                    pstmt.setString(6, taskId);
                    pstmt.executeUpdate();
                }

                con.commit();
                return new String[]{taskId, placementId};

            } catch (SQLException e) {
                // 중간에 실패하면 이 트랜잭션에서 한 작업을 모두 되돌린다.
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException("상품 교체 실패", e);
        }
    }

    // 다음 ID 만들기: 접두어 뒤 숫자의 최댓값 + 1 (예: T07 → T08, PL09 → PL10)
    // 시퀀스를 추가하지 않고 기존 스키마를 그대로 쓰기 위한 방법이다.
    // 문자열 MAX는 'T100'보다 'T99'를 크다고 보므로, 숫자로 바꿔 Java에서 비교한다.
    // 같은 트랜잭션(con) 안에서 실행한다.
    private String nextId(Connection con, String table, String column, String prefix)
            throws SQLException {
        String sql = "SELECT " + column + " FROM " + table;

        int max = 0;
        try (
                PreparedStatement pstmt = con.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()
        ) {
            while (rs.next()) {
                String id = rs.getString(1);
                if (id.startsWith(prefix)) {
                    try {
                        int number = Integer.parseInt(id.substring(prefix.length()));
                        if (number > max) max = number;
                    } catch (NumberFormatException e) {
                        // 규칙에 맞지 않는 ID(예: 'TEST')는 건너뛴다.
                    }
                }
            }
        }

        return prefix + String.format("%02d", max + 1);
    }

    // 배치 목록 조회 공통 처리
    private ArrayList<Placement> selectPlacements(String sql, String fixtureId) {
        ArrayList<Placement> placementList = new ArrayList<>();

        try (
                Connection con = JDBCConnector.getConnection();
                PreparedStatement pstmt = con.prepareStatement(sql)
        ) {
            pstmt.setString(1, fixtureId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Placement placement = new Placement();
                    placement.setPlacementId(rs.getString("placement_id"));
                    placement.setDisplayId(rs.getString("display_id"));
                    placement.setProductId(rs.getString("product_id"));
                    placement.setProductCode(rs.getString("product_code"));
                    placement.setStyleName(rs.getString("style_name"));
                    placement.setColor(rs.getString("color"));
                    placement.setProductSize(rs.getString("product_size"));
                    placement.setFitPart(rs.getString("fit_part"));
                    placement.setStartDate(rs.getString("start_date"));
                    placement.setEndDate(rs.getString("end_date"));
                    placement.setEndReason(rs.getString("end_reason"));

                    placementList.add(placement);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("착장 조회 실패", e);
        }

        return placementList;
    }
}

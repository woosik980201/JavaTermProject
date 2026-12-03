package vmd.repository;

import vmd.domain.ComboItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// 콤보박스에 넣을 목록 조회 (매장, 마네킹, 스타일, 상품)
public class LookupRepository {

    public ArrayList<ComboItem> selectStores() {
        String sql = "SELECT store_id, store_name FROM store ORDER BY store_id";
        return selectItems(sql, null);
    }

    // 매장 → 구역 → 집기 순서로 따라가서, 그 매장의 마네킹만 고른다.
    public ArrayList<ComboItem> selectMannequins(String storeId) {
        String sql =
                "SELECT f.fixture_id, f.fixture_name || ' (' || z.zone_name || ')' " +
                        "FROM fixture f " +
                        "JOIN zone z ON f.zone_id = z.zone_id " +
                        "WHERE z.store_id = ? AND f.fixture_type = '마네킹' " +
                        "ORDER BY f.fixture_id";
        return selectItems(sql, storeId);
    }

    public ArrayList<ComboItem> selectStyles() {
        String sql =
                "SELECT style_code, style_code || ' ' || style_name || ' (' || brand || ')' " +
                        "FROM style ORDER BY style_code";
        return selectItems(sql, null);
    }

    public ArrayList<ComboItem> selectProducts() {
        String sql =
                "SELECT pr.product_id, " +
                        "pr.product_id || ' ' || st.style_name || ' / ' || pr.color || ' / ' || pr.product_size " +
                        "FROM product pr " +
                        "JOIN style st ON pr.style_code = st.style_code " +
                        "ORDER BY pr.product_id";
        return selectItems(sql, null);
    }

    // 첫 번째 컬럼은 ID, 두 번째 컬럼은 화면에 보일 이름
    private ArrayList<ComboItem> selectItems(String sql, String param) {
        ArrayList<ComboItem> items = new ArrayList<>();

        try (
                Connection con = JDBCConnector.getConnection();
                PreparedStatement pstmt = con.prepareStatement(sql)
        ) {
            if (param != null) {
                pstmt.setString(1, param);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new ComboItem(rs.getString(1), rs.getString(2)));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("목록 조회 실패", e);
        }

        return items;
    }
}

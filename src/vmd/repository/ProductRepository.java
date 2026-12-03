package vmd.repository;

import vmd.domain.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// 상품(SKU) CRUD: product 테이블
public class ProductRepository {

    // 검색 콤보박스 순서: 상품코드, 스타일명, 색상
    // 사용자가 입력하는 값은 ?로 넘기고, 컬럼 이름은 이 배열에서만 고른다. (SQL 인젝션 방지)
    private final String[] columnNames = {"pr.product_code", "st.style_name", "pr.color"};

    public ArrayList<Product> select(String searchWord, int selectedIndex) {
        ArrayList<Product> productList = new ArrayList<>();

        String sql =
                "SELECT pr.product_id, pr.product_code, pr.style_code, st.style_name, " +
                        "st.brand, pr.color, pr.product_size " +
                        "FROM product pr " +
                        "JOIN style st ON pr.style_code = st.style_code " +
                        "WHERE " + columnNames[selectedIndex] + " LIKE ? " +
                        "ORDER BY pr.product_id";

        try (
                Connection con = JDBCConnector.getConnection();
                PreparedStatement pstmt = con.prepareStatement(sql)
        ) {
            pstmt.setString(1, "%" + searchWord + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Product product = new Product();
                    product.setProductId(rs.getString("product_id"));
                    product.setProductCode(rs.getString("product_code"));
                    product.setStyleCode(rs.getString("style_code"));
                    product.setStyleName(rs.getString("style_name"));
                    product.setBrand(rs.getString("brand"));
                    product.setColor(rs.getString("color"));
                    product.setProductSize(rs.getString("product_size"));

                    productList.add(product);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("상품 조회 실패", e);
        }

        return productList;
    }

    public int insert(Product product) {
        String sql =
                "INSERT INTO product " +
                        "(product_id, product_code, style_code, color, product_size) " +
                        "VALUES (?, ?, ?, ?, ?)";

        try (
                Connection con = JDBCConnector.getConnection();
                PreparedStatement pstmt = con.prepareStatement(sql)
        ) {
            pstmt.setString(1, product.getProductId());
            pstmt.setString(2, product.getProductCode());
            pstmt.setString(3, product.getStyleCode());
            pstmt.setString(4, product.getColor());
            pstmt.setString(5, product.getProductSize());

            return pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("상품 등록 실패", e);
        }
    }

    public int update(Product product) {
        String sql =
                "UPDATE product SET product_code = ?, style_code = ?, color = ?, product_size = ? " +
                        "WHERE product_id = ?";

        try (
                Connection con = JDBCConnector.getConnection();
                PreparedStatement pstmt = con.prepareStatement(sql)
        ) {
            pstmt.setString(1, product.getProductCode());
            pstmt.setString(2, product.getStyleCode());
            pstmt.setString(3, product.getColor());
            pstmt.setString(4, product.getProductSize());
            pstmt.setString(5, product.getProductId());

            return pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("상품 수정 실패", e);
        }
    }

    public int delete(String productId) {
        String sql = "DELETE FROM product WHERE product_id = ?";

        try (
                Connection con = JDBCConnector.getConnection();
                PreparedStatement pstmt = con.prepareStatement(sql)
        ) {
            pstmt.setString(1, productId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("상품 삭제 실패", e);
        }
    }

    // 상품ID가 이미 있는지 확인 (등록 전 검사)
    public boolean existsId(String productId) {
        String sql = "SELECT COUNT(*) FROM product WHERE product_id = ?";
        return count(sql, productId) > 0;
    }

    // 중복 검사는 두 제약조건에 맞춰 따로 한다. 어느 조건에 걸렸는지 화면에서 구분해 안내하기 위해서다.
    // 수정할 때는 자기 자신(product_id <> ?)을 비교 대상에서 뺀다.
    // 반환값: 겹치는 다른 상품의 ID, 없으면 null

    // uq_product_code: 다른 상품과 상품코드가 같은지
    public String findSameCode(Product product) {
        String sql =
                "SELECT product_id FROM product " +
                        "WHERE product_id <> ? AND product_code = ?";
        return findOtherId(sql, new String[]{product.getProductId(), product.getProductCode()});
    }

    // uq_product_sku: 다른 상품과 스타일·색상·사이즈 조합이 같은지
    public String findSameSku(Product product) {
        String sql =
                "SELECT product_id FROM product " +
                        "WHERE product_id <> ? AND style_code = ? AND color = ? AND product_size = ?";
        return findOtherId(sql, new String[]{product.getProductId(), product.getStyleCode(),
                product.getColor(), product.getProductSize()});
    }

    // ? 자리에 values를 순서대로 넣고, 찾은 첫 상품ID를 돌려준다.
    private String findOtherId(String sql, String[] values) {
        try (
                Connection con = JDBCConnector.getConnection();
                PreparedStatement pstmt = con.prepareStatement(sql)
        ) {
            for (int i = 0; i < values.length; i++) {
                pstmt.setString(i + 1, values[i]);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("상품 중복 확인 실패", e);
        }
    }

    // 이 상품의 배치 이력 건수. 이력이 있으면 삭제하지 않는다. (BR-12 배치 이력 보존)
    public int countPlacements(String productId) {
        String sql = "SELECT COUNT(*) FROM placement WHERE product_id = ?";
        return count(sql, productId);
    }

    // COUNT(*) 쿼리 공통 처리
    private int count(String sql, String value) {
        try (
                Connection con = JDBCConnector.getConnection();
                PreparedStatement pstmt = con.prepareStatement(sql)
        ) {
            pstmt.setString(1, value);

            try (ResultSet rs = pstmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("건수 조회 실패", e);
        }
    }
}

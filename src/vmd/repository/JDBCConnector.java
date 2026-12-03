package vmd.repository;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class JDBCConnector {

    // 접속 정보는 코드에 쓰지 않고 프로젝트 폴더의 db.properties에서 읽는다.
    // (저장소가 Public이라 비밀번호가 GitHub에 올라가지 않게 하기 위해)
    private static final String CONFIG_FILE = "db.properties";

    private static String driver;
    private static String url;
    private static String user;
    private static String password;

    // db.properties를 한 번만 읽어 둔다. 형식: key=value
    private static void loadConfig() throws SQLException {
        if (url != null) return;

        try (BufferedReader br = new BufferedReader(new FileReader(CONFIG_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                int idx = line.indexOf('=');
                if (idx < 0) continue;

                String key = line.substring(0, idx).trim();
                String value = line.substring(idx + 1).trim();

                switch (key) {
                    case "driver":
                        driver = value;
                        break;
                    case "url":
                        url = value;
                        break;
                    case "user":
                        user = value;
                        break;
                    case "password":
                        password = value;
                        break;
                }
            }
        } catch (IOException e) {
            throw new SQLException(
                    "db.properties 파일을 읽지 못했습니다. "
                            + "db.properties.example을 복사해 db.properties를 만드세요.", e);
        }

        if (url == null || user == null) {
            throw new SQLException("db.properties에 url 또는 user가 없습니다.");
        }
    }

    // 수업 코드와 달리 실패하면 null 대신 예외를 던진다.
    // null을 돌려주면 나중에 다른 곳에서 NullPointerException이 나서 원인을 찾기 어렵기 때문이다.
    public static Connection getConnection() throws SQLException {
        loadConfig();

        try {
            // 1. JDBC 드라이버 로드
            if (driver != null) {
                Class.forName(driver);
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("JDBC 드라이버를 찾을 수 없습니다. ojdbc11.jar 설정을 확인하세요.", e);
        }

        // 2. 데이터베이스 연결
        return DriverManager.getConnection(url, user, password);
    }

    // 1단계 연결 테스트용
    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            System.out.println("Connection succeeded: " + con.getMetaData().getURL());
        } catch (SQLException e) {
            System.out.println("Connection failed");
            System.out.println(e.getMessage());
        }
    }
}

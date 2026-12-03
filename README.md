# VMD 마네킹 착장 관리 프로그램

Java 기초 기말과제(JDBC 프로젝트). DB 기말과제에서 설계한 **VMD 시즌 디스플레이 운영 관리 시스템**(Oracle, 테이블 12개)을 Java Swing 화면과 연결했다.

편집샵에서는 마네킹 상품이 팔리면(라스트피스) 급하게 다른 상품으로 바꿔 입히는데, 이때 "**이 상품을 이 마네킹에 입힌 적이 있나?**"를 바로 알기 어렵다. 이 프로그램은 착장 이력을 지우지 않고 쌓아 두고, 교체할 때 재착장 여부를 알려 준다.

## 기능

| 탭 | 기능 | CRUD |
|---|---|---|
| 상품 관리 | 상품(SKU) 검색·추가·수정·삭제. 착장 이력이 있는 상품은 삭제하지 않음 | C R U D |
| 마네킹 착장 조회 | 매장 → 마네킹 선택, 현재 착장·전체 이력, 후보 상품 재착장 확인(SKU 기준 / 스타일 기준) | R |
| 상품 교체 | 현재 착장 하나를 새 상품으로 교체. 작업 추가 + 기존 배치 종료 + 새 배치 추가를 **한 트랜잭션**으로 처리 | C U |

배치(착장) 기록은 삭제 기능을 두지 않았다. 기록을 지우는 대신 종료일과 종료 사유를 남기는 것이 이 설계의 핵심 규칙이다(BR-12).

## 구조

```text
src/vmd/
├── Main.java                      프로그램 시작
├── domain/                        데이터 객체 (Product, Placement, ComboItem, ReuseResult)
├── repository/                    DB 처리 (JDBCConnector, ProductRepository, PlacementRepository, LookupRepository)
├── controller/VmdController.java  화면 이벤트 → repository 호출 → 화면 갱신
└── view/                          탭 화면 (ProductPan, FittingHistoryPan, ReplacePan, center/)
sql/setup/                         테이블 삭제·생성·샘플 데이터 스크립트
sql/VMD_export.sql                 SQL Developer 데이터베이스 익스포트 (DDL + 데이터, 제출용)
report/                            보고서 PDF·원본(HTML)·실행 화면 캡처
```

보고서: [report/VMD_마네킹착장관리_2601110289_박우식.pdf](report/VMD_마네킹착장관리_2601110289_박우식.pdf)

## 실행 방법

1. **DB 준비**: SQL Developer에서 `c##dbsoft` 계정으로 접속해 `sql/setup/00_drop_tables.sql` → `01_create_tables.sql` → `02_insert_data.sql` 순서로 실행한다. (00은 처음 만들 때는 오류가 나도 괜찮다.)
2. **IntelliJ 설정**: 이 폴더를 IntelliJ로 연다. File → Project Structure → Modules → Dependencies에 `ojdbc11.jar`를 추가한다(작성자 PC에서는 `D:\SQLD\ojdbc11-full\ojdbc11.jar`). JDK는 21을 선택한다. jar 파일은 저장소에 올리지 않는다.
3. **접속 정보**: `db.properties.example`을 복사해 같은 위치에 `db.properties`로 저장하고 비밀번호를 채운다. `db.properties`는 `.gitignore`에 있어 GitHub에 올라가지 않는다.
4. **연결 테스트**: `vmd.repository.JDBCConnector`의 `main`을 실행해 `Connection succeeded`가 나오는지 확인한다.
5. **프로그램 실행**: `vmd.Main`을 실행한다.

## 개발 환경

JDK 21, Oracle Database XE, ojdbc11, IntelliJ IDEA, Swing

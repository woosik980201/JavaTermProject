-- 샘플 데이터: 매장, 브랜드, 직원은 모두 가상의 정보다.
-- 날짜는 TO_DATE로 시각까지 입력한다.

INSERT INTO store VALUES ('S01', '성수 편집샵', '서울 성동구', '운영');
INSERT INTO store VALUES ('S02', '한남 편집샵', '서울 용산구', '운영');

INSERT INTO season VALUES ('SS01', '2026 FW', '가을 레이어링',
    TO_DATE('2026-09-01', 'YYYY-MM-DD'), TO_DATE('2027-03-01', 'YYYY-MM-DD'));

INSERT INTO style VALUES ('ST001', 'NOMAD STUDIO', '니트 가디건', '상의');
INSERT INTO style VALUES ('ST002', 'NOMAD STUDIO', '와이드 슬랙스', '하의');
INSERT INTO style VALUES ('ST003', 'MONO ATELIER', '울 코트', '아우터');
INSERT INTO style VALUES ('ST004', 'MONO ATELIER', '레더 토트백', '가방');
INSERT INTO style VALUES ('ST005', 'NOMAD STUDIO', '옥스퍼드 셔츠', '상의');
INSERT INTO style VALUES ('ST006', 'MONO ATELIER', '린넨 스카프', '액세서리');

INSERT INTO employee VALUES ('E01', '김현우', '본사', 'VMD담당자');
INSERT INTO employee VALUES ('E02', '이서연', '성수 편집샵', '매장직원');
INSERT INTO employee VALUES ('E03', '박지훈', '성수 편집샵', '매장직원');

INSERT INTO zone VALUES ('Z01', 'S01', '쇼윈도', 'VP');
INSERT INTO zone VALUES ('Z02', 'S01', '중앙 테이블', 'PP');
INSERT INTO zone VALUES ('Z03', 'S01', '벽면 행거', 'IP');
INSERT INTO zone VALUES ('Z04', 'S02', '쇼윈도', 'VP');

-- P001과 P002는 같은 스타일(ST001)의 다른 색상이다.
INSERT INTO product VALUES ('P001', 'ST001-IV-M', 'ST001', '아이보리', 'M');
INSERT INTO product VALUES ('P002', 'ST001-CH-M', 'ST001', '차콜', 'M');
INSERT INTO product VALUES ('P003', 'ST002-BK-30', 'ST002', '블랙', '30');
INSERT INTO product VALUES ('P004', 'ST003-CM-M', 'ST003', '카멜', 'M');
INSERT INTO product VALUES ('P005', 'ST004-BK-F', 'ST004', '블랙', 'FREE');
INSERT INTO product VALUES ('P006', 'ST005-WH-M', 'ST005', '화이트', 'M');
INSERT INTO product VALUES ('P007', 'ST005-BL-M', 'ST005', '블루', 'M');
INSERT INTO product VALUES ('P008', 'ST006-BE-F', 'ST006', '베이지', 'FREE');

INSERT INTO fixture VALUES ('F01', 'Z01', '마네킹', '쇼윈도 마네킹 A');
INSERT INTO fixture VALUES ('F02', 'Z01', '마네킹', '쇼윈도 마네킹 B');
INSERT INTO fixture VALUES ('F03', 'Z03', '행거', '벽면 행거 1');
INSERT INTO fixture VALUES ('F04', 'Z02', '선반', '중앙 선반');
INSERT INTO fixture VALUES ('F05', 'Z04', '마네킹', '한남 쇼윈도 마네킹');

-- D01이 끝나는 시각과 D02가 시작하는 시각이 같다 (시작 포함, 종료 제외 기준이므로 충돌 아님).
INSERT INTO display VALUES ('D01', 'Z01', 'SS01',
    TO_DATE('2026-09-01 00:00', 'YYYY-MM-DD HH24:MI'), TO_DATE('2026-11-01 00:00', 'YYYY-MM-DD HH24:MI'),
    TO_DATE('2026-09-01 09:00', 'YYYY-MM-DD HH24:MI'), TO_DATE('2026-10-31 21:00', 'YYYY-MM-DD HH24:MI'), '완료');
INSERT INTO display VALUES ('D02', 'Z01', 'SS01',
    TO_DATE('2026-11-01 00:00', 'YYYY-MM-DD HH24:MI'), NULL,
    TO_DATE('2026-11-01 09:00', 'YYYY-MM-DD HH24:MI'), NULL, '운영중');
INSERT INTO display VALUES ('D03', 'Z02', 'SS01',
    TO_DATE('2026-12-01 00:00', 'YYYY-MM-DD HH24:MI'), TO_DATE('2027-01-01 00:00', 'YYYY-MM-DD HH24:MI'),
    NULL, NULL, '예정');
INSERT INTO display VALUES ('D04', 'Z04', 'SS01',
    TO_DATE('2026-09-01 00:00', 'YYYY-MM-DD HH24:MI'), NULL,
    TO_DATE('2026-09-01 09:00', 'YYYY-MM-DD HH24:MI'), NULL, '운영중');
INSERT INTO display VALUES ('D06', 'Z03', 'SS01',
    TO_DATE('2026-09-01 00:00', 'YYYY-MM-DD HH24:MI'), NULL,
    TO_DATE('2026-09-01 09:00', 'YYYY-MM-DD HH24:MI'), NULL, '운영중');

-- T02는 Last Piece 긴급 회수 후 사후 등록한 작업이다 (예정일 없음, 등록일시가 완료일보다 늦음).
INSERT INTO vmd_task VALUES ('T01', 'D01', '최초세팅', 'FW 쇼윈도 첫 세팅',
    TO_DATE('2026-09-01', 'YYYY-MM-DD'), TO_DATE('2026-09-01 11:00', 'YYYY-MM-DD HH24:MI'),
    TO_DATE('2026-08-28 15:00', 'YYYY-MM-DD HH24:MI'), '완료');
INSERT INTO vmd_task VALUES ('T02', 'D01', '상품교체', '가디건 Last Piece 판매로 긴급 회수 후 셔츠로 교체',
    NULL, TO_DATE('2026-09-20 16:30', 'YYYY-MM-DD HH24:MI'),
    TO_DATE('2026-09-20 18:30', 'YYYY-MM-DD HH24:MI'), '완료');
INSERT INTO vmd_task VALUES ('T03', 'D01', '철수', 'FW 1차 쇼윈도 철수',
    TO_DATE('2026-10-31', 'YYYY-MM-DD'), TO_DATE('2026-10-31 20:30', 'YYYY-MM-DD HH24:MI'),
    TO_DATE('2026-10-25 10:00', 'YYYY-MM-DD HH24:MI'), '완료');
INSERT INTO vmd_task VALUES ('T04', 'D02', '최초세팅', 'FW 2차 쇼윈도 세팅',
    TO_DATE('2026-11-01', 'YYYY-MM-DD'), TO_DATE('2026-11-01 11:00', 'YYYY-MM-DD HH24:MI'),
    TO_DATE('2026-10-25 10:10', 'YYYY-MM-DD HH24:MI'), '완료');
INSERT INTO vmd_task VALUES ('T05', 'D02', '상품교체', '토트백을 스카프로 교체 예정',
    TO_DATE('2026-11-20', 'YYYY-MM-DD'), NULL,
    TO_DATE('2026-11-10 09:00', 'YYYY-MM-DD HH24:MI'), '예정');
INSERT INTO vmd_task VALUES ('T06', 'D04', '최초세팅', '한남 쇼윈도 세팅',
    TO_DATE('2026-09-01', 'YYYY-MM-DD'), TO_DATE('2026-09-01 11:00', 'YYYY-MM-DD HH24:MI'),
    TO_DATE('2026-08-28 15:10', 'YYYY-MM-DD HH24:MI'), '완료');
INSERT INTO vmd_task VALUES ('T07', 'D06', '최초세팅', '벽면 행거 FW 세팅',
    TO_DATE('2026-09-01', 'YYYY-MM-DD'), TO_DATE('2026-09-01 11:00', 'YYYY-MM-DD HH24:MI'),
    TO_DATE('2026-08-28 15:20', 'YYYY-MM-DD HH24:MI'), '완료');

INSERT INTO inspection VALUES ('I01', 'D01', 'E01', TO_DATE('2026-09-02', 'YYYY-MM-DD'), '적합', NULL);
INSERT INTO inspection VALUES ('I02', 'D01', 'E01', TO_DATE('2026-09-21', 'YYYY-MM-DD'), '보완필요', '교체한 셔츠의 핏 조정 필요');
INSERT INTO inspection VALUES ('I03', 'D02', 'E01', TO_DATE('2026-11-02', 'YYYY-MM-DD'), '적합', NULL);

-- 쇼윈도 마네킹 A(F01)의 착장 이력
-- PL01: 가디건이 Last Piece가 되어 회수됨 → PL03: 같은 자리에 셔츠를 새로 배치
INSERT INTO placement VALUES ('PL01', 'D01', 'F01', 'P001',
    TO_DATE('2026-09-01 10:30', 'YYYY-MM-DD HH24:MI'), TO_DATE('2026-09-20 14:00', 'YYYY-MM-DD HH24:MI'),
    1, '상의', 'T01', 'T02', '라스트피스');
INSERT INTO placement VALUES ('PL02', 'D01', 'F01', 'P003',
    TO_DATE('2026-09-01 10:30', 'YYYY-MM-DD HH24:MI'), TO_DATE('2026-10-31 20:00', 'YYYY-MM-DD HH24:MI'),
    1, '하의', 'T01', 'T03', '시즌종료');
INSERT INTO placement VALUES ('PL03', 'D01', 'F01', 'P006',
    TO_DATE('2026-09-20 16:00', 'YYYY-MM-DD HH24:MI'), TO_DATE('2026-10-31 20:00', 'YYYY-MM-DD HH24:MI'),
    1, '상의', 'T02', 'T03', '시즌종료');
-- 벽면 행거(F03, Z03)는 같은 구역의 디스플레이 D06에 속한다. 행거에는 착장부위를 넣지 않는다.
INSERT INTO placement VALUES ('PL04', 'D06', 'F03', 'P004',
    TO_DATE('2026-09-01 10:30', 'YYYY-MM-DD HH24:MI'), NULL, 3, NULL, 'T07', NULL, NULL);
-- D02: 현재 착장 중 (종료일 NULL)
INSERT INTO placement VALUES ('PL05', 'D02', 'F01', 'P002',
    TO_DATE('2026-11-01 10:30', 'YYYY-MM-DD HH24:MI'), NULL, 1, '상의', 'T04', NULL, NULL);
INSERT INTO placement VALUES ('PL06', 'D02', 'F01', 'P004',
    TO_DATE('2026-11-01 10:30', 'YYYY-MM-DD HH24:MI'), NULL, 1, '아우터', 'T04', NULL, NULL);
INSERT INTO placement VALUES ('PL07', 'D02', 'F01', 'P005',
    TO_DATE('2026-11-01 10:30', 'YYYY-MM-DD HH24:MI'), NULL, 1, '액세서리', 'T04', NULL, NULL);
INSERT INTO placement VALUES ('PL08', 'D04', 'F05', 'P003',
    TO_DATE('2026-09-01 10:30', 'YYYY-MM-DD HH24:MI'), NULL, 1, '하의', 'T06', NULL, NULL);

INSERT INTO task_assignment VALUES ('A01', 'T01', 'E01');
INSERT INTO task_assignment VALUES ('A02', 'T01', 'E02');
INSERT INTO task_assignment VALUES ('A03', 'T02', 'E02');
INSERT INTO task_assignment VALUES ('A04', 'T03', 'E03');
INSERT INTO task_assignment VALUES ('A05', 'T04', 'E01');
INSERT INTO task_assignment VALUES ('A06', 'T04', 'E02');
INSERT INTO task_assignment VALUES ('A07', 'T05', 'E02');
INSERT INTO task_assignment VALUES ('A08', 'T05', 'E03');
INSERT INTO task_assignment VALUES ('A09', 'T06', 'E01');
INSERT INTO task_assignment VALUES ('A10', 'T07', 'E03');

COMMIT;

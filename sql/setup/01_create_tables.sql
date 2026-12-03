-- VMD 시즌 디스플레이 운영 관리 시스템: 테이블 생성
-- 외래키가 참조하는 테이블을 먼저 만든다.

-- 1단계: 다른 테이블을 참조하지 않는 테이블
CREATE TABLE store (
    store_id      VARCHAR(10)  NOT NULL,
    store_name    VARCHAR(60)  NOT NULL,
    location      VARCHAR(150),
    status        VARCHAR(10)  DEFAULT '운영' NOT NULL,
    CONSTRAINT pk_store PRIMARY KEY (store_id),
    CONSTRAINT ck_store_status CHECK (status IN ('운영', '휴점', '폐점'))
);

CREATE TABLE season (
    season_id     VARCHAR(10)  NOT NULL,
    season_name   VARCHAR(60)  NOT NULL,
    campaign_name VARCHAR(100),
    start_date    DATE         NOT NULL,
    end_date      DATE         NOT NULL,
    CONSTRAINT pk_season PRIMARY KEY (season_id),
    CONSTRAINT ck_season_period CHECK (end_date > start_date)
);

CREATE TABLE style (
    style_code    VARCHAR(20)  NOT NULL,
    brand         VARCHAR(60)  NOT NULL,
    style_name    VARCHAR(100) NOT NULL,
    category      VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_style PRIMARY KEY (style_code)
);

CREATE TABLE employee (
    emp_id        VARCHAR(10)  NOT NULL,
    emp_name      VARCHAR(30)  NOT NULL,
    department    VARCHAR(60)  NOT NULL,
    emp_role      VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_employee PRIMARY KEY (emp_id),
    CONSTRAINT ck_employee_role CHECK (emp_role IN ('VMD담당자', '매장직원'))
);

-- 2단계
CREATE TABLE zone (
    zone_id       VARCHAR(10)  NOT NULL,
    store_id      VARCHAR(10)  NOT NULL,
    zone_name     VARCHAR(60)  NOT NULL,
    zone_type     VARCHAR(2)   NOT NULL,
    CONSTRAINT pk_zone PRIMARY KEY (zone_id),
    CONSTRAINT fk_zone_store FOREIGN KEY (store_id) REFERENCES store (store_id),
    CONSTRAINT ck_zone_type CHECK (zone_type IN ('VP', 'PP', 'IP'))
);

CREATE TABLE product (
    product_id    VARCHAR(10)  NOT NULL,
    product_code  VARCHAR(30)  NOT NULL,
    style_code    VARCHAR(20)  NOT NULL,
    color         VARCHAR(30)  NOT NULL,
    product_size  VARCHAR(10)  NOT NULL,
    CONSTRAINT pk_product PRIMARY KEY (product_id),
    CONSTRAINT uq_product_code UNIQUE (product_code),
    CONSTRAINT uq_product_sku UNIQUE (style_code, color, product_size),
    CONSTRAINT fk_product_style FOREIGN KEY (style_code) REFERENCES style (style_code)
);

-- 3단계
CREATE TABLE fixture (
    fixture_id    VARCHAR(10)  NOT NULL,
    zone_id       VARCHAR(10)  NOT NULL,
    fixture_type  VARCHAR(10)  NOT NULL,
    fixture_name  VARCHAR(60)  NOT NULL,
    CONSTRAINT pk_fixture PRIMARY KEY (fixture_id),
    CONSTRAINT fk_fixture_zone FOREIGN KEY (zone_id) REFERENCES zone (zone_id),
    CONSTRAINT ck_fixture_type CHECK (fixture_type IN ('마네킹', '행거', '선반'))
);

CREATE TABLE display (
    display_id    VARCHAR(10)  NOT NULL,
    zone_id       VARCHAR(10)  NOT NULL,
    season_id     VARCHAR(10)  NOT NULL,
    plan_start    DATE         NOT NULL,
    plan_end      DATE,
    actual_start  DATE,
    actual_end    DATE,
    status        VARCHAR(10)  DEFAULT '예정' NOT NULL,
    CONSTRAINT pk_display PRIMARY KEY (display_id),
    CONSTRAINT fk_display_zone FOREIGN KEY (zone_id) REFERENCES zone (zone_id),
    CONSTRAINT fk_display_season FOREIGN KEY (season_id) REFERENCES season (season_id),
    CONSTRAINT ck_display_status CHECK (status IN ('예정', '운영중', '완료', '취소')),
    CONSTRAINT ck_display_plan CHECK (plan_end > plan_start),
    CONSTRAINT ck_display_actual CHECK (actual_end > actual_start)
);

-- 4단계
CREATE TABLE vmd_task (
    task_id       VARCHAR(10)  NOT NULL,
    display_id    VARCHAR(10)  NOT NULL,
    task_type     VARCHAR(20)  NOT NULL,
    task_desc     VARCHAR(300),
    plan_date     DATE,
    done_date     DATE,
    created_at    DATE         DEFAULT SYSDATE NOT NULL,
    status        VARCHAR(10)  DEFAULT '예정' NOT NULL,
    CONSTRAINT pk_vmd_task PRIMARY KEY (task_id),
    CONSTRAINT fk_task_display FOREIGN KEY (display_id) REFERENCES display (display_id),
    -- 복합 외래키(placement → vmd_task)가 참조할 수 있도록 (작업ID, 디스플레이ID)에 UNIQUE를 둔다.
    CONSTRAINT uq_task_display UNIQUE (task_id, display_id),
    CONSTRAINT ck_task_type CHECK (task_type IN ('최초세팅', '상품교체', '철수')),
    CONSTRAINT ck_task_status CHECK (status IN ('예정', '진행중', '완료', '취소')),
    CONSTRAINT ck_task_done CHECK (status <> '완료' OR done_date IS NOT NULL)
);

CREATE TABLE inspection (
    inspect_id    VARCHAR(10)  NOT NULL,
    display_id    VARCHAR(10)  NOT NULL,
    emp_id        VARCHAR(10)  NOT NULL,
    inspect_date  DATE         NOT NULL,
    result        VARCHAR(20)  NOT NULL,
    inspect_note  VARCHAR(500),
    CONSTRAINT pk_inspection PRIMARY KEY (inspect_id),
    CONSTRAINT fk_inspection_display FOREIGN KEY (display_id) REFERENCES display (display_id),
    CONSTRAINT fk_inspection_employee FOREIGN KEY (emp_id) REFERENCES employee (emp_id),
    CONSTRAINT ck_inspection_result CHECK (result IN ('적합', '보완필요'))
);

-- 5단계
CREATE TABLE placement (
    placement_id  VARCHAR(10)  NOT NULL,
    display_id    VARCHAR(10)  NOT NULL,
    fixture_id    VARCHAR(10)  NOT NULL,
    product_id    VARCHAR(10)  NOT NULL,
    start_date    DATE         NOT NULL,
    end_date      DATE,
    qty           INT          DEFAULT 1 NOT NULL,
    fit_part      VARCHAR(20),
    start_task_id VARCHAR(10)  NOT NULL,
    end_task_id   VARCHAR(10),
    end_reason    VARCHAR(30),
    CONSTRAINT pk_placement PRIMARY KEY (placement_id),
    CONSTRAINT fk_placement_display FOREIGN KEY (display_id) REFERENCES display (display_id),
    CONSTRAINT fk_placement_fixture FOREIGN KEY (fixture_id) REFERENCES fixture (fixture_id),
    CONSTRAINT fk_placement_product FOREIGN KEY (product_id) REFERENCES product (product_id),
    -- 시작·종료 작업은 배치와 같은 디스플레이의 작업이어야 한다 (BR-22).
    CONSTRAINT fk_placement_start_task FOREIGN KEY (start_task_id, display_id)
        REFERENCES vmd_task (task_id, display_id),
    CONSTRAINT fk_placement_end_task FOREIGN KEY (end_task_id, display_id)
        REFERENCES vmd_task (task_id, display_id),
    CONSTRAINT ck_placement_qty CHECK (qty >= 1),
    CONSTRAINT ck_placement_period CHECK (end_date >= start_date),
    -- 종료일과 종료작업ID는 함께 기록한다 (BR-24).
    CONSTRAINT ck_placement_end CHECK (
        (end_date IS NULL AND end_task_id IS NULL)
        OR (end_date IS NOT NULL AND end_task_id IS NOT NULL)),
    CONSTRAINT ck_placement_fit_part CHECK (
        fit_part IN ('상의', '하의', '아우터', '원피스', '신발', '액세서리')),
    CONSTRAINT ck_placement_end_reason CHECK (
        end_reason IN ('라스트피스', '시즌종료', '연출변경', '상품손상', '기타'))
);

CREATE TABLE task_assignment (
    assign_id     VARCHAR(10)  NOT NULL,
    task_id       VARCHAR(10)  NOT NULL,
    emp_id        VARCHAR(10)  NOT NULL,
    CONSTRAINT pk_task_assignment PRIMARY KEY (assign_id),
    CONSTRAINT fk_assignment_task FOREIGN KEY (task_id) REFERENCES vmd_task (task_id),
    CONSTRAINT fk_assignment_employee FOREIGN KEY (emp_id) REFERENCES employee (emp_id),
    CONSTRAINT uq_assignment UNIQUE (task_id, emp_id)
);

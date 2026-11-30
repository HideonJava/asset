-- 系统表
CREATE TABLE IF NOT EXISTS sys_user (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(64)  NOT NULL,
    password        VARCHAR(128) NOT NULL,
    real_name       VARCHAR(64),
    phone           VARCHAR(32),
    email           VARCHAR(128),
    dept_id         BIGINT,
    status          TINYINT DEFAULT 1,
    create_by       VARCHAR(64),
    create_time     TIMESTAMP,
    update_by       VARCHAR(64),
    update_time     TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
CREATE UNIQUE INDEX uk_sys_user_username ON sys_user(username);

CREATE TABLE IF NOT EXISTS sys_role (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_code       VARCHAR(64)  NOT NULL,
    role_name       VARCHAR(64)  NOT NULL,
    sort            INT DEFAULT 0,
    status          TINYINT DEFAULT 1,
    remark          VARCHAR(255),
    create_by       VARCHAR(64),
    create_time     TIMESTAMP,
    update_by       VARCHAR(64),
    update_time     TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
CREATE UNIQUE INDEX uk_sys_role_code ON sys_role(role_code);

CREATE TABLE IF NOT EXISTS sys_user_role (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    role_id         BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS sys_menu (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id       BIGINT DEFAULT 0,
    menu_name       VARCHAR(64) NOT NULL,
    menu_type       CHAR(1) DEFAULT 'M',
    path            VARCHAR(128),
    component       VARCHAR(128),
    perms           VARCHAR(128),
    icon            VARCHAR(64),
    sort            INT DEFAULT 0,
    visible         TINYINT DEFAULT 1,
    status          TINYINT DEFAULT 1,
    create_by       VARCHAR(64),
    create_time     TIMESTAMP,
    update_by       VARCHAR(64),
    update_time     TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sys_role_menu (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id         BIGINT NOT NULL,
    menu_id         BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS sys_dept (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id       BIGINT DEFAULT 0,
    dept_name       VARCHAR(64) NOT NULL,
    dept_code       VARCHAR(64),
    sort            INT DEFAULT 0,
    leader          VARCHAR(64),
    phone           VARCHAR(32),
    status          TINYINT DEFAULT 1,
    create_by       VARCHAR(64),
    create_time     TIMESTAMP,
    update_by       VARCHAR(64),
    update_time     TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sys_dict_type (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    dict_type       VARCHAR(64) NOT NULL,
    dict_name       VARCHAR(64) NOT NULL,
    status          TINYINT DEFAULT 1,
    remark          VARCHAR(255),
    create_by       VARCHAR(64),
    create_time     TIMESTAMP,
    update_by       VARCHAR(64),
    update_time     TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
CREATE UNIQUE INDEX uk_sys_dict_type ON sys_dict_type(dict_type);

CREATE TABLE IF NOT EXISTS sys_dict_data (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    dict_type       VARCHAR(64) NOT NULL,
    dict_label      VARCHAR(64) NOT NULL,
    dict_value      VARCHAR(64) NOT NULL,
    sort            INT DEFAULT 0,
    status          TINYINT DEFAULT 1,
    remark          VARCHAR(255),
    create_by       VARCHAR(64),
    create_time     TIMESTAMP,
    update_by       VARCHAR(64),
    update_time     TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);

-- 业务表
CREATE TABLE IF NOT EXISTS biz_asset_category (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id               BIGINT DEFAULT 0,
    category_code           VARCHAR(64) NOT NULL,
    category_name           VARCHAR(128) NOT NULL,
    depreciation_method     VARCHAR(32) DEFAULT 'straight_line',
    useful_life_months      INT DEFAULT 60,
    residual_rate           DECIMAL(8,4) DEFAULT 0.05,
    sort                    INT DEFAULT 0,
    status                  TINYINT DEFAULT 1,
    create_by               VARCHAR(64),
    create_time             TIMESTAMP,
    update_by               VARCHAR(64),
    update_time             TIMESTAMP,
    deleted                 TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS biz_location (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id       BIGINT DEFAULT 0,
    location_code   VARCHAR(64) NOT NULL,
    location_name   VARCHAR(128) NOT NULL,
    location_type   VARCHAR(32) NOT NULL,
    sort            INT DEFAULT 0,
    status          TINYINT DEFAULT 1,
    create_by       VARCHAR(64),
    create_time     TIMESTAMP,
    update_by       VARCHAR(64),
    update_time     TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS biz_asset (
    id                          BIGINT AUTO_INCREMENT PRIMARY KEY,
    asset_code                  VARCHAR(64) NOT NULL,
    asset_name                  VARCHAR(128) NOT NULL,
    category_id                 BIGINT,
    brand                       VARCHAR(64),
    model                       VARCHAR(64),
    image_url                   VARCHAR(512),
    purchase_date               DATE,
    purchase_price              DECIMAL(18,2) DEFAULT 0,
    supplier                    VARCHAR(128),
    sn_code                     VARCHAR(64),
    barcode                     VARCHAR(64),
    rfid_code                   VARCHAR(64),
    location_id                 BIGINT,
    user_id                     BIGINT,
    dept_id                     BIGINT,
    status                      VARCHAR(32) DEFAULT 'idle',
    depreciation_method         VARCHAR(32) DEFAULT 'straight_line',
    useful_life_months          INT DEFAULT 60,
    residual_rate               DECIMAL(8,4) DEFAULT 0.05,
    accumulated_depreciation    DECIMAL(18,2) DEFAULT 0,
    net_value                   DECIMAL(18,2) DEFAULT 0,
    start_use_date              DATE,
    remark                      VARCHAR(512),
    version                     INT DEFAULT 0,
    create_by                   VARCHAR(64),
    create_time                 TIMESTAMP,
    update_by                   VARCHAR(64),
    update_time                 TIMESTAMP,
    deleted                     TINYINT DEFAULT 0
);
CREATE UNIQUE INDEX uk_biz_asset_code ON biz_asset(asset_code);
CREATE INDEX idx_biz_asset_barcode ON biz_asset(barcode);
CREATE INDEX idx_biz_asset_rfid ON biz_asset(rfid_code);
CREATE INDEX idx_biz_asset_category ON biz_asset(category_id);
CREATE INDEX idx_biz_asset_location ON biz_asset(location_id);
CREATE INDEX idx_biz_asset_status ON biz_asset(status);

CREATE TABLE IF NOT EXISTS biz_asset_code_batch (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_no        VARCHAR(64) NOT NULL,
    prefix          VARCHAR(32),
    start_no        INT DEFAULT 1,
    quantity        INT NOT NULL,
    code_type       VARCHAR(32) DEFAULT 'barcode',
    status          VARCHAR(32) DEFAULT 'created',
    print_template  VARCHAR(64),
    create_by       VARCHAR(64),
    create_time     TIMESTAMP,
    update_by       VARCHAR(64),
    update_time     TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
CREATE UNIQUE INDEX uk_biz_code_batch_no ON biz_asset_code_batch(batch_no);

CREATE TABLE IF NOT EXISTS biz_asset_transfer (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    transfer_no         VARCHAR(64) NOT NULL,
    from_location_id    BIGINT,
    to_location_id      BIGINT,
    from_user_id        BIGINT,
    to_user_id          BIGINT,
    from_dept_id        BIGINT,
    to_dept_id          BIGINT,
    reason              VARCHAR(512),
    status              VARCHAR(32) DEFAULT 'draft',
    approve_by          VARCHAR(64),
    approve_time        TIMESTAMP,
    approve_remark      VARCHAR(512),
    execute_time        TIMESTAMP,
    create_by           VARCHAR(64),
    create_time         TIMESTAMP,
    update_by           VARCHAR(64),
    update_time         TIMESTAMP,
    deleted             TINYINT DEFAULT 0
);
CREATE UNIQUE INDEX uk_biz_transfer_no ON biz_asset_transfer(transfer_no);

CREATE TABLE IF NOT EXISTS biz_asset_transfer_item (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    transfer_id     BIGINT NOT NULL,
    asset_id        BIGINT NOT NULL,
    remark          VARCHAR(255)
);
CREATE INDEX idx_transfer_item_master ON biz_asset_transfer_item(transfer_id, asset_id);

CREATE TABLE IF NOT EXISTS biz_asset_status_log (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    asset_id        BIGINT NOT NULL,
    from_status     VARCHAR(32),
    to_status       VARCHAR(32) NOT NULL,
    biz_type        VARCHAR(32),
    biz_id          BIGINT,
    remark          VARCHAR(512),
    create_by       VARCHAR(64),
    create_time     TIMESTAMP,
    update_by       VARCHAR(64),
    update_time     TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
CREATE INDEX idx_status_log_asset ON biz_asset_status_log(asset_id);

CREATE TABLE IF NOT EXISTS biz_asset_depreciation (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    asset_id                BIGINT NOT NULL,
    period                  VARCHAR(7) NOT NULL,
    method                  VARCHAR(32) DEFAULT 'straight_line',
    original_value          DECIMAL(18,2),
    depreciation_amount     DECIMAL(18,2),
    accumulated             DECIMAL(18,2),
    net_value               DECIMAL(18,2),
    status                  VARCHAR(32) DEFAULT 'done',
    create_by               VARCHAR(64),
    create_time             TIMESTAMP,
    update_by               VARCHAR(64),
    update_time             TIMESTAMP,
    deleted                 TINYINT DEFAULT 0
);
CREATE INDEX idx_depreciation_asset ON biz_asset_depreciation(asset_id);
CREATE INDEX idx_depreciation_period ON biz_asset_depreciation(period);

CREATE TABLE IF NOT EXISTS biz_asset_inventory (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    inventory_no    VARCHAR(64) NOT NULL,
    title           VARCHAR(128),
    scope_type      VARCHAR(32),
    scope_id        BIGINT,
    status          VARCHAR(32) DEFAULT 'draft',
    start_time      TIMESTAMP,
    end_time        TIMESTAMP,
    remark          VARCHAR(512),
    create_by       VARCHAR(64),
    create_time     TIMESTAMP,
    update_by       VARCHAR(64),
    update_time     TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
CREATE UNIQUE INDEX uk_biz_inventory_no ON biz_asset_inventory(inventory_no);

CREATE TABLE IF NOT EXISTS biz_asset_inventory_item (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    inventory_id        BIGINT NOT NULL,
    asset_id            BIGINT,
    asset_code          VARCHAR(64),
    book_location_id    BIGINT,
    actual_location_id  BIGINT,
    result              VARCHAR(32) DEFAULT 'missing',
    scan_time           TIMESTAMP,
    remark              VARCHAR(255)
);
CREATE INDEX idx_inventory_item_master ON biz_asset_inventory_item(inventory_id, asset_id);

CREATE TABLE IF NOT EXISTS biz_asset_repair (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    repair_no       VARCHAR(64) NOT NULL,
    asset_id        BIGINT NOT NULL,
    fault_desc      VARCHAR(512),
    status          VARCHAR(32) DEFAULT 'draft',
    reporter_id     BIGINT,
    assignee_id     BIGINT,
    cost            DECIMAL(18,2) DEFAULT 0,
    result_desc     VARCHAR(512),
    approve_by      VARCHAR(64),
    approve_time    TIMESTAMP,
    approve_remark  VARCHAR(512),
    execute_time    TIMESTAMP,
    create_by       VARCHAR(64),
    create_time     TIMESTAMP,
    update_by       VARCHAR(64),
    update_time     TIMESTAMP,
    deleted         TINYINT DEFAULT 0
);
CREATE UNIQUE INDEX uk_biz_repair_no ON biz_asset_repair(repair_no);

CREATE TABLE IF NOT EXISTS biz_asset_scrap (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    scrap_no            VARCHAR(64) NOT NULL,
    asset_id            BIGINT NOT NULL,
    reason              VARCHAR(512),
    residual_value      DECIMAL(18,2) DEFAULT 0,
    status              VARCHAR(32) DEFAULT 'draft',
    approve_by          VARCHAR(64),
    approve_time        TIMESTAMP,
    approve_remark      VARCHAR(512),
    execute_time        TIMESTAMP,
    create_by           VARCHAR(64),
    create_time         TIMESTAMP,
    update_by           VARCHAR(64),
    update_time         TIMESTAMP,
    deleted             TINYINT DEFAULT 0
);
CREATE UNIQUE INDEX uk_biz_scrap_no ON biz_asset_scrap(scrap_no);

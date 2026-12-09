-- 카페 주문 관리 시스템 테이블 생성
-- Oracle SQL Developer에서 접속할 계정을 선택하고 스크립트 실행(F5)으로 실행합니다.
-- 현재 접속한 계정의 스키마에 아래 5개 테이블을 생성합니다.
-- USER와 ORDER는 예약어이므로 테이블명에 큰따옴표를 사용합니다.

-- 1. 회원
CREATE TABLE "USER" (
    USER_ID NUMBER(10) NOT NULL PRIMARY KEY
        CHECK (USER_ID >= 1),
    USER_NAME VARCHAR2(30 CHAR) NOT NULL
        CHECK (TRIM(USER_NAME) IS NOT NULL),
    PHONE_NUMBER VARCHAR2(20 CHAR) NOT NULL
        CHECK (TRIM(PHONE_NUMBER) IS NOT NULL),
    JOIN_DATE DATE DEFAULT TRUNC(SYSDATE) NOT NULL
);

-- 2. 메뉴분류
CREATE TABLE MENU_CATEGORY (
    CATEGORY_ID NUMBER(10) NOT NULL PRIMARY KEY
        CHECK (CATEGORY_ID >= 1),
    CATEGORY_NAME VARCHAR2(30 CHAR) NOT NULL
        CHECK (TRIM(CATEGORY_NAME) IS NOT NULL)
);

-- 3. 메뉴
CREATE TABLE MENU (
    MENU_ID NUMBER(10) NOT NULL PRIMARY KEY
        CHECK (MENU_ID >= 1),
    CATEGORY_ID NUMBER(10) NOT NULL
        REFERENCES MENU_CATEGORY(CATEGORY_ID),
    MENU_NAME VARCHAR2(50 CHAR) NOT NULL
        CHECK (TRIM(MENU_NAME) IS NOT NULL),
    PRICE NUMBER(10) NOT NULL CHECK (PRICE >= 0),
    SALE_STATUS VARCHAR2(10 CHAR) DEFAULT '판매 중' NOT NULL
        CHECK (SALE_STATUS IN ('판매 중', '판매 중단'))
);

-- 4. 주문
CREATE TABLE "ORDER" (
    ORDER_ID NUMBER(10) NOT NULL PRIMARY KEY
        CHECK (ORDER_ID >= 1),
    USER_ID NUMBER(10) NOT NULL REFERENCES "USER"(USER_ID),
    ORDER_DATETIME DATE DEFAULT SYSDATE NOT NULL,
    ORDER_STATUS VARCHAR2(10 CHAR) DEFAULT '접수' NOT NULL
        CHECK (ORDER_STATUS IN ('접수', '제조 중', '완료'))
);

-- 5. 주문상세
CREATE TABLE ORDER_ITEM (
    ORDER_ID NUMBER(10) NOT NULL REFERENCES "ORDER"(ORDER_ID),
    MENU_ID NUMBER(10) NOT NULL REFERENCES MENU(MENU_ID),
    QUANTITY NUMBER(10) DEFAULT 1 NOT NULL CHECK (QUANTITY >= 1),
    UNIT_PRICE NUMBER(10) NOT NULL CHECK (UNIT_PRICE >= 0),
    PRIMARY KEY (ORDER_ID, MENU_ID)
);

-- 구현 기준
-- VARCHAR2(n CHAR)는 한글을 포함한 문자열을 문자 수 기준으로 저장합니다.
-- Oracle DATE는 날짜와 시각(시, 분, 초)을 함께 저장합니다.
-- TRIM(컬럼) IS NOT NULL은 공백만 입력된 문자열도 제한합니다.
-- 외래키의 삭제/갱신 동작을 별도로 지정하지 않아 참조 중인 부모 키를 보호합니다.
-- ID는 이 스크립트에서 자동 생성하지 않으므로 데이터를 추가할 때 직접 입력합니다.
-- 판매 중인 메뉴 확인, 주문단가 복사, 주문상태의 순차 변경, 주문상세 최소 1개 조건은
-- 주문 처리 로직에서 검증하고 주문과 주문상세는 하나의 트랜잭션으로 저장합니다.

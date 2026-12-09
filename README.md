# 카페 주문 관리 시스템

Java 기초 JDBC Programming 기말 프로젝트입니다. 데이터베이스 과목에서 설계한 Oracle 테이블 5개를 사용합니다.

GitHub 저장소: https://github.com/ys2601110300/JavaTermProject

이 폴더 자체가 새 Git 저장소입니다. 제출하려면 IntelliJ에서 이 폴더를 별도 프로젝트로 열고 Git → Push를 사용합니다. 대상은 `origin/main`이며 기존 Java2 저장소와는 별도로 연결되어 있습니다.

## 실행

1. IntelliJ IDEA에서 기존 `C:\java project\Java2` 프로젝트를 엽니다.
2. 실행 구성에서 **★ 기말과제제출 ★ - 카페 주문 관리**를 선택하고 실행합니다.
3. 또는 이 폴더의 `src/cafe/CafeApplication.java`를 열고 `main()` 왼쪽의 실행 버튼을 누릅니다. 모듈은 `JavaTermProject`, JDK는 기존 프로젝트의 `ms-21`을 사용합니다.
4. SQL 파일은 이 폴더의 `sql` 폴더에 있습니다. SQL Developer에서 C##DBSOFT에 접속해 열 수 있습니다. 현재 PC에는 테이블과 예제가 이미 있어 다시 생성할 필요가 없습니다.
5. IDE 없이 실행하려면 `run.bat`을 실행합니다. 소스를 수정했다면 `build.bat`으로 다시 빌드합니다.

이 폴더만 별도 프로젝트로 Open해도 됩니다. 그 경우 JDK 17 이상을 선택합니다. 현재 PC의 접속 설정은 `db.properties`에 있으며 Git에서 제외합니다. 다른 PC에서는 접속 창에 JDBC URL, 계정과 비밀번호를 입력합니다.

접속 설정을 저장하면 다음 실행에서 자동으로 접속합니다. 설정을 바꾸려면 프로그램 위쪽의 **데이터베이스 → 접속 설정 변경**을 사용합니다. `db.properties`는 이 컴퓨터에서만 사용하며 Git 및 제출 ZIP에서 제외합니다.

## 데이터베이스 준비

현재 PC의 C##DBSOFT에는 기존 설계의 테이블이 이미 있습니다. 테이블을 새로 만들 필요 없이 실행할 수 있습니다.

새 Oracle 계정에서 시작할 때는 SQL Developer로 다음 순서대로 실행합니다.

1. `sql/01_create_tables.sql` — 테이블이 없는 계정에서 최초 한 번 실행합니다. 기존 테이블을 삭제하는 구문은 없습니다.
2. `sql/02_sample_data.sql` — 빈 테이블에서 최초 한 번 실행하는 가상 예제입니다. 이미 같은 ID가 있다면 실행하지 않습니다.
3. `sql/03_queries.sql` — 메뉴·주문·판매 통계 조회 예시입니다.

제출용 `sql/04_cafe_export.sql`에는 실제 SQL Developer에서 내보낸 테이블 구조와 예제 데이터가 함께 들어 있습니다. 새 빈 계정에서는 **04 파일 하나만** 실행해도 됩니다. 01·02 파일과 함께 중복 실행하지 않습니다. 현재 PC의 C##DBSOFT에는 이미 테이블과 예제가 있으므로 SQL을 다시 실행할 필요가 없습니다.

`USER`, `ORDER`는 SQL에서 `"USER"`, `"ORDER"`로 작성합니다. Java 문자열에서는 `\"USER\"`, `\"ORDER\"`로 표시합니다.

## 기능

| 화면 | 기능 |
| --- | --- |
| 회원 관리 | 회원 등록·검색·수정·삭제 |
| 분류 관리 | 메뉴분류 등록·검색·수정·삭제 |
| 메뉴 관리 | 메뉴 등록·검색·수정·삭제, 분류 선택, 판매상태 변경 |
| 주문 등록 | 회원 선택, 여러 메뉴 담기, 같은 메뉴 수량 합산, 주문 저장 |
| 주문 내역 / 처리 | 주문 및 상세 조회, 접수→제조 중→완료 변경, 접수 주문 삭제 |
| 판매 통계 | 완료 주문의 날짜별 매출, 메뉴별 판매 수량과 매출 |

ID는 양의 정수로 직접 입력합니다. 예제에서 사용한 ID는 `900001`부터입니다. 새 회원·분류·메뉴·주문에는 각각 사용하지 않은 ID를 입력합니다.

목록에서 행을 선택하면 입력란에 값이 표시됩니다. 수정·삭제는 행을 선택한 뒤 실행합니다. 새 자료를 등록할 때는 **새 입력**을 누릅니다. 기본키 ID는 수정하지 않습니다.

주문에 사용된 회원·메뉴, 소속 메뉴가 있는 분류는 외래키 때문에 삭제할 수 없습니다. 판매 종료 메뉴는 **판매 중단**으로 바꿉니다. 등록된 주문의 메뉴·수량은 변경하지 않습니다. 아직 접수 상태인 주문은 주문상세와 함께 삭제할 수 있습니다.

## 수업 코드와의 연결

- Java2 도서관리 예제와 같이 `JFrame`, `JPanel`, `JTabbedPane`, `JTable`, `DefaultTableModel`, `JTextField`, `JComboBox`, `JButton`, `JOptionPane`을 사용했습니다.
- Repository에서 `Connection`, `PreparedStatement`, `ResultSet`, `executeQuery()`, `executeUpdate()`로 직접 SQL을 실행합니다.
- `ArrayList`, 반복문, 조건문, getter/setter, 이벤트 리스너, `try-catch` 및 수업 예제의 try-with-resources 방식으로 작성했습니다.
- DB-2026-2의 `CREATE TABLE`, `INSERT`, `SELECT`, `UPDATE`, `DELETE`, JOIN 및 집계 문법을 사용했습니다. 별도의 웹 프레임워크나 ORM은 사용하지 않습니다.

주문 저장에서는 주문과 주문상세를 함께 저장하기 위해 `setAutoCommit(false)`를 사용합니다. 모두 성공하면 `commit()`, 실패하면 `rollback()`합니다. 이 부분은 `OrderRepository.insert()`에 주석을 달았습니다. `BigInteger`는 큰 정수 금액이 넘치지 않도록 화면에서 곱셈·합계를 계산하는 보조 용도로만 사용합니다.

참고한 수업 저장소:
- https://github.com/ys2601110300/Java2/tree/master/src/book_management
- https://github.com/ys2601110300/DB-2026-2

## 파일 구성

```text
src/cafe/CafeApplication.java       시작 main 메서드
src/cafe/controller/               버튼 이벤트 및 화면 연결
src/cafe/view/                     Swing 화면
src/cafe/domain/                   회원·분류·메뉴·주문 데이터 클래스
src/cafe/repository/               Oracle 접속과 SQL 실행
sql/                              테이블 생성·예제 데이터·조회 SQL
lib/ojdbc17.jar                    수업에서 사용한 Oracle JDBC 드라이버
docs/                             실행 확인 자료
```

## 제출용 SQL 내보내기

`sql/04_cafe_export.sql`은 설치된 Oracle SQL Developer의 **Cart Export**로 C##DBSOFT에서 내보낸 파일입니다. Oracle 21c 환경에서 내보내기 원본에 발생한 중복 제약조건·문장 끝 표시 문제를 보정하고, 물리 저장 옵션을 정리했습니다. 실제 DATE의 시각도 보존했습니다. 임시 테이블에 전체 SQL을 실행하여 테이블 5개·데이터 16행·외래키 4개가 생성되고 원본 데이터와 일치하는지 검증했습니다.

프로그램에서 데이터를 바꾼 뒤 다시 내보내려면 SQL Developer의 **도구 → 데이터베이스 내보내기**에서 카페 접속과 테이블 5개(`USER`, `MENU_CATEGORY`, `MENU`, `ORDER`, `ORDER_ITEM`)를 선택합니다. DDL과 데이터를 선택하고 데이터 형식은 INSERT, 인코딩은 UTF-8로 지정합니다.

프로젝트 저장소 이름은 `JavaTermProject`를 사용합니다. Java 소스, SQL, 보고서 PDF를 함께 제출합니다. 보고서 PDF는 작성 후 이 저장소에 추가합니다.

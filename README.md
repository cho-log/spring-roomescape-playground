# SpringMVC 

## 패키지 구조

```text
src
├── main
│   ├── java
│   │   └── roomescape
│   │       ├── controller
│   │       │   ├── HomeViewController.java             # 홈 화면 반환
│   │       │   ├── ReservationController.java          # 예약 조회, 생성, 삭제 API
│   │       │   ├── ReservationViewController.java      # 예약 관리 화면 반환
│   │       │   ├── TimeController.java                 # 시간 조회, 생성, 삭제 API
│   │       │   └── TimeViewController.java             # 시간 관리 화면 반환
│   │       ├── domain
│   │       │   ├── Reservation.java                    # 예약 정보 및 예약 규칙 검증
│   │       │   └── Time.java                           # 시간 정보 및 유효성 검증
│   │       ├── dto
│   │       │   ├── ErrorResponse.java                  # 예외 응답 데이터
│   │       │   ├── ReservationRequest.java             # 예약 생성 요청 데이터
│   │       │   ├── ReservationResponse.java            # 예약 응답 데이터
│   │       │   ├── TimeRequest.java                    # 시간 생성 요청 데이터
│   │       │   └── TimeResponse.java                   # 시간 응답 데이터
│   │       ├── exception
│   │       │   ├── DuplicateReservationException.java  # 중복 예약 예외
│   │       │   ├── DuplicateTimeException.java         # 중복 시간 예외
│   │       │   ├── GlobalExceptionHandler.java         # 예외별 HTTP 응답 처리
│   │       │   ├── InvalidReservationException.java    # 유효하지 않은 예약 예외
│   │       │   ├── InvalidTimeException.java           # 유효하지 않은 시간 예외
│   │       │   ├── PastReservationException.java       # 과거 예약 예외
│   │       │   ├── ReservationNotFoundException.java   # 존재하지 않는 예약 예외
│   │       │   ├── TimeInUseException.java             # 예약에서 사용 중인 시간 삭제 예외
│   │       │   └── TimeNotFoundException.java          # 존재하지 않는 시간 예외
│   │       ├── repository
│   │       │   ├── ReservationRepository.java          # 예약 저장, 조회, 삭제 및 사용 중인 시간 확인
│   │       │   └── TimeRepository.java                 # 시간 저장, 조회, 삭제
│   │       ├── service
│   │       │   ├── ReservationService.java             # 예약 생성, 조회, 삭제 흐름 처리
│   │       │   └── TimeService.java                    # 시간 생성, 조회, 삭제 흐름 처리
│   │       └── RoomescapeApplication.java              # 애플리케이션 실행
│   └── resources
│       ├── static
│       ├── templates
│       ├── application.properties                      # 애플리케이션 및 H2 데이터베이스 설정
│       └── schema.sql                                  # 예약 및 시간 테이블 생성과 제약조건 정의
└── test
    └── java
        └── roomescape
            ├── controller
            │   ├── ReservationControllerTest.java      # 예약 API 테스트
            │   └── TimeControllerTest.java             # 시간 API 테스트
            ├── domain
            │   ├── ReservationTest.java                # 예약 도메인 테스트
            │   └── TimeTest.java                       # 시간 도메인 테스트
            ├── repository
            │   ├── ReservationRepositoryTest.java      # 예약 DB 접근 테스트
            │   └── TimeRepositoryTest.java             # 시간 DB 접근 테스트
            ├── service
            │   └── ReservationServiceTest.java         # 예약 서비스 테스트
            └── MissionStepTest.java                    # 미션 단계별 통합 테스트
```

## 1단계 - 홈 화면
- `localhost:8080` 요청 시 어드민 메인 페이지 응답
- 어드민 메인 페이지는 `templates/home.html` 파일 사용

## 2단계 - 예약 조회
- `/reservations` 요청 시 예약 관리 페이지 응답
- 어드민 메인 페이지는 `templates/reservation.html` 파일 사용
- 예약 목록 조회 API 구현
- API 명세에 맞춰서 구현
  - Request 
    ```
    GET /reservations HTTP/1.1
    ```
  - Response
    ```
    HTTP/1.1 200 
    Content-Type: application/json
      
    [
      {
        "id": 1,
        "name": "브라운",
        "date": "2023-01-01",
        "time": "10:00"
      },
      {
        "id": 2,
        "name": "브라운",
        "date": "2023-01-02",
        "time": "11:00"
      }
    ]
    ```

## 3단계 - 예약 추가 / 취소
- 예약 추가 API 구현
  - Request
    ```aiignore
    POST /reservations HTTP/1.1
    content-type: application/json
    
    {
      "date": "2023-08-05",
      "name": "브라운",
      "time": "15:40"
    }
    ```
  - Response
    ```
    HTTP/1.1 201 
    Location: /reservations/1
    Content-Type: application/json
    
    {
      "id": 1,
      "name": "브라운",
      "date": "2023-08-05",
      "time": "15:40"
    }
    ```
- 예약 취소 API 구현
  - Request
    ```
    DELETE /reservations/1 HTTP/1.1
    ```
  - Response
    ```
    HTTP/1.1 204 No Content
    ``` 

## 4단계 - 예외 처리
- 예약 요청 데이터의 유효성을 검증하고, 잘못된 요청에 대해 적절한 HTTP 상태 코드 반환
- `GlobalExceptionHandler`를 통해 예외를 처리하고 일관된 오류 응답 제공
- 이름이 누락되거나 빈 문자열, 공백인 경우 -> 400 Bad Request
- 날짜 또는 시간이 누락되거나 빈 문자열인 경우 -> 400 Bad Request
- 날짜 또는 시간의 형식이나 값이 유효하지 않은 경우 -> 400 Bad Request
- 삭제할 예약의 식별자로 저장된 예약을 찾을 수 없는 경우 -> 404 Not Found

#### 예외 처리 기준
- 예약자 이름이 누락되거나 빈 문자열 또는 공백인 경우 -> 400 Bad Request
- 날짜 또는 시간이 누락되거나 비어있는 경우 -> 400 Bad Request
- 날짜 또는 시간의 형식이나 값이 올바르지 않은 경우 -> 400 Bad Request
- 삭제하려는 예약이 존재하지 않는 경우 -> 404 Not Found
- 과거 날짜로 예약 하는 경우 -> 400 Bad Request
- 이미 예약된 날짜와 시간에 예약하는 경우 -> 400 Bad Request

## 5단계 - 데이터베이스 적용하기
- 기존 메모리 기반 데이터 저장 방식에서 H2 데이터베이스를 사용하는 구조로 전환하기 위한 환경 구성
- `build.gradle`에 `spring-boot-starter-jdbc`와 h2 의존성 추가
- `application.properties`에 H2 데이터베이스 연결 정보 설정
- `schema.sql`을 작성하여 애플리케이션 실행 시 예약 테이블이 생성되도록 구성

#### 테이블 스키마
```aiignore
CREATE TABLE reservation
(
    id   BIGINT       NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    date DATE         NOT NULL,
    time TIME         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_reservation_date_time UNIQUE (date, time)
);
```

## 6단계 - 데이터 조회하기
- 기존 메모리 기반 예약 조회 로직을 데이터베이스 조회 방식으로 변경
- `JdbcTemplate`의 `query()` 메서드로 예약 목록 조회
- 조회 결과를 `Reservation` 객체로 변환하여 반환

## 7단계 - 데이터 추가/삭제하기
- 예약 생성 및 취소 기능을 데이터베이스 기반으로 변경
- 기존 메모리 저장에 사용하던 List와 동시성 제어를 위한 synchronized 제거
- `SimpleJdbcInsert`를 사용해 예약 정보를 저장하고 자동 생성된 ID 반환
- `JdbcTemplate`의 `update()` 메서드를 사용해 예약 삭제

## 8단계 - 시간 관리 기능
- `time` 테이블을 생성해서 예약 가능한 시간 관리
- 시간 추가, 조회, 삭제 API 구현
  - `POST /times`: 시간 등록 후 `201 Created` 반환
  - `GET /times`: 시간 목록과 `200 OK` 반환
  - `DELETE /times/{id}`: 시간 삭제 후 `204 No Content` 반환
- 시간 중복 등록 시 `409 Conflict` 반환
- 존재하지 않는 시간 삭제 시 `404 Not Found` 반환

## 9단계 - 기존 코드 수정 (예약과 시간 연동)
- 예약 관리 화면을 `templates/new-reservation.html`로 변경
- 예약 생성 시 시간 문자열 대신 등록된 시간의 ID를 전달하도록 변경
  ```json
  {
    "name": "브라운",
    "date": "2027-08-05",
    "time": 1
  }
  ```
- `Reservation`이 `Time` 객체를 참조하도록 변경
- `reservation` 테이블의 시간 컬럼을 `time_id`로 변경하고 외래키 설정
- `INNER JOIN`으로 예약 정보와 시간 정보를 함께 조회
- 동일한 날짜와 시간의 중복 예약을 막기 위해 `(date, time_id)`에 UNIQUE 제약조건 설정
- 예외 처리
  - 등록되지 않은 시간 ID로 예약하면 `404 Not Found` 반환
  - 예약에서 사용 중인 시간을 삭제하면 `409 Conflict` 반환

## 10단계 - 계층화 리팩토링
- 계층별 책임에 따라 클래스 분리
  - Controller: HTTP 요청 처리 및 응답 생성
  - Service: 비즈니스 흐름 조합
  - Repository: SQL 실행 및 조회 결과를 도메인 객체로 변환
  - Domain: 필수 값 검증, 과거 예약 제한 등 비즈니스 규칙 처리
- Controller의 데이터베이스 접근 로직을 제거하고 Repository로 위임
- `@RestController`, `@Service`, `@Repository`로 스프링 빈 등록

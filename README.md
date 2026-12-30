# Spring 방탈출 예약 관리

## 코드 구조
```
java
└── roomescape
    ├── RoomescapeApplication.java                # 애플리케이션 실행 진입점
    ├── controller
    │   ├── HomeController.java                   # 홈, 예약 관리, 시간 관리 화면 응답
    │   ├── ReservationController.java            # 예약 조회/생성/삭제 API
    │   └── TimeController.java                   # 시간 조회/생성/삭제 API
    ├── service
    │   ├── ReservationService.java               # 예약 비즈니스 로직
    │   └── TimeService.java                      # 시간 비즈니스 로직
    ├── dao
    │   ├── ReservationDao.java                   # 예약 데이터 DB 접근
    │   └── TimeDao.java                          # 시간 데이터 DB 접근
    ├── domain
    │   ├── Reservation.java                      # 예약 도메인 객체
    │   └── Time.java                             # 시간 도메인 객체
    ├── dto
    │   ├── ErrorResponse.java                    # 에러 응답 DTO
    │   ├── ReservationRequest.java               # 예약 생성 요청 DTO, 입력값 검증
    │   ├── ReservationResponse.java              # 예약 응답 DTO
    │   ├── TimeRequest.java                      # 시간 생성 요청 DTO, 입력값 검증
    │   └── TimeResponse.java                     # 시간 응답 DTO
    └── exception
        ├── ErrorCode.java                        # 에러별 상태 코드와 메시지 관리
        ├── GlobalExceptionHandler.java           # 전역 예외 처리
        └── RoomescapeException.java              # ErrorCode를 담는 비즈니스 예외
```

## 1단계 - 홈 화면
- `localhost:8080` 요청 시 어드민 메인 페이지 응답
- 어드민 메인 페이지는 `templates/home.html` 파일 사용

## 2단계 - 예약 조회
- `/reservation` 요청 시 예약 관리 페이지 응답
- 예약 관리 페이지는 `templates/reservation.html` 파일 사용
- 예약 목록 조회 API 구현
- 예약 생성 로직이 아직 없어 정상 동작을 확인하기 위해 임의 데이터를 넣어서 확인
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
    ```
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
- 요청에 문제가 있는 경우 적절한 상태 코드 응답
  - 예약 추가 시 필요한 인자값이 비어있는 경우 `400 Bad Request` 응답
  - 삭제할 예약을 찾을 수 없는 경우 `404 Not Found` 응답
  - 조회할 예약을 찾을 수 없는 경우 `404 Not Found` 응답

## 5단계 - 데이터베이스 적용하기
- H2 데이터베이스 연동
  - `spring-boot-starter-jdbc`, `h2` 의존성 추가
  - `application.properties`에 H2 콘솔 활성화, 데이터베이스 URL 설정
  - `schema.sql`로 애플리케이션 실행 시 `reservation` 테이블 생성

## 6단계 - 데이터 조회하기
- 예약 목록 조회 시 기존 List 대신 데이터베이스에서 조회
- `JdbcTemplate`과 `RowMapper`를 사용해 조회 결과를 `Reservation` 객체로 변환

## 7단계 - 데이터 추가 / 삭제하기
- 예약 추가 / 삭제 시 기존 List 대신 데이터베이스 사용
  - 예약 추가 시 `KeyHolder`로 데이터베이스가 생성한 id를 받아 응답에 사용
  - 예약 삭제 시 삭제된 행이 없으면 `404 Not Found` 응답
- 데이터베이스 접근 로직을 `ReservationDao`로 분리

## 8단계 - 시간 관리 기능
- `/time` 요청 시 시간 관리 페이지 응답
  - 시간 관리 페이지는 `templates/time.html` 파일 사용
- `time` 테이블 추가
- 시간 추가 / 조회 / 삭제 API 구현
  - 시간 추가: `POST /times`
  - 시간 조회: `GET /times`
  - 시간 삭제: `DELETE /times/{id}`
- 삭제할 시간을 찾을 수 없는 경우 `404 Not Found` 응답

## 9단계 - 예약과 시간 연결
- 예약 관리 페이지를 `templates/new-reservation.html` 파일로 변경
- `reservation` 테이블이 `time_id`로 `time` 테이블을 참조하도록 변경
- 예약 추가 시 시간 문자열 대신 시간의 id를 받도록 변경
  - Request
    ```
    POST /reservations HTTP/1.1
    content-type: application/json

    {
      "date": "2023-08-05",
      "name": "브라운",
      "time": "1"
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
      "time": {
        "id": 1,
        "time": "10:00"
      }
    }
    ```
- 예약 조회 시 `INNER JOIN`으로 시간 정보를 함께 조회
- 예외 처리
  - 시간 id의 형식이 올바르지 않은 경우 `400 Bad Request` 응답
  - 예약할 시간을 찾을 수 없는 경우 `404 Not Found` 응답
  - 예약이 있는 시간을 삭제하는 경우 `409 Conflict` 응답

## 10단계 - 계층 분리
- `ReservationService`, `TimeService`를 추가해 컨트롤러의 로직을 분리
  - Controller: 요청과 응답 처리
  - Service: 비즈니스 로직 처리
  - Dao: 데이터베이스 접근

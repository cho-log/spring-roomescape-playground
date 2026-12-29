# 방탈출 예약 관리

## 기능 요구사항

### 메인 페이지

- `localhost:8080` 요청 시 메인 페이지를 응답한다.
- 메인 페이지는 `templates/home.html` 파일을 이용한다.

### 예약 관리 페이지

- `/reservation` 요청 시 예약 관리 페이지를 응답한다.
- 예약 관리 페이지는 `templates/new-reservation.html` 파일을 이용한다.

### 시간 관리 페이지

- `/time` 요청 시 시간 관리 페이지를 응답한다.
- 시간 관리 페이지는 `templates/time.html` 파일을 이용한다.

### 예약 API

- API 명세에 따라 예약 관리 페이지 로드 시 호출되는 예약 목록 조회 API를 구현한다.
- API 명세에 따라 예약 추가 API를 구현한다.
- API 명세에 따라 예약 삭제 API를 구현한다.
- 예약 추가 시 시간은 등록된 시간의 `id`로 받는다. 존재하지 않는 시간이면 `404 Not Found`로 응답한다.
- 이름, 날짜, 시간 중 비어 있는 값이 있으면 `400 Bad Request`로 응답한다.
- 같은 날짜, 같은 시간에는 한 팀만 예약할 수 있다. 이미 예약이 있으면 `409 Conflict`로 응답한다.
- 지난 날짜는 예약할 수 없으며, `400 Bad Request`로 응답한다.
- 예약 관리 페이지에서 예약 추가와 취소가 정상적으로 동작해야 한다.

### 시간 API

- `GET /times`: 등록된 모든 시간을 응답한다.
- `POST /times`: 시간을 저장하고, 생성된 `id`를 포함해 `201 Created`와 `Location` 헤더로 응답한다. 시간이 비어 있으면 `400 Bad Request`로 응답한다.
    - 같은 시간은 한 번만 등록할 수 있다. 이미 등록된 시간이면 `409 Conflict`로 응답한다.
- `DELETE /times/{id}`: 해당 시간을 삭제하고 `204 No Content`로 응답한다. 삭제할 시간이 없으면 `404 Not Found`로 응답한다.
    - 예약에서 사용 중인 시간은 삭제할 수 없으며, `409 Conflict`로 응답한다.

### 데이터베이스

- H2 데이터베이스를 사용하며, `DataSource`는 스프링 부트 자동 구성을 이용한다.
- 애플리케이션 시작 시 `schema.sql`로 `time`, `reservation` 테이블을 생성한다.
    - `time` 컬럼: `id`(자동 증가), `time`(중복 불가)
    - `reservation` 컬럼: `id`(자동 증가), `name`, `date`, `time_id`(`time` 테이블의 `id`를 참조하는 외래 키)
    - `reservation`의 `date`와 `time_id` 조합은 중복될 수 없다.
- 예약과 시간의 조회/추가/삭제는 메모리가 아닌 데이터베이스를 사용한다.
    - 조회: `reservation`과 `time` 테이블을 조인하여 모든 예약을 시간 정보와 함께 응답한다.
    - 추가: 예약을 저장하고, 생성된 `id`를 포함해 `201 Created`와 `Location` 헤더로 응답한다.
    - 삭제: 해당 `id`의 예약을 삭제하고 `204 No Content`로 응답한다. 삭제할 예약이 없으면 `404 Not Found`로 응답한다.

### 레이어드 아키텍처

- 컨트롤러: 웹 요청과 응답을 처리한다.
- 서비스: 비즈니스 흐름을 처리한다. 조회 결과가 없을 때 예외를 던질지 판단한다.
- 리포지토리: 데이터베이스 접근을 담당한다.
- 각 클래스는 스프링 빈으로 등록하고 생성자 주입으로 사용한다.

### 파일 구조
```
src
├── main
│   ├── java
│   │   └── roomescape
│   │       ├── RoomescapeApplication.java
│   │       ├── controller
│   │       │   ├── GlobalExceptionHandler.java
│   │       │   ├── ReservationController.java
│   │       │   ├── TimeController.java
│   │       │   └── ViewController.java
│   │       ├── dto
│   │       │   ├── ReservationRequest.java
│   │       │   └── TimeRequest.java
│   │       ├── exception
│   │       │   ├── DuplicateReservationException.java
│   │       │   ├── DuplicateTimeException.java
│   │       │   ├── NotFoundException.java
│   │       │   ├── NotFoundReservationException.java
│   │       │   ├── NotFoundTimeException.java
│   │       │   ├── PastReservationException.java
│   │       │   └── TimeInUseException.java
│   │       ├── model
│   │       │   ├── Reservation.java
│   │       │   └── Time.java
│   │       ├── repository
│   │       │   ├── ReservationRepository.java
│   │       │   └── TimeRepository.java
│   │       └── service
│   │           ├── ReservationService.java
│   │           └── TimeService.java
│   └── resources
│       ├── application.properties
│       ├── schema.sql
│       ├── static
│       └── templates
└── test
    └── java
        └── roomescape
            └── MissionStepTest.java
```
 
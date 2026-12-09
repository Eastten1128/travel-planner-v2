# TravelPlanner

## 프로젝트 개요

Google 계정으로 로그인해 여행 기간과 활동을 관리하는 웹 애플리케이션입니다. 관광공사 Tour API로 장소를 검색하고 OpenAI 추천을 플래너에 저장한 뒤 시간, 장소, 메모와 예산을 편집할 수 있습니다.

## 사용 아키텍처

React → Axios → Spring MVC 컨트롤러 → 서비스 → Spring Data JPA → MySQL 순으로 요청을 처리합니다. Spring Security가 Google OAuth2 로그인과 JWT 인증을 담당합니다. 백엔드는 Tour API와 OpenAI를 호출하고 브라우저는 Google Maps를 사용합니다.

## 로컬 실행

1. JDK 21, MySQL, Node.js와 npm을 준비합니다. 백엔드와 프런트엔드 각 폴더에서 최초 설정 시 `.env.example`을 `.env`로 복사하고 비어 있는 값을 입력합니다. 기존 로컬 설정 파일은 보존하세요.
2. 백엔드의 DB 접속 정보, JWT 서명 키, Google OAuth 클라이언트, Tour API 및 OpenAI 키를 설정합니다. Google에 백엔드의 `/login/oauth2/code/google` 콜백 주소를 등록합니다.
3. `skuniv-6885-main`에서 `.\gradlew.bat bootRun`을 실행합니다. Spring은 현재 폴더의 .env를 properties 형식으로 읽습니다.
4. `travel-planner-frontend-ktcloud`에서 `npm ci`와 `npm start`를 실행합니다. 기본 프런트엔드는 localhost:3000, 백엔드는 localhost:8080입니다. 브라우저에 포함되는 Maps 키에는 사용 도메인과 API 제한을 설정합니다.

## ER Diagram

```mermaid
erDiagram
    USERS ||--o{ PLANNER : owns
    PLANNER ||--o{ TODAY_PLAN : contains
    PLACE_TYPE o|--o{ TODAY_PLAN : classifies
    USERS {
        bigint id PK
        string email UK
        string role
    }
    PLANNER {
        bigint planner_no PK
        bigint user_id FK
        date planner_startday
        date planner_endday
        string planner_title
    }
    TODAY_PLAN {
        bigint today_plan_id PK
        bigint planner_no FK
        int today_no
        int today_type FK
        datetime start_at
        datetime end_at
        string place_name
        string memo
        int budget_amount
    }
    PLACE_TYPE {
        int type_code PK
        string type_name UK
    }
```

Planner는 여행 기간과 제목을, TodayPlan은 개별 활동의 시각·장소·메모·예산을 저장합니다. 한 플래너 안에서 today_no는 유일합니다.

## API Endpoint

| HTTP | 경로 |
|---|---|
| POST | `/api/place-types` |
| GET | `/api/place-types/{typeCode}` |
| GET | `/api/place-types` |
| PUT | `/api/place-types/{typeCode}` |
| DELETE | `/api/place-types/{typeCode}` |
| POST | `/api/planners` |
| GET | `/api/planners/{plannerNo}` |
| GET | `/api/planners` |
| PUT | `/api/planners/{plannerNo}` |
| DELETE | `/api/planners/{plannerNo}` |
| POST | `/api/today-plans` |
| GET | `/api/today-plans/{todayPlanId}` |
| GET | `/api/today-plans` |
| PUT | `/api/today-plans/{todayPlanId}` |
| DELETE | `/api/today-plans/{todayPlanId}` |
| GET | `/api/tours/search` |
| GET | `/api/tours/location` |
| POST | `/api/chat/travel` |
| POST | `/api/chat/auto-plan` |
| POST | `/auth/additional-info` |
| GET | `/user/additionalInfo/check` |

플래너 목록은 선택적 `userId`, 세부 일정 목록은 `plannerNo`를 받습니다. 관광 검색은 `keyword`, 위치 검색은 `mapX`(경도)와 `mapY`(위도)를 받습니다. AI 요청 본문에는 `message`를 전달합니다. JWT 인증 요청은 `Authorization: Bearer <token>` 헤더를 사용합니다. Google 로그인 시작 경로는 `/oauth2/authorization/google`입니다.

## 검증 방법

- 백엔드 폴더에서 `.\gradlew.bat build`를 실행합니다. 테스트는 H2에서 Spring MVC 매핑과 JWT를 사용하는 장소 유형 CRUD를 확인합니다.
- 프런트엔드 폴더에서 `npm run build`와 `npm test -- --watchAll=false --runInBand`를 실행합니다. 채팅과 자동 일정 생성 요청의 경로 및 본문을 검사합니다.
- 실제 외부 연동을 확인하려면 개발용 자격 증명을 입력한 뒤 Google 로그인, 관광지 검색, AI 추천 저장을 순서대로 실행합니다. JWT 서명 키는 32바이트 이상의 난수를 Base64로 인코딩해 설정합니다.

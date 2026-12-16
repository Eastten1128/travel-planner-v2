# TravelPlanner 프런트엔드

환경 설정과 실행 방법, ERD 및 API 목록은 [프로젝트 README](../README.md)를 참고하세요.

## 화면과 폴더

라우트는 `src/App.js`에서 연결합니다.

| 폴더 | 역할 |
|---|---|
| `src/pages/home` | 비로그인 메인 화면 GuestHomePage |
| `src/pages/planner` | 로그인 후 플래너 목록 PlannerListPage와 일정 상세 PlannerDetailPage |
| `src/pages/auth` | 회원 추가 정보 입력과 로그인 실패 화면 |
| `src/pages/chat` | AI 여행 대화 화면 |
| `src/components` | 내비게이션, 레이아웃, 플래너, 장소 검색·지도, 채팅 UI |
| `src/api` | 공통 HTTP 클라이언트와 기능별 API 호출 |

## 지도 장소 상세

지도 기본 장소 아이콘의 상세 정보를 조회하려면 프런트엔드 Maps 키가 속한 Google Cloud 프로젝트에서 **Places API (New)**를 활성화하고 키의 허용 API에 추가합니다. **Maps JavaScript API**는 지도를 표시하는 데 사용합니다.

지도 아이콘을 누르면 Google 장소 상세가 열립니다. 관광지 검색 결과의 제목을 누르면 TourAPI 검색 결과의 정보가 열리고, 지도에서 번호 핀을 누르면 해당 일정의 편집 화면이 열립니다.

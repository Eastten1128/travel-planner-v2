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

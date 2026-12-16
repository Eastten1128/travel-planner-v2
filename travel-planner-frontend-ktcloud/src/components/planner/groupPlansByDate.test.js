import { getPlannerMarkers, groupPlansByDate } from "./groupPlansByDate";

test("날짜와 일정 순서대로 번호를 붙이고 좌표가 없는 일정은 지도에서만 생략한다", () => {
  const plans = [
    { planDate: "2026-12-22", todayNo: 1, title: "시장", latitude: 35, longitude: 129 },
    { planDate: "2026-12-21", todayNo: 4, title: "박물관", latitude: 37, longitude: 127 },
    { planDate: "2026-12-21", todayNo: 3, title: "이동", latitude: null, longitude: null },
  ];
  const markers = (items) => getPlannerMarkers(groupPlansByDate("2026-12-20", "2026-12-23", items));
  expect(markers(plans)).toEqual([
    { plan: plans[1], label: 2, title: "박물관", position: { lat: 37, lng: 127 } },
    { plan: plans[0], label: 3, title: "시장", position: { lat: 35, lng: 129 } },
  ]);
  expect(markers(plans.slice(0, 2)).map(marker => marker.label)).toEqual([1, 2]);
  expect(markers([])).toEqual([]);
});

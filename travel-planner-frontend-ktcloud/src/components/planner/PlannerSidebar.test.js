import { fireEvent, render, screen, within } from "@testing-library/react";
import PlannerSidebar from "./PlannerSidebar";

test("여행 기간의 빈 날짜를 표시하고 장소 추가에 선택 날짜를 전달한다", () => {
  const addPlace = jest.fn();
  render(<PlannerSidebar plannerStartday="2026-12-20" plannerEndday="2026-12-23"
    onAddPlace={addPlace} todayPlans={[
      { id: 1, startDate: "2026-12-21", startAt: "15:00", title: "시장" },
      { id: 2, startDate: "2026-12-21", startAt: "09:00", title: "박물관" },
    ]} />);
  expect(screen.getAllByRole("heading").map(node => node.textContent)).toEqual([
    "12월 20일 (1일차)", "12월 21일 (2일차)", "12월 22일 (3일차)", "12월 23일 (4일차)",
  ]);
  const day = screen.getByText("12월 21일 (2일차)").closest("section");
  expect(day.textContent.indexOf("박물관")).toBeLessThan(day.textContent.indexOf("시장"));
  expect(within(day).getAllByRole("button").pop()).toHaveAccessibleName("12월 21일 (2일차) 장소 추가");
  fireEvent.click(screen.getByRole("button", { name: "12월 23일 (4일차) 장소 추가" }));
  expect(addPlace).toHaveBeenCalledWith("2026-12-23");
});

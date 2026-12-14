import { act, fireEvent, render, screen } from "@testing-library/react";
import ItineraryItemDetails from "./ItineraryItemDetails";

test("선택된 일차를 날짜로 표시하고 시간 없이 저장한다", async () => {
  const save = jest.fn();
  render(<ItineraryItemDetails place={{ title: "박물관", planDate: "2026-12-22" }}
    plannerStartday="2026-12-20" plannerEndday="2026-12-23" onSave={save} />);
  expect(screen.getByLabelText("일정 날짜")).toHaveValue("2026-12-22");
  await act(async () => fireEvent.click(screen.getByRole("button", { name: "저장" })));
  expect(save).toHaveBeenCalledWith({
    plannerNo: null, placeName: "박물관", planDate: "2026-12-22", budgetAmount: null, memo: "",
  });
});

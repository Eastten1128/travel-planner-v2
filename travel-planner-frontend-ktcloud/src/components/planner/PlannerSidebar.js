import React from "react";
import { groupPlansByDate } from "./groupPlansByDate";

const formatTimeHM = (value) => String(value ?? "").match(/(?:^|T| )(\d{2}:\d{2})/)?.[1];

const PlannerSidebar = ({
  plannerTitle = "",
  onTitleChange,
  onAddPlace,
  todayPlans = [],
  plannerStartday,
  plannerEndday,
  onSelectPlan,
  selectedPlanId,
  onRemove,
  onSave,
}) => {
  const groups = groupPlansByDate(plannerStartday, plannerEndday, todayPlans);
  const totalBudget = todayPlans.reduce((sum, plan) => sum + (Number(plan.budgetAmount ?? plan.budget_amount ?? plan.budget) || 0), 0);

  return (
    <aside className="flex h-full min-h-[360px] flex-col rounded-3xl bg-white p-5 shadow-sm ring-1 ring-gray-100">
      <div className="flex items-center gap-3">
        <div className="flex-1">
          <label className="text-xs font-semibold text-gray-500">플래너 제목</label>
          <input
            value={plannerTitle}
            onChange={(event) => onTitleChange(event.target.value)}
            className="mt-1 w-full rounded-2xl border border-gray-200 bg-gray-50 px-3 py-2 text-sm font-semibold text-gray-800 outline-none transition focus:border-gray-400 focus:bg-white"
          />
        </div>
        <button
          type="button"
          onClick={onSave}
          className="mt-5 whitespace-nowrap rounded-2xl bg-gray-900 px-4 py-2 text-xs font-semibold text-white shadow-sm transition hover:opacity-90"
        >
          저장
        </button>
      </div>

      <div className="my-4 h-px w-full bg-gray-100" />

      <div className="flex flex-1 min-h-0 flex-col gap-3 overflow-y-auto pr-2">
        <div className="flex items-center justify-between">
          <p className="text-sm font-semibold text-gray-900">오늘의 일정</p>
          <span className="text-xs font-medium text-emerald-600">{todayPlans.length}개</span>
        </div>
        {/* 합산된 금액을 "(총 예산 : N원)" 형식으로 표시 */}
        <p className="-mt-1 text-xs font-semibold text-gray-700">
          (총 예산 : {totalBudget.toLocaleString()}원)
        </p>

        {groups.length === 0 ? (
          <p className="rounded-2xl bg-gray-50 px-4 py-3 text-xs text-gray-500">
            추가한 일정이 없습니다. 검색 결과에서 "추가" 버튼을 눌러 일정을 등록하세요.
          </p>
        ) : (
          <div className="space-y-4">
            {groups.map((group) => (
              <section key={group.date || "undated"} className="space-y-2 border-b border-gray-100 pb-4">
                <h3 className="text-sm font-bold text-gray-800">
                  {group.label}
                </h3>
                <div className="ml-2 space-y-2 border-l-2 border-dashed border-gray-300 pl-4">
                  {group.plans.map((plan) => {
                    const planId = plan.todayPlanNo ?? plan.todayPlanId ?? plan.id;
                    const title = plan.placeName || plan.title || "이름 없는 일정";
                    const image = plan.imageUrl || plan.image || plan.thumbnail;
                    const address = plan.addr || plan.address;
                    const startLabel = formatTimeHM(plan.startAt ?? plan.start_at);
                    const endLabel = formatTimeHM(plan.endAt ?? plan.end_at);
                    const isSelected = planId != null && selectedPlanId === planId;
                    return (
                      <div
                        key={planId ?? title}
                        onClick={() => onSelectPlan(plan)}
                        className={`relative flex cursor-pointer items-center justify-between gap-3 rounded-2xl border px-3 py-2 shadow-sm transition hover:bg-gray-50 ${
                          isSelected
                            ? "border-emerald-500 bg-emerald-50 shadow"
                            : "border-gray-100 bg-white"
                        }`}
                      >
                        <span aria-hidden="true" className="absolute -left-[23px] top-5 h-2.5 w-2.5 rounded-full border-2 border-emerald-500 bg-white" />
                        {image ? (
                          <img
                            src={image}
                            alt={title}
                            className="h-12 w-12 flex-shrink-0 rounded-xl object-cover"
                          />
                        ) : (
                          <div className="h-12 w-12 flex-shrink-0 rounded-xl bg-gray-100" />
                        )}
                        <div className="min-w-0 flex-1">
                          <p className="truncate text-sm font-semibold text-gray-900">
                            {title}
                          </p>
                          {/* 일정의 시작/종료 시간을 "HH:MM ~ HH:MM" 형식으로 표시 */}
                          {startLabel && endLabel && (
                            <p className="text-[11px] font-medium text-gray-700">
                              {startLabel} ~ {endLabel}
                            </p>
                          )}
                          <p className="text-[11px] font-medium text-gray-500">
                            {plan.todayPlanNo || plan.todayPlanId ? "저장됨" : "임시"}
                          </p>
                          {address && (
                            <p className="truncate text-xs text-gray-500">{address}</p>
                          )}
                        </div>
                        <button
                          type="button"
                          className="rounded-xl bg-red-50 px-3 py-1 text-xs font-semibold text-red-600 transition hover:bg-red-100"
                          onClick={(event) => { event.stopPropagation(); onRemove(planId, plan); }}
                        >
                          삭제
                        </button>
                      </div>
                    );
                  })}
                  {group.date && (
                    <button type="button" aria-label={group.label + " 장소 추가"} onClick={() => onAddPlace(group.date)}
                      className="relative rounded-lg px-3 py-2 text-sm font-semibold text-emerald-700 hover:bg-emerald-50 focus-visible:outline-emerald-600">
                      <span aria-hidden="true" className="absolute -left-[22px] top-1/2 h-2.5 w-2.5 -translate-y-1/2 rounded-full border-2 border-gray-300 bg-white" />
                      ＋ 장소 추가
                    </button>
                  )}
                </div>
              </section>
            ))}
          </div>
        )}
      </div>
    </aside>
  );
};

export default PlannerSidebar;

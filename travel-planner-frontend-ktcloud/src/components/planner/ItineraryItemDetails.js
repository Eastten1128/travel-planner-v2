// 일정 상세 편집 패널 - 선택된 TodayPlan 정보를 수정/저장
import React, { useEffect, useState } from "react";

export default function ItineraryItemDetails({
  place,
  onSave,
  onCancel,
  plannerStartday,
  plannerEndday,
}) {
  const [placeName, setPlaceName] = useState(place.title || place.placeName || "");
  const [planDate, setPlanDate] = useState(place.planDate || "");

  const [budgetAmount, setBudgetAmount] = useState(place.budgetAmount ?? "");
  const [memo, setMemo] = useState(place.memo || "");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    setPlaceName(place.title || place.placeName || "");
    setPlanDate(place.planDate || "");
    setBudgetAmount(
      place.budgetAmount === null || place.budgetAmount === undefined ? "" : place.budgetAmount
    );
    setMemo(place.memo || "");
  }, [place]);

  const handleSave = async () => {
    if (!placeName.trim()) {
      alert("장소명을 입력하세요.");
      return;
    }
    if (planDate && ((plannerStartday && planDate < plannerStartday) ||
        (plannerEndday && planDate > plannerEndday))) {
      alert("여행 기간 내 날짜를 선택하세요.");
      return;
    }

    const numericBudget = Number(budgetAmount);
    if (budgetAmount !== "" && Number.isNaN(numericBudget)) {
      alert("예산은 숫자로 입력해주세요.");
      return;
    }

    try {
      setSaving(true);
      await onSave({
        plannerNo: place.plannerNo ?? null,
        placeName: placeName.trim(),
        planDate: planDate || null,
        budgetAmount:
          budgetAmount === "" || Number.isNaN(numericBudget) ? null : numericBudget,
        memo,
      });
    } finally {
      setSaving(false);
    }
  };

  return (
    <aside className="w-full max-w-md rounded-3xl bg-white p-5 shadow-lg ring-1 ring-gray-200">
      <h3 className="text-xl font-bold text-gray-900">
        {place.title || placeName || "선택된 일정"}
      </h3>
      {place.imageUrl && (
        <img
          src={place.imageUrl}
          alt={placeName || place.title}
          className="mt-3 h-48 w-full rounded-2xl object-cover"
        />
      )}

      {place.addr && <p className="mt-2 text-sm text-gray-600">{place.addr}</p>}

      <div className="mt-4 space-y-3 text-sm">
        <label className="flex items-center gap-3 text-xs font-semibold text-gray-500">
          일정 날짜
          <input
            type="date"
            value={planDate}
            min={plannerStartday || undefined}
            max={plannerEndday || undefined}
            onChange={(event) => setPlanDate(event.target.value)}
            className="min-w-0 flex-1 rounded-2xl border border-gray-200 bg-gray-50 px-3 py-2 text-sm"
          />
        </label>
        <div>
          <label className="mb-1 block text-xs font-semibold text-gray-500">활동 장소명</label>
          <input
            className="w-full rounded-2xl border border-gray-200 bg-gray-50 px-3 py-2 text-sm outline-none transition focus:border-gray-400 focus:bg-white"
            value={placeName}
            onChange={(e) => setPlaceName(e.target.value)}
          />
        </div>
        <div className="flex items-center gap-2">
          <label className="text-xs font-semibold text-gray-500">예산</label>
          <input
            type="number"
            className="w-28 rounded-2xl border border-gray-200 bg-gray-50 px-3 py-2 text-sm outline-none transition focus:border-gray-400 focus:bg-white"
            value={budgetAmount}
            onChange={(e) => setBudgetAmount(e.target.value)}
            min="0"
          />
          <span className="text-xs text-gray-600">원</span>
        </div>
        <div>
          <label className="mb-1 block text-xs font-semibold text-gray-500">메모</label>
          <textarea
            rows={5}
            className="w-full rounded-2xl border border-gray-200 bg-gray-50 p-3 text-sm outline-none transition focus:border-gray-400 focus:bg-white"
            value={memo}
            onChange={(e) => setMemo(e.target.value)}
          />
        </div>
      </div>

      <div className="mt-5 flex items-center justify-end gap-3">
        <button
          className="rounded-2xl border border-gray-200 px-4 py-2 text-sm font-semibold text-gray-700 transition hover:bg-gray-50"
          onClick={onCancel}
          type="button"
        >
          취소
        </button>
        <button
          className="rounded-2xl bg-emerald-600 px-4 py-2 text-sm font-semibold text-white shadow-sm transition hover:bg-emerald-700"
          onClick={handleSave}
          type="button"
          disabled={saving}
        >
          {saving ? "저장 중..." : "저장"}
        </button>
      </div>
    </aside>
  );
}

const dateKey = (value) => String(value ?? "").match(/^\d{4}-\d{2}-\d{2}/)?.[0];
const monthDay = (date) => {
  const [, month, day] = date.split("-");
  return `${Number(month)}월 ${Number(day)}일`;
};

export function groupPlansByDate(start, end, plans) {
  const groups = new Map();
  const first = dateKey(start);
  const last = dateKey(end);
  if (first && last) {
    const cursor = new Date(first + "T00:00:00Z");
    const stop = new Date(last + "T00:00:00Z");
    while (cursor <= stop) {
      const date = cursor.toISOString().slice(0, 10);
      groups.set(date, { date, label: `${monthDay(date)} (${groups.size + 1}일차)`, plans: [] });
      cursor.setUTCDate(cursor.getUTCDate() + 1);
    }
  }

  for (const plan of plans) {
    const date = dateKey(plan.planDate);
    if (!groups.has(date)) {
      groups.set(date, { date, label: date ? monthDay(date) : "날짜 미지정", plans: [] });
    }
    groups.get(date).plans.push(plan);
  }

  for (const group of groups.values()) {
    group.plans.sort((a, b) => (a.todayNo ?? Infinity) - (b.todayNo ?? Infinity));
  }
  let nextVisitNumber = 1;
  return [...groups.values()]
    .sort((a, b) => (a.date ?? "z").localeCompare(b.date ?? "z"))
    .map((group) => {
      const firstVisitNumber = nextVisitNumber;
      nextVisitNumber += group.plans.length;
      return { ...group, firstVisitNumber };
    });
}

export function getPlannerMarkers(groups) {
  return groups.flatMap(({ plans, firstVisitNumber }) =>
    plans.flatMap((plan, index) => {
      const { latitude, longitude } = plan;
      if (!Number.isFinite(latitude) || !Number.isFinite(longitude) ||
          Math.abs(latitude) > 90 || Math.abs(longitude) > 180) {
        return [];
      }
      return [{
        plan,
        label: firstVisitNumber + index,
        title: plan.placeName || plan.title || "이름 없는 일정",
        position: { lat: latitude, lng: longitude },
      }];
    })
  );
}

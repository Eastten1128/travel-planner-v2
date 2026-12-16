import { useEffect, useState } from "react";
import { importLibrary } from "@googlemaps/js-api-loader";

const GOOGLE_FIELDS = [
  "displayName", "formattedAddress", "regularOpeningHours",
  "nationalPhoneNumber", "websiteURI", "googleMapsURI", "accessibilityOptions",
];

function safeWebUrl(value) {
  if (!value) return null;
  try {
    const url = new URL(value);
    return ["http:", "https:"].includes(url.protocol) ? url.href : null;
  } catch {
    return null;
  }
}

export default function PlaceDetailsPanel({ place, onClose }) {
  const googleId = place.source === "google" ? place.placeId : null;
  const [result, setResult] = useState(null);
  const [attempt, setAttempt] = useState(0);

  useEffect(() => {
    if (!googleId) return;
    let active = true;

    async function loadDetails() {
      try {
        const { Place } = await importLibrary("places");
        if (!active) return;
        const details = new Place({ id: googleId, requestedLanguage: "ko" });
        await details.fetchFields({ fields: GOOGLE_FIELDS });
        if (active) setResult({ details });
      } catch {
        if (active) setResult({ failed: true });
      }
    }

    loadDetails();
    return () => { active = false; };
  }, [googleId, attempt]);

  const google = result?.details;
  const tour = place.tour;
  const title = google?.displayName || tour?.title || "장소 상세";
  const address = google?.formattedAddress || [tour?.addr1, tour?.addr2].filter(Boolean).join(" ");
  const phone = google?.nationalPhoneNumber || tour?.tel;
  const hours = google?.regularOpeningHours?.weekdayDescriptions;
  const accessible = google?.accessibilityOptions?.hasWheelchairAccessibleEntrance;
  const website = safeWebUrl(google?.websiteURI);
  const mapUrl = safeWebUrl(google?.googleMapsURI);
  const photoUrl = safeWebUrl(tour?.firstimage);
  const attributions = google?.attributions ?? [];

  return (
    <aside aria-label="장소 상세" className="w-full rounded-3xl bg-white p-4 shadow-lg ring-1 ring-gray-200">
      <div className="flex items-start justify-between gap-2">
        <h2 className="min-w-0 break-words text-lg font-bold text-gray-900">{title}</h2>
        <button type="button" onClick={onClose} className="shrink-0 rounded-lg px-2 py-1 text-sm text-gray-600 hover:bg-gray-100">
          닫기
        </button>
      </div>

      {googleId && !result && <p role="status" className="mt-3 text-sm text-gray-600">장소 정보를 불러오는 중입니다.</p>}
      {result?.failed && (
        <div className="mt-3 space-y-2">
          <p role="alert" className="text-sm text-red-700">장소 정보를 불러오지 못했습니다.</p>
          <button
            type="button"
            className="rounded-lg border px-3 py-1 text-sm"
            onClick={() => { setResult(null); setAttempt((previous) => previous + 1); }}
          >
            다시 시도
          </button>
        </div>
      )}

      {(google || tour) && (
        <div className="mt-3 space-y-3 break-words text-sm text-gray-700">
          {photoUrl && <img src={photoUrl} alt={title} className="h-32 w-full rounded-xl object-cover" />}
          {address && <p>{address}</p>}
          {phone && <p>{phone}</p>}
          {!!hours?.length && (
            <div>
              <h3 className="font-semibold">영업시간</h3>
              <ul className="mt-1 space-y-1">{hours.map((entry) => <li key={entry}>{entry}</li>)}</ul>
            </div>
          )}
          {typeof accessible === "boolean" && (
            <p>휠체어 이용 가능 입구 {accessible ? "있음" : "없음"}</p>
          )}
          {(website || mapUrl) && (
            <div className="flex flex-wrap gap-x-3 gap-y-1">
              {website && <a href={website} target="_blank" rel="noreferrer" className="font-semibold text-emerald-700 underline">공식 홈페이지</a>}
              {mapUrl && <a href={mapUrl} target="_blank" rel="noreferrer" className="font-semibold text-emerald-700 underline">Google Maps에서 보기</a>}
            </div>
          )}
          <p className="text-xs text-gray-500">{google ? "Google Maps" : "한국관광공사 TourAPI"}</p>
          {attributions.map(({ provider, providerURI }) => {
            const url = safeWebUrl(providerURI);
            return provider && (
              <p key={provider + providerURI} className="text-xs text-gray-500">
                {url ? <a href={url} target="_blank" rel="noreferrer" className="underline">{provider}</a> : provider}
              </p>
            );
          })}
        </div>
      )}
    </aside>
  );
}

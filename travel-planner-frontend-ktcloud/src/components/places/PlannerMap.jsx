import { useEffect, useRef, useState } from "react";
import { importLibrary, setOptions } from "@googlemaps/js-api-loader";

let mapsPromise;

function loadMaps() {
  if (!mapsPromise) {
    setOptions({ key: process.env.REACT_APP_GOOGLE_MAPS_API_KEY });
    mapsPromise = Promise.all([
      importLibrary("maps"),
      importLibrary("marker"),
    ]);
  }

  return mapsPromise;
}

export default function PlannerMap({ markers }) {
  const containerRef = useRef(null);
  const [mapContext, setMapContext] = useState(null);
  const [loadFailed, setLoadFailed] = useState(false);

  useEffect(() => {
    let active = true;

    /*AdvancedMarkerElement: 핀의 좌표, PinElement: 핀 번호 */
    loadMaps()
      .then(([{ Map }, { AdvancedMarkerElement, PinElement }]) => {
        if (!active || !containerRef.current) return;

        const map = new Map(containerRef.current, {
          center: { lat: 37.5665, lng: 126.978 },
          zoom: 12,
          mapId: process.env.REACT_APP_GOOGLE_MAPS_MAP_ID || "DEMO_MAP_ID",
        });

        setMapContext({ map, AdvancedMarkerElement, PinElement });
      })
      .catch(() => {
        if (active) setLoadFailed(true);
      });

    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    if (!mapContext) return;

    const { map, AdvancedMarkerElement, PinElement } = mapContext;
    const renderedMarkers = markers.map(({ position, title, label }) => {
      const marker = new AdvancedMarkerElement({
        map,
        position,
        title: `${label}. ${title}`,
      });

      marker.append(new PinElement({ glyphText: String(label) }));
      return marker;
    });

    return () => {
      renderedMarkers.forEach((marker) => {
        marker.map = null;
      });
    };
  }, [mapContext, markers]);

  if (loadFailed) return <p role="alert">지도를 불러오지 못했습니다.</p>;

  return <div ref={containerRef} className="h-full w-full" />;
}
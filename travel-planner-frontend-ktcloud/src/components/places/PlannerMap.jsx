import { useEffect, useRef, useState } from "react";
import { importLibrary, setOptions } from "@googlemaps/js-api-loader";

let mapsPromise;

function loadMaps() {
  if (!mapsPromise) {
    setOptions({ key: process.env.REACT_APP_GOOGLE_MAPS_API_KEY });
    mapsPromise = Promise.all([
      importLibrary("maps"),
      importLibrary("marker"),
      importLibrary("core"),
    ]);
  }

  return mapsPromise;
}

export default function PlannerMap({ markers, onPlaceSelect, onPlanSelect }) {
  const containerRef = useRef(null);
  const [mapContext, setMapContext] = useState(null);
  const [loadFailed, setLoadFailed] = useState(false);

  useEffect(() => {
    let active = true;

    /*AdvancedMarkerElement: 핀의 좌표, PinElement: 핀 번호 */
    loadMaps()
      .then(([{ Map }, { AdvancedMarkerElement, PinElement }, { LatLngBounds }]) => {
        if (!active || !containerRef.current) return;

        const map = new Map(containerRef.current, {
          center: { lat: 37.5665, lng: 126.978 },
          zoom: 12,
          mapId: process.env.REACT_APP_GOOGLE_MAPS_MAP_ID || "DEMO_MAP_ID",
        });

        setMapContext({ map, AdvancedMarkerElement, PinElement, LatLngBounds });
      })
      .catch(() => {
        if (active) setLoadFailed(true);
      });

    return () => {
      active = false;
    };
  }, []);

  const map = mapContext?.map;

  useEffect(() => {
    if (!map || !onPlaceSelect) return;

    const listener = map.addListener("click", (event) => {
      if (!event.placeId) return;
      event.stop();
      onPlaceSelect(event.placeId);
    });

    return () => listener.remove();
  }, [map, onPlaceSelect]);

  useEffect(() => {
    if (!mapContext) return;

    const { map, AdvancedMarkerElement, PinElement, LatLngBounds } = mapContext;
    const renderedMarkers = markers.map(({ position, title, label, plan }) => {
      const marker = new AdvancedMarkerElement({
        map,
        position,
        title: `${label}. ${title}`,
        gmpClickable: Boolean(onPlanSelect),
      });

      marker.append(new PinElement({ glyphText: String(label) }));
      const selectPlan = () => onPlanSelect?.(plan);
      marker.addEventListener("gmp-click", selectPlan);
      return { marker, selectPlan };
    });

    if (markers.length === 1) {
      map.panTo(markers[0].position);
      map.setZoom(14);
    } else if (markers.length > 1) {
      const bounds = new LatLngBounds();
      markers.forEach(({ position }) => bounds.extend(position));
      map.fitBounds(bounds);
    }

    return () => {
      renderedMarkers.forEach(({ marker, selectPlan }) => {
        marker.removeEventListener("gmp-click", selectPlan);
        marker.map = null;
      });
    };
  }, [mapContext, markers, onPlanSelect]);

  if (loadFailed) return <p role="alert">지도를 불러오지 못했습니다.</p>;

  return <div ref={containerRef} className="h-full w-full" />;
}
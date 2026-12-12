package sw.skuniv.travelplanner.placetype.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sw.skuniv.travelplanner.placetype.dto.PlaceTypeRequest;
import sw.skuniv.travelplanner.placetype.dto.PlaceTypeResponse;
import sw.skuniv.travelplanner.placetype.service.PlaceTypeService;

import java.util.List;

/**
 * 장소 유형 메타데이터를 관리하는 HTTP 엔드포인트 제공
 */
@RestController
@RequestMapping("/api/place-types")
@RequiredArgsConstructor
public class PlaceTypeController {
    private final PlaceTypeService placeTypeService;

    /**
     * 장소 유형 생성 요청 본문을 받아 저장된 결과를 반환한다.
     * @param request 생성할 장소 유형 정보를 담은 요청 본문
     * @return 생성된 장소 유형을 담은 응답
     */
    @PostMapping
    public ResponseEntity<PlaceTypeResponse> createPlaceType(@RequestBody PlaceTypeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(placeTypeService.createPlaceType(request));
    }

    /**
     * typeCode로 특정 장소 유형을 조회한다.
     * @param typeCode 조회할 장소 유형 코드
     * @return 조회된 장소 유형을 담은 200 응답
     */
    @GetMapping("/{typeCode}")
    public ResponseEntity<PlaceTypeResponse> getPlaceType(@PathVariable Integer typeCode) {
        return ResponseEntity.ok(placeTypeService.getPlaceType(typeCode));
    }

    /**
     * 등록된 모든 장소 유형을 조회한다.
     * @return
     */
    @GetMapping
    public ResponseEntity<List<PlaceTypeResponse>> getPlaceTypes() {
        return ResponseEntity.ok(placeTypeService.getPlaceTypes());
    }

    /**
     * 지정한 장소 유형 코드를 새로운 정보로 갱신한다.
     * @param typeCode 수정할 장소 유형 코드.
     * @param request 수정된 장소 유형 정보를 담은 request
     * @return 갱신된 장소 유형
     */
    @PutMapping("/{typeCode}")
    public ResponseEntity<PlaceTypeResponse> updatePlaceType(@PathVariable Integer typeCode,
                                                             @RequestBody PlaceTypeRequest request) {
        return ResponseEntity.ok(placeTypeService.updatePlaceType(typeCode, request));
    }

    /**
     *
     * @param typeCode 삭제할 장소 유형 코드
     * @return 성공 시 204
     */
    @DeleteMapping("/{typeCode}")
    public ResponseEntity<Void> deletePlaceType(@PathVariable Integer typeCode) {
        placeTypeService.deletePlaceType(typeCode);
        return ResponseEntity.noContent().build();
    }
}
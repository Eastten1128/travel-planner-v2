package sw.skuniv.travelplanner.DI.dto.placetype;

import lombok.Builder;
import lombok.Getter;

/*
조회용 장소 유형 정보를 클라이언트에 반환
 */
@Getter
@Builder
public class PlaceTypeResponse {
    private final Integer typeCode;
    private final String typeName;
}

package sw.skuniv.travelplanner.DI.dto.placetype;

import lombok.Getter;
import lombok.Setter;

/*
장소 유형 생성 또는 수정을 위한 클라이언트 입력값 전달.
 */
@Getter
@Setter
public class PlaceTypeRequest {
    private Integer typeCode;
    private String typeName;
}

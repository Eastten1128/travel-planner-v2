package sw.skuniv.travelplanner.placetype.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * 일별 일정 항목에 사용할 장소 분류 정보
 */
@Getter
@Setter
@Entity
@Table(name = "place_type")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlaceType {
    @Id
    @Column(name = "type_code")
    private Integer typeCode;

    @Column(name = "type_name", nullable = false, unique = true)
    private String typeName;

    /**
     *
     * @param typeCode 장소 유형을 구분하는 식별 코드
     * @param typeName 사용자에게 표시할 장소 유형명
     */
    @Builder
    public PlaceType(Integer typeCode, String typeName) {
        this.typeCode = typeCode;
        this.typeName = typeName;
    }

    /**
     *
     * @param typeName 수정할 장소 유형 명
     */
    public void update(String typeName){
        this.typeName = typeName;
    }


}

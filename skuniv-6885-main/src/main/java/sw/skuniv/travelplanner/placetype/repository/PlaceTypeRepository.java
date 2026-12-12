package sw.skuniv.travelplanner.placetype.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sw.skuniv.travelplanner.placetype.entity.PlaceType;

import java.util.Optional;

public interface PlaceTypeRepository extends JpaRepository<PlaceType, Integer> {

    /**
     * 장소 유형 이름으로 엔티티 조회
     * @param typeName 대소문자를 구분하는 장소 유형명
     * @return 일치하는 장소 유형이 존재할 경우 Optional로 반환
     */
    Optional<PlaceType> findByTypeName(String typeName);
}

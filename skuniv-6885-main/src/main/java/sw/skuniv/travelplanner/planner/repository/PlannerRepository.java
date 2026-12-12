package sw.skuniv.travelplanner.planner.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sw.skuniv.travelplanner.planner.entity.Planner;

import java.util.List;

public interface PlannerRepository extends JpaRepository<Planner, Long> {

    /**
     * 특정 사용자에 속한 플래너를 시작일 오름차순으로 조회
     * @param userId 플래너 소유자 식별자
     * @return 사용자 플래너 목록
     */
    List<Planner> findByUserIdOrderByPlannerStartdayAsc(Long userId);

    /**
     * 전체 플래너를 시작일 오름차순을 조회
     * @return 모든 사용자의 플래너 목록(?)
     */
    List<Planner> findAllByOrderByPlannerStartdayAsc();
}

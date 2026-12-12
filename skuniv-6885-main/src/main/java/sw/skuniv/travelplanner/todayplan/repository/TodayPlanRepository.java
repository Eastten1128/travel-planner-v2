package sw.skuniv.travelplanner.todayplan.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sw.skuniv.travelplanner.todayplan.entity.TodayPlan;

import java.util.List;
import java.util.Optional;

public interface TodayPlanRepository extends JpaRepository<TodayPlan, Long> {

    /**
     * 특정 플래너의 일별 일정을 일차 순번 오름차순으로 조회
     * @param plannerNo 일정을 소유한 플래너 식별자
     * @return 플래너의 속한 오늘 일정 목록
     */
    List<TodayPlan> findByPlannerPlannerNoOrderByTodayNoAsc(Long plannerNo);

    /**
     * 플래너 번호와 일차 순번 조합으로 단일 일별 일정을 조회
     * @param plannerNo 일정을 소유한 플래너 식별자
     * @param todayNo 플래너 내 일차 순번
     * @return 일치하는 일정이 있을 경우 Optional로 반환
     */
    Optional<TodayPlan> findByPlannerPlannerNoAndTodayNo(Long plannerNo, Integer todayNo);
}

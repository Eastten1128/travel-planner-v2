package sw.skuniv.travelplanner.tour.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sw.skuniv.travelplanner.tour.service.TourService;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/tours")
public class TourController {

    private final TourService tourService;

    @GetMapping("/search")
    public String searchByKeyword(@RequestParam("keyword") String keyword) {
        // 서비스 로직을 호출해 키워드로 TourAPI 데이터를 검색합니다.
        return tourService.fetchToursByKeyword(keyword);
    }

    @GetMapping("/location")
    public String searchByLocation(@RequestParam("mapX") String x, @RequestParam("mapY") String y) {
        return tourService.fetchToursByLocation(x, y);
    }
}

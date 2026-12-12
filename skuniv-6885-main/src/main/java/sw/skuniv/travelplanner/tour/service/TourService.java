package sw.skuniv.travelplanner.tour.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RequiredArgsConstructor
@Service
public class TourService {
    @Value("${tour.api.service-key}")
    private String serviceKey;

    private static final String BASE_URL = "https://apis.data.go.kr/B551011/KorService2/searchKeyword2";

    public String fetchToursByKeyword(String keyword) {
        try {
            // ✅ 한글 키워드 인코딩
            String encodedKeyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
            /**
             *관광타입(12: 관광지, 14: 문화시설, 15: 축제공연행사,
             * 25: 여행코스, 28: 레포츠, 32: 숙박, 38: 쇼핑, 39: 음식점) ID
             */

            URI uri = UriComponentsBuilder
                    .fromUriString(BASE_URL)
                    .queryParam("serviceKey", serviceKey)
                    .queryParam("MobileApp", "AppTest")
                    .queryParam("MobileOS", "ETC")
                    .queryParam("pageNo", 1)
                    .queryParam("numOfRows", 10)
                    .queryParam("arrange", "C")
                    //.queryParam("contentTypeId", 38)
                    .queryParam("keyword", encodedKeyword)
                    .queryParam("_type", "json")
                    // ❌ build(true) → build(false) 로 변경
                    .build(true)
                    .toUri();


            RestTemplate restTemplate = new RestTemplate();
            return restTemplate.getForObject(uri, String.class);

        } catch (Exception e) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_GATEWAY, "Tour API request failed");
        }
    }

    public String fetchToursByLocation(String map_x, String map_y){
        try{
            URI uri = UriComponentsBuilder
                    .fromUriString("https://apis.data.go.kr/B551011/KorService2/locationBasedList2")
                    .queryParam("serviceKey", serviceKey)
                    .queryParam("MobileApp", "AppTest")
                    .queryParam("MobileOS", "ETC")
                    .queryParam("pageNo", 1)
                    .queryParam("numOfRows", 10)
                    .queryParam("arrange", "E") //E:거리 순
                    .queryParam("mapX", map_x)
                    .queryParam("mapY", map_y)
                    .queryParam("radius", 1000) //거리반경(단위:m) , Max값 20000m=20Km
                    .queryParam("_type", "json")
                    // ❌ build(true) → build(false) 로 변경
                    .build(true)
                    .toUri();

            RestTemplate restTemplate = new RestTemplate();
            return restTemplate.getForObject(uri, String.class);

        }catch (Exception e) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_GATEWAY, "Tour API request failed");
        }
    }

}

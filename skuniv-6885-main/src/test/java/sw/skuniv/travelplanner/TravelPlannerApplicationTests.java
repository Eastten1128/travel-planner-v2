package sw.skuniv.travelplanner;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import sw.skuniv.travelplanner.user.dto.UserDTO;
import sw.skuniv.travelplanner.user.repository.UserRepository;
import sw.skuniv.travelplanner.security.jwt.JwtUtil;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@AutoConfigureMockMvc
class TravelPlannerApplicationTests {

    @Autowired private MockMvc http;
    @Autowired private UserRepository users;
    @Autowired private JwtUtil tokens;
    @Autowired private com.fasterxml.jackson.databind.ObjectMapper json;

    @Test
    void todayPlanCrudPersistsDateWithoutTimeOrPlaceType() throws Exception {
        var dto = UserDTO.builder().email("api@example.test").name("tester").password("unused").build();
        var user = dto.toEntity();
        user.setRole(sw.skuniv.travelplanner.user.entity.User.Role.ROLE_USER);
        dto.setId(users.save(user).getId());
        String auth = "Bearer " + tokens.createAccessToken(dto);
        String planner = http.perform(post("/api/planners").header("Authorization", auth)
                .contentType("application/json").content("""
                    {"userId":%d,"plannerTitle":"Trip","plannerStartday":"2026-12-20","plannerEndday":"2026-12-23"}
                    """.formatted(dto.getId())))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long plannerNo = json.readTree(planner).get("plannerNo").asLong();
        String path = "/api/today-plans";
        String body = """
            {"plannerNo":%d,"todayNo":1,"planDate":"2026-12-21","placeName":"Museum"}
            """.formatted(plannerNo);
        String created = http.perform(post(path).header("Authorization", auth)
                .contentType("application/json").content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.planDate").value("2026-12-21"))
                .andExpect(jsonPath("$.startAt").doesNotExist()).andExpect(jsonPath("$.endAt").doesNotExist())
                .andExpect(jsonPath("$.todayTypeCode").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        String item = path + "/" + json.readTree(created).get("todayPlanId").asLong();
        http.perform(put(item).header("Authorization", auth).contentType("application/json")
                .content(body.replace("2026-12-21", "2026-12-22"))).andExpect(status().isOk());
        http.perform(get(item).header("Authorization", auth)).andExpect(status().isOk())
                .andExpect(jsonPath("$.planDate").value("2026-12-22"));
        http.perform(get(path).header("Authorization", auth).param("plannerNo", String.valueOf(plannerNo)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].planDate").value("2026-12-22"));
        http.perform(delete(item).header("Authorization", auth)).andExpect(status().isNoContent());
        http.perform(get(item).header("Authorization", auth)).andExpect(status().isNotFound());
    }

    @Autowired
    private org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping mappings;

    @Test
    void exposesDocumentedControllerRoutes() {
        var actual = new java.util.TreeSet<String>();
        mappings.getHandlerMethods().forEach((mapping, handler) -> {
            if (handler.getBeanType().getPackageName().startsWith("sw.skuniv.travelplanner.") && handler.getBeanType().getPackageName().endsWith(".controller")) {
                mapping.getMethodsCondition().getMethods().forEach(method ->
                    mapping.getPatternValues().forEach(path -> actual.add(method + " " + path)));
            }
        });
        org.assertj.core.api.Assertions.assertThat(actual).containsExactlyInAnyOrder(
            "POST /api/planners",
            "GET /api/planners/{plannerNo}",
            "GET /api/planners",
            "PUT /api/planners/{plannerNo}",
            "DELETE /api/planners/{plannerNo}",
            "POST /api/today-plans",
            "GET /api/today-plans/{todayPlanId}",
            "GET /api/today-plans",
            "PUT /api/today-plans/{todayPlanId}",
            "DELETE /api/today-plans/{todayPlanId}",
            "GET /api/tours/search",
            "GET /api/tours/location",
            "POST /api/chat/travel",
            "POST /api/chat/auto-plan",
            "POST /auth/additional-info",
            "GET /user/additionalInfo/check"
        );
    }

    @Test
    void contextLoads() {
    }

}

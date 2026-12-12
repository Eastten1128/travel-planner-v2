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

    @Test
    void placeTypeCrudRequiresLoginAndPersistsChanges() throws Exception {
        String path = "/api/place-types";
        http.perform(get(path)).andExpect(status().isUnauthorized());
        var dto = UserDTO.builder().email("api@example.test").name("tester").password("unused").build();
        var user = dto.toEntity();
        user.setRole(sw.skuniv.travelplanner.user.entity.User.Role.ROLE_USER);
        dto.setId(users.save(user).getId());
        String auth = "Bearer " + tokens.createAccessToken(dto);
        http.perform(post(path).header("Authorization", auth).contentType("application/json")
                .content("{\"typeCode\":77,\"typeName\":\"museum\"}")).andExpect(status().isCreated());
        http.perform(put(path + "/77").header("Authorization", auth).contentType("application/json")
                .content("{\"typeCode\":77,\"typeName\":\"park\"}")).andExpect(status().isOk());
        http.perform(get(path + "/77").header("Authorization", auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.typeName").value("park"));
        http.perform(delete(path + "/77").header("Authorization", auth)).andExpect(status().isNoContent());
        http.perform(get(path + "/77").header("Authorization", auth)).andExpect(status().isNotFound());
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
            "POST /api/place-types",
            "GET /api/place-types/{typeCode}",
            "GET /api/place-types",
            "PUT /api/place-types/{typeCode}",
            "DELETE /api/place-types/{typeCode}",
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

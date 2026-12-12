package sw.skuniv.travelplanner.user.dto;

import lombok.*;
import sw.skuniv.travelplanner.user.entity.User;

/*
구글 로그인 시 사용
사용자 정보를 인증 흐름과 영속 계층 간 전달
*/
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private Long id;
    private String email;
    private String password;
    private String name;
    private String userImg;
    private String preferredGenre;

    /*
        DTO 필드를 사용해 영속 가능한 엔티티로 변환.
        @return DTO 정보가 반영된 사용자 엔티티
     */
    public User toEntity(){
        return User.builder()
                .email(email)
                .password(password)
                .name(name)
                .build();
    }
}

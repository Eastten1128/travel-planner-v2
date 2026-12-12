package sw.skuniv.travelplanner.user.dto;

import lombok.Data;


/*
OAuth 로그인 이후 수집되는 사용자 추가 프로필 정보를 담는다.
구글 로그인 이후 닉네임 추가 정보를 입력받을 때 사용
*/

@Data
public class UserDetailInfoDTO {
    private String email;
    private String nickname;
}

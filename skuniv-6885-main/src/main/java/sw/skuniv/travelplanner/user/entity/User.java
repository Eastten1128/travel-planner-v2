package sw.skuniv.travelplanner.user.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Table(name = "users")
@Getter
@Setter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false)
    private Long id;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "password")
    private String password;

    @Column(name = "name")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;


    @Builder
    public User(String email, String password, String name,Role role){
        this.email = email;
        this.password = password;
        this.name = name;
        this.role = role;
    }

    /**
     * 스프링 시큐리티가 요구하는 사용자의 권한 목록 반환
     * @return 단일 권한 컬렉션
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities(){
        return List.of(new SimpleGrantedAuthority(this.role.name()));
    }

    @Override
    public String getUsername(){
        return email;
    }

    @Override
    public String getPassword(){
        return password;
    }


    /**
     * 계정 만료 체크
     * @return 항상 {@code true}
     */
    @Override
    public boolean isAccountNonExpired(){
        return true;
    }

    /**
     * 계정 잠금 여부
     * @return 항상 {@code true}
     */
    @Override
    public boolean isAccountNonLocked(){
        return true;
    }

    /**
     * 자격 증명 여부
     * @return 항상 {@code true}
     */
    @Override
    public boolean isCredentialsNonExpired(){
        return true;
    }

    @Override
    public boolean isEnabled(){
        return true;
    }


    public enum Role {
        ROLE_USER, ROLE_ADMIN
    }
}

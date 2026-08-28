package sn.sunuxam.concours.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sn.sunuxam.concours.model.Role;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String type;
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private Role role;
}

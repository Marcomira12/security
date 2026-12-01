package projeto.gestao.security.security.service;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import projeto.gestao.security.client.PerfilClient;
import projeto.gestao.security.security.dto.UsuarioAutenticacaoResponse;

@Service
public class UsuarioServiceSecurity implements UserDetailsService {

    private final RestClient restClient;
    private final PerfilClient perfilClient;
    

    public UsuarioServiceSecurity(
            @LoadBalanced RestClient.Builder builder,
            @Value("${internal.service.token}") String token,
            PerfilClient perfilClient) {

        this.restClient = builder.clone()
                .baseUrl("http://usuario")
                .defaultHeader("X-Internal-Token", token)
                .build();

        this.perfilClient = perfilClient;
    }

    @Override
    public UserDetails loadUserByUsername(String cpf)
            throws UsernameNotFoundException {

        UsuarioAutenticacaoResponse usuario;

        try {

            usuario = restClient.get()
                    .uri(
                        "/api/internal/usuarios/autenticacao/{cpf}",
                        cpf
                    )
                    .retrieve()
                    .body(UsuarioAutenticacaoResponse.class);

        } catch (RestClientResponseException e) {

            if (e.getStatusCode().value() == 404) {

                throw new UsernameNotFoundException(
                    "USUÁRIO NÃO ENCONTRADO"
                );
            }

            throw e;
        }

        if (usuario == null) {

            throw new UsernameNotFoundException(
                "USUÁRIO NÃO ENCONTRADO"
            );
        }

        // BUSCAR PERFIS NO MICROSSERVIÇO PERFIL
        Set<String> perfis = perfilClient.buscarPerfis(
            usuario.idUsuario()
        );

        // CONVERTER PERFIS EM AUTHORITIES
        String[] authorities = perfis.stream()
                .map(perfil -> perfil.startsWith("ROLE_")
                    ? perfil
                    : "ROLE_" + perfil)
                .toArray(String[]::new);

        return User.builder()
                .username(usuario.cpf())
                .password(usuario.senhaHash())
                .disabled(!usuario.ativo())
                .authorities(authorities)
                .build();
    }
}
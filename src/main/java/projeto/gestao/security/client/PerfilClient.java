package projeto.gestao.security.client;

import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import projeto.gestao.security.security.dto.PerfilUsuarioResponse;

@Component
public class PerfilClient {

    private final RestClient restClient;

    public PerfilClient(
            @LoadBalanced RestClient.Builder builder,
            @Value("${internal.service.token}") String token) {

        this.restClient = builder.clone()
                .baseUrl("http://perfil")
                .defaultHeader("X-Internal-Token", token)
                .build();
    }

    public Set<String> buscarPerfis(Long idUsuario) {

        PerfilUsuarioResponse response = restClient.get()
                .uri("/api/internal/perfis/usuarios/{id}", idUsuario)
                .retrieve()
                .body(PerfilUsuarioResponse.class);

        if (response == null || response.perfis() == null) {
            throw new IllegalStateException(
                "NÃO FOI POSSÍVEL CONSULTAR OS PERFIS"
            );
        }

        return response.perfis();
    }
}
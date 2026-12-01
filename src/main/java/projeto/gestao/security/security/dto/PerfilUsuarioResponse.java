package projeto.gestao.security.security.dto;

import java.util.Set;

public record PerfilUsuarioResponse(

    Long idUsuario,
    Set<String> perfis

) {}

package projeto.gestao.security.security.dto;

public record UsuarioAutenticacaoResponse(
	    Long idUsuario,
	    String cpf,
	    String senhaHash,
	    boolean ativo
	) {}
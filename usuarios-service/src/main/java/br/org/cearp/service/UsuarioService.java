package br.org.cearp.service;

import java.util.List;

import br.org.cearp.dto.UsuarioDTO;
import br.org.cearp.dto.UsuarioRequest;
import br.org.cearp.entity.Usuario;
import br.org.cearp.enums.Perfil;
import br.org.cearp.exception.ApiException;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

/** Regras dos usuários do sistema (operadores e administradores). */
@ApplicationScoped
public class UsuarioService {

    @Inject
    SenhaService senhaService;

    @Transactional
    public UsuarioDTO cadastrar(UsuarioRequest req) {
        if (req.senha() == null || req.senha().isBlank()) {
            throw ApiException.requisicaoInvalida("senha: é obrigatória no cadastro");
        }
        garantirEmailLivre(req.email(), null);
        Usuario u = new Usuario();
        u.nome = req.nome().trim();
        u.email = req.email().trim().toLowerCase();
        u.senha = senhaService.gerarHash(req.senha());
        u.perfil = req.perfil();
        u.ativo = req.ativo() == null || req.ativo();
        u.persist();
        return UsuarioDTO.de(u);
    }

    @Transactional
    public UsuarioDTO atualizar(Long id, UsuarioRequest req) {
        Usuario u = buscar(id);
        garantirEmailLivre(req.email(), id);
        boolean deixaDeSerAdminAtivo = u.perfil == Perfil.ADMIN && u.ativo
                && (req.perfil() != Perfil.ADMIN || Boolean.FALSE.equals(req.ativo()));
        if (deixaDeSerAdminAtivo && Usuario.contarAdminsAtivos() <= 1) {
            throw ApiException.conflito("Não é possível remover o último administrador ativo");
        }
        u.nome = req.nome().trim();
        u.email = req.email().trim().toLowerCase();
        u.perfil = req.perfil();
        if (req.ativo() != null) {
            u.ativo = req.ativo();
        }
        if (req.senha() != null && !req.senha().isBlank()) {
            u.senha = senhaService.gerarHash(req.senha());
        }
        return UsuarioDTO.de(u);
    }

    @Transactional
    public void remover(Long id) {
        Usuario u = buscar(id);
        if (u.perfil == Perfil.ADMIN && u.ativo && Usuario.contarAdminsAtivos() <= 1) {
            throw ApiException.conflito("Não é possível remover o último administrador ativo");
        }
        u.delete();
    }

    public List<UsuarioDTO> listarTodos() {
        return Usuario.<Usuario>listAll(Sort.by("nome")).stream().map(UsuarioDTO::de).toList();
    }

    public List<UsuarioDTO> listarPorNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw ApiException.requisicaoInvalida("nome: informe parte do nome para a busca");
        }
        return Usuario.listarPorNome(nome.trim()).stream().map(UsuarioDTO::de).toList();
    }

    private Usuario buscar(Long id) {
        return Usuario.<Usuario>findByIdOptional(id)
                .orElseThrow(() -> ApiException.naoEncontrado("Usuário " + id + " não encontrado"));
    }

    private void garantirEmailLivre(String email, Long idAtual) {
        Usuario.buscarPorEmail(email.trim())
                .filter(outro -> !outro.id.equals(idAtual))
                .ifPresent(outro -> {
                    throw ApiException.conflito("Já existe usuário com o email " + email);
                });
    }
}

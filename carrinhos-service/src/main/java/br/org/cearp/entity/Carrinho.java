package br.org.cearp.entity;

import java.util.List;
import java.util.Optional;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import br.org.cearp.enums.SaudeCarrinho;
import br.org.cearp.enums.StatusCarrinho;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import io.quarkus.panache.common.Sort;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.LockModeType;
import jakarta.persistence.Table;

/** Carrinho de coleta emprestado gratuitamente aos catadores. */
@Entity
@Table(name = "carrinho")
public class Carrinho extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "codigo_identificacao", nullable = false, unique = true, length = 30)
    public String codigoIdentificacao;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    public StatusCarrinho status;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    public SaudeCarrinho saude;

    @Column(length = 255)
    public String observacao;

    public static Optional<Carrinho> buscarPorCodigo(String codigo) {
        return find("codigoIdentificacao", codigo).firstResultOptional();
    }

    /** Busca com lock de escrita: impede dois empréstimos simultâneos do mesmo carrinho. */
    public static Optional<Carrinho> buscarParaAtualizar(Long id) {
        return findByIdOptional(id, LockModeType.PESSIMISTIC_WRITE);
    }

    public static List<Carrinho> listar(StatusCarrinho status) {
        if (status == null) {
            return listAll(Sort.by("codigoIdentificacao"));
        }
        return list("status", Sort.by("codigoIdentificacao"), status);
    }
}

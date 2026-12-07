package br.org.cearp.entity;

import java.time.LocalDateTime;
import java.util.Optional;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import br.org.cearp.enums.StatusEmprestimo;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Empréstimo de um carrinho. visitanteId é só o ID do usuarios-service (sem
 * chave estrangeira), porque cada serviço tem seu próprio banco.
 */
@Entity
@Table(name = "emprestimo")
public class Emprestimo extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "carrinho_id", nullable = false)
    public Carrinho carrinho;

    @Column(name = "visitante_id", nullable = false)
    public Long visitanteId;

    @Column(name = "data_retirada", nullable = false)
    public LocalDateTime dataRetirada;

    @Column(name = "data_devolucao")
    public LocalDateTime dataDevolucao;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    public StatusEmprestimo status;

    public static Optional<Emprestimo> ativoDoCarrinho(Long carrinhoId) {
        return find("carrinho.id = ?1 and status = ?2", carrinhoId, StatusEmprestimo.ATIVO).firstResultOptional();
    }

    public static boolean visitanteTemEmprestimoAtivo(Long visitanteId) {
        return count("visitanteId = ?1 and status = ?2", visitanteId, StatusEmprestimo.ATIVO) > 0;
    }
}

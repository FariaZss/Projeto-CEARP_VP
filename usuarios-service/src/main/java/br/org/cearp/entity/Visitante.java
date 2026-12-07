package br.org.cearp.entity;

import java.time.LocalDate;
import java.util.Optional;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import br.org.cearp.enums.StatusVisitante;
import br.org.cearp.enums.TipoVisitante;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Catador ou pessoa da comunidade que frequenta o CEARP-VP. */
@Entity
@Table(name = "visitante")
public class Visitante extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 120)
    public String nome;

    @Column(name = "cpf_rg", nullable = false, unique = true, length = 20)
    public String cpfRg;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    public TipoVisitante tipo;

    @Column(name = "data_cadastro", nullable = false)
    public LocalDate dataCadastro;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    public StatusVisitante status;

    public static Optional<Visitante> buscarPorDocumento(String cpfRg) {
        return find("cpfRg", cpfRg).firstResultOptional();
    }

    public boolean isAtivo() {
        return status == StatusVisitante.ATIVO;
    }
}

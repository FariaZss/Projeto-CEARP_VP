package br.org.cearp.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import br.org.cearp.enums.TipoAcesso;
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

/** Entrada ou saída de um visitante na portaria. */
@Entity
@Table(name = "registro_acesso")
public class RegistroAcesso extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "visitante_id", nullable = false)
    public Visitante visitante;

    @Column(name = "data_hora", nullable = false)
    public LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "tipo_acesso", nullable = false, length = 10)
    public TipoAcesso tipoAcesso;

    public static List<RegistroAcesso> listarPorDia(LocalDate dia) {
        return find("select r from RegistroAcesso r join fetch r.visitante "
                + "where r.dataHora >= ?1 and r.dataHora < ?2 order by r.dataHora",
                dia.atStartOfDay(), dia.plusDays(1).atStartOfDay()).list();
    }
}

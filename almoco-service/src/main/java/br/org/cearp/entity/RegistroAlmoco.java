package br.org.cearp.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Refeições servidas. visitanteId vazio = contagem avulsa. visitanteId é só o ID
 * do usuarios-service (sem chave estrangeira).
 */
@Entity
@Table(name = "registro_almoco")
public class RegistroAlmoco extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "data_hora", nullable = false)
    public LocalDateTime dataHora;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cardapio_id")
    public Cardapio cardapio;

    @Column(name = "visitante_id")
    public Long visitanteId;

    @Column(name = "quantidade_servida", nullable = false)
    public int quantidadeServida = 1;

    public static Optional<RegistroAlmoco> doVisitanteNoDia(Long visitanteId, LocalDate dia) {
        return find("visitanteId = ?1 and dataHora >= ?2 and dataHora < ?3", visitanteId,
                dia.atStartOfDay(), dia.plusDays(1).atStartOfDay()).firstResultOptional();
    }

    public static long totalServido(LocalDate dia) {
        Object total = getEntityManager()
                .createQuery("select coalesce(sum(r.quantidadeServida), 0) from RegistroAlmoco r "
                        + "where r.dataHora >= :inicio and r.dataHora < :fim")
                .setParameter("inicio", dia.atStartOfDay())
                .setParameter("fim", dia.plusDays(1).atStartOfDay())
                .getResultList().stream().findFirst().orElse(null);
        return total == null ? 0 : ((Number) total).longValue();
    }
}

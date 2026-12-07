package br.org.cearp.entity;

import java.time.LocalDate;
import java.util.List;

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
 * Pedido de almoço feito na portaria. Fica com sincronizado=false enquanto o
 * almoco-service não confirmar o registro (fallback da tolerância a falhas).
 */
@Entity
@Table(name = "solicitacao_almoco")
public class SolicitacaoAlmoco extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "visitante_id", nullable = false)
    public Visitante visitante;

    @Column(nullable = false)
    public LocalDate data;

    @Column(nullable = false)
    public boolean sincronizado;

    public static boolean existe(Long visitanteId, LocalDate data) {
        return count("visitante.id = ?1 and data = ?2", visitanteId, data) > 0;
    }

    public static List<SolicitacaoAlmoco> pendentes(int limite) {
        return find("select s from SolicitacaoAlmoco s join fetch s.visitante "
                + "where s.sincronizado = false order by s.id").page(0, limite).list();
    }

    public static long contarPendentes() {
        return count("sincronizado = false");
    }
}

package br.org.cearp.entity;

import java.time.LocalDate;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Cardápio da Cozinha Solidária: um por dia. */
@Entity
@Table(name = "cardapio")
public class Cardapio extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true)
    public LocalDate data;

    @Column(nullable = false, length = 500)
    public String descricao;

    @Column(name = "refeicoes_planejadas", nullable = false)
    public int refeicoesPlanejadas;

    public static Optional<Cardapio> doDia(LocalDate data) {
        return find("data", data).firstResultOptional();
    }
}

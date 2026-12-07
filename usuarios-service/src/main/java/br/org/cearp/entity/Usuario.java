package br.org.cearp.entity;

import java.util.List;
import java.util.Optional;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import br.org.cearp.enums.Perfil;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Operador ou administrador do sistema (quem faz login). */
@Entity
@Table(name = "usuario")
public class Usuario extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 120)
    public String nome;

    @Column(nullable = false, unique = true, length = 160)
    public String email;

    /** Hash PBKDF2 da senha (nunca a senha em texto puro). */
    @Column(nullable = false, length = 200)
    public String senha;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    public Perfil perfil;

    @Column(nullable = false)
    public boolean ativo = true;

    public static Optional<Usuario> buscarPorEmail(String email) {
        return find("lower(email) = ?1", email.toLowerCase()).firstResultOptional();
    }

    public static List<Usuario> listarPorNome(String nome) {
        return list("lower(nome) like ?1 order by nome", "%" + nome.toLowerCase() + "%");
    }

    public static long contarAdminsAtivos() {
        return count("perfil = ?1 and ativo = true", Perfil.ADMIN);
    }
}

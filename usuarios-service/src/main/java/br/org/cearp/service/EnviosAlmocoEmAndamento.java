package br.org.cearp.service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Pedidos de almoço que estão sendo enviados agora ao almoco-service. Evita que o
 * pedido normal e o reenvio agendado mandem o mesmo pedido ao mesmo tempo.
 * (O almoco-service também tem chave única por visitante e dia como segunda barreira.)
 */
@ApplicationScoped
public class EnviosAlmocoEmAndamento {

    private final Set<Long> emEnvio = ConcurrentHashMap.newKeySet();

    /** true se conseguiu reservar o pedido; false se outro fluxo já está enviando. */
    public boolean reservar(Long solicitacaoId) {
        return emEnvio.add(solicitacaoId);
    }

    public void liberar(Long solicitacaoId) {
        emEnvio.remove(solicitacaoId);
    }
}

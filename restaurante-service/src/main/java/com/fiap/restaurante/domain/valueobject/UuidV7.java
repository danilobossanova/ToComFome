package com.fiap.restaurante.domain.valueobject;

import com.github.f4b6a3.uuid.UuidCreator;

import java.util.UUID;

/**
 * Utilitario para geracao de UUID v7 (time-ordered).
 *
 * <p>Encapsula a dependencia externa {@link UuidCreator} para geracao
 * de identificadores unicos ordenados por tempo.</p>
 *
 * <p>Padrao utilizado: Encapsulate Primitives (Object Calisthenics).</p>
 *
 * @author Danilo Fernando
 */
public final class UuidV7 {

    private UuidV7() {
        // Classe utilitaria - nao deve ser instanciada
    }

    /**
     * Gera um novo UUID v7 ordenado por tempo.
     *
     * @return novo UUID v7
     */
    public static UUID generate() {
        return UuidCreator.getTimeOrderedEpoch();
    }
}

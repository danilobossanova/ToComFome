package com.fiap.pagamento.domain.valueobject;

import com.github.f4b6a3.uuid.UuidCreator;

import java.util.UUID;

/**
 * Value Object utilitario para geracao de UUID v7 (time-ordered).
 *
 * <p>UUID v7 e ideal para sistemas distribuidos por ser ordenavel por tempo.</p>
 *
 * @author Danilo Fernando
 */
public final class UuidV7 {

    private UuidV7() {
        // utilitario
    }

    /**
     * Gera um novo UUID v7 time-ordered.
     *
     * @return UUID v7 gerado
     */
    public static UUID generate() {
        return UuidCreator.getTimeOrderedEpoch();
    }
}

package me.eldoria.regions.integration;

import java.util.UUID;

public interface EconomyProvider {

    /**
     * Проверяет баланс игрока.
     */
    boolean hasBalance(UUID player, long amount);

    /**
     * Выполняет атомарный перевод средств.
     * Если перевод не удался, баланс обеих сторон не должен измениться.
     */
    boolean transfer(UUID from, UUID to, long amount);

    /**
     * Возвращает баланс игрока.
     */
    long getBalance(UUID player);

    /**
     * Проверяет доступность экономического провайдера.
     */
    boolean isAvailable();
}
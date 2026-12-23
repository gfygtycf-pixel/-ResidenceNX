package me.eldoria.regions.integration;

import java.util.UUID;

public interface EconomyProvider {

    boolean hasBalance(UUID player, long amount);

    boolean withdraw(UUID player, long amount);

    boolean deposit(UUID player, long amount);
}
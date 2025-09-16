package com.aleandarcana.survival.api.model;

/** Store balances as long for precision (coins / minor units). */
public final class PlayerEconomy {
    private long balance;

    public long getBalance() { return balance; }
    public void setBalance(long balance) { this.balance = balance; }

    public void add(long delta) { this.balance += delta; }

    public boolean tryDeduct(long amount) {
        if (amount < 0) throw new IllegalArgumentException("amount < 0");
        if (balance < amount) return false;
        balance -= amount;
        return true;
    }
}

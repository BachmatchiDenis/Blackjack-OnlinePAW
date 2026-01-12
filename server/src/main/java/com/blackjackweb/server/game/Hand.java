package com.blackjackweb.server.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Hand {
    private final List<Card> cards = new ArrayList<>();
    private boolean standing;
    private boolean busted;

    public void add(Card card) {
        cards.add(card);
        if (bestValue() > 21) {
            busted = true;
        }
    }

    public void reset() {
        cards.clear();
        standing = false;
        busted = false;
    }

    public void stand() {
        standing = true;
    }

    public int bestValue() {
        int sum = cards.stream().mapToInt(c -> c.rank().getValue()).sum();
        long aceCount = cards.stream().filter(c -> c.rank() == Card.Rank.ACE).count();
        while (sum > 21 && aceCount > 0) {
            sum -= 10;
            aceCount--;
        }
        return sum;
    }

    public boolean canSplit() {
        return cards.size() == 2 && cards.get(0).rank() == cards.get(1).rank();
    }

    public boolean canDoubleDown() {
        return cards.size() == 2 && !standing;
    }

    public boolean isStanding() {
        return standing;
    }

    public boolean isBusted() {
        return busted;
    }

    public List<Card> cards() {
        return Collections.unmodifiableList(cards);
    }
}

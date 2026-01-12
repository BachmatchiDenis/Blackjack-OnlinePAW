package com.blackjackweb.server.game;

import java.security.SecureRandom;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public class Deck {
    private final SecureRandom random = new SecureRandom();
    private final Deque<Card> cards = new ArrayDeque<>();

    public Deck(int numberOfDecks) {
        for (int i = 0; i < numberOfDecks; i++) {
            for (Card.Suit suit : Card.Suit.values()) {
                for (Card.Rank rank : Card.Rank.values()) {
                    cards.add(new Card(rank, suit));
                }
            }
        }
        shuffle();
    }

    public void shuffle() {
        List<Card> list = new ArrayList<>(cards);
        Collections.shuffle(list, random);
        cards.clear();
        cards.addAll(list);
    }

    public Card draw() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Deck exhausted");
        }
        return cards.pop();
    }

    public int remaining() {
        return cards.size();
    }
}

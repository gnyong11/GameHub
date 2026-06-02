package game.blackjack;

import java.awt.Color;

public class Card {
	public enum Suit {
        SPADES("♠", Color.BLACK), 
        HEARTS("♥", Color.RED), 
        DIAMONDS("♦", Color.RED), 
        CLUBS("♣", Color.BLACK);

        private final String symbol;
        private final Color color;

        Suit(String symbol, Color color) {
            this.symbol = symbol;
            this.color = color;
        }

        public String getSymbol() { return symbol; }
        public Color getColor() { return color; }
    }

    public enum Rank {
        TWO("2", 2), THREE("3", 3), FOUR("4", 4), FIVE("5", 5),
        SIX("6", 6), SEVEN("7", 7), EIGHT("8", 8), NINE("9", 9),
        TEN("10", 10), JACK("J", 10), QUEEN("Q", 10), KING("K", 10),
        ACE("A", 11);

        private final String symbol;
        private final int value;

        Rank(String symbol, int value) {
            this.symbol = symbol;
            this.value = value;
        }

        public String getSymbol() { return symbol; }
        public int getValue() { return value; }
    }

    private final Suit suit;
    private final Rank rank;

    public Card(Suit suit, Rank rank) {
        this.suit = suit;
        this.rank = rank;
    }

    public Suit getSuit() { return suit; }
    public Rank getRank() { return rank; }
    public int getValue() { return rank.getValue(); }

    @Override
    public String toString() {
        return "[" + suit.getSymbol() + rank.getSymbol() + "]";
    }
}

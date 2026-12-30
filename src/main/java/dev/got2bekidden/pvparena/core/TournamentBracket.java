package dev.got2bekidden.pvparena.core;

import java.util.ArrayList;
import java.util.List;

/** Single-elimination bracket model. The UI/game layer reports winners per match. */
public final class TournamentBracket {
    public record Match(int round, int slot, String playerA, String playerB, String winner) {
        public boolean complete() { return winner != null && !winner.isBlank(); }
    }
    private final List<List<Match>> rounds = new ArrayList<>();

    public TournamentBracket(List<String> entrants) {
        if (entrants.size() < 2 || (entrants.size() & (entrants.size() - 1)) != 0)
            throw new IllegalArgumentException("Entrant count must be a power of two (2 or more)");
        List<Match> first = new ArrayList<>();
        for (int i = 0; i < entrants.size(); i += 2)
            first.add(new Match(1, i / 2, entrants.get(i), entrants.get(i + 1), null));
        rounds.add(first);
        int count = first.size();
        int round = 2;
        while (count > 1) { count /= 2; rounds.add(new ArrayList<>()); round++; }
    }

    public List<List<Match>> rounds() { return rounds.stream().map(List::copyOf).toList(); }

    public void reportWinner(int round, int slot, String winner) {
        Match old = rounds.get(round - 1).get(slot);
        if (!old.playerA().equals(winner) && !old.playerB().equals(winner))
            throw new IllegalArgumentException("Winner must be one of the match participants");
        rounds.get(round - 1).set(slot, new Match(round, slot, old.playerA(), old.playerB(), winner));
        if (round < rounds.size()) {
            int nextSlot = slot / 2;
            List<Match> next = rounds.get(round);
            while (next.size() <= nextSlot) next.add(null);
            Match existing = next.get(nextSlot);
            String a = (slot % 2 == 0) ? winner : existing == null ? null : existing.playerA();
            String b = (slot % 2 == 1) ? winner : existing == null ? null : existing.playerB();
            next.set(nextSlot, new Match(round + 1, nextSlot, a, b, null));
        }
    }
}

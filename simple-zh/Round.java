package cn.simple;
import java.util.*;
import org.secuso.privacyfriendlymemory.model.*;

final class Round {
  final int count;
  final boolean duo;
  final Map<Integer, MemoGameCard> deck;
  final boolean[] visible;
  final int[] score = {0, 0};
  int first = -1, missA = -1, missB = -1, turn;
  Round(int n, boolean two) {
    count = n;
    duo = two;
    List<Integer> faces = new ArrayList<>();
    for (int i = 0; i < 12; i++) faces.add(i);
    Collections.shuffle(faces);
    deck = new MemoGameDeck(faces.subList(0, n / 2)).getDeck();
    visible = new boolean[n];
  }
  int face(int i) {
    return deck.get(i).getResImageID();
  }
  boolean done() {
    return 2 * (score[0] + score[1]) == count;
  }
  boolean flip(int i) {
    if (i < 0 || i >= count || done())
      return false;
    if (missA >= 0) {
      visible[missA] = visible[missB] = false;
      missA = missB = -1;
    }
    if (visible[i])
      return false;
    visible[i] = true;
    if (first < 0) {
      first = i;
      return true;
    }
    if (deck.get(first).getMatchingId() == deck.get(i).getMatchingId()) {
      score[turn]++;
    } else {
      missA = first;
      missB = i;
      if (duo)
        turn = 1 - turn;
    }
    first = -1;
    return true;
  }
}

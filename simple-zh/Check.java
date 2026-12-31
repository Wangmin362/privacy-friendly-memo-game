package cn.simple;

public class Check {
  public static void main(String[] args) {
    for (int n : new int[] {4, 6, 8, 12, 16})
      for (boolean duo : new boolean[] {false, true})
        for (int k = 0; k < 100; k++) {
          Round g = new Round(n, duo);
          int other = 1;
          while (g.face(other) == g.face(0)) other++;
          assert g.flip(0) && !g.flip(0) && g.flip(other);
          assert g.turn == (duo ? 1 : 0);
          assert g.visible[0] && g.visible[other];
          for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++)
              if (g.face(i) == g.face(j)) {
                assert g.flip(i);
                if (i == 0)
                  assert !g.visible[other];
                assert g.flip(j) && g.visible[i] && g.visible[j];
              }
          assert g.done() && !g.flip(0) && g.score[g.turn] == n / 2;
        }
  }
}

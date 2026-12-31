package cn.simple;
import android.widget.LinearLayout;

public class Play extends Base {
  private static final String[] pictures = {
      "🍎", "🐶", "⚽", "🍌", "🚗", "☂️", "🐟", "🍉", "🦋", "⏰", "☀️", "🍑"};
  private static final String[] words = {"苹果", "小狗", "足球", "香蕉", "汽车", "雨伞", "小鱼",
      "西瓜", "蝴蝶", "闹钟", "太阳", "桃子"};
  private Round game;
  void open() {
    game = new Round(4, false);
    draw();
    say("guide");
  }
  String turn() {
    return game.turn == 0 ? "第一位" : "第二位";
  }
  void draw() {
    page.removeAllViews();
    LinearLayout nav = bar(true);
    put(page, nav, 1);
    key(nav, game.duo ? "双人玩" : "单人玩", 22, game.duo ? gold : 0xffffffff, -1);
    key(nav, "再听一次", 22, 0xffffffff, -2);
    key(nav, game.done() ? "再玩一局" : "换一局", 22, teal, -3);
    String text = game.duo ? turn() + "翻牌　双方配对数 " + game.score[0] + " 比 " + game.score[1]
                           : "翻开两张一样的图案";
    if (game.done())
      text = game.duo ? "配齐了！　" + game.score[0] + " 比 " + game.score[1] : "全部找到了！";
    status(text);
    int cols = game.count == 4 ? 2 : game.count == 6 ? 3 : 4;
    int rows = game.count / cols;
    if (!wide() && rows < cols) {
      int t = cols;
      cols = rows;
      rows = t;
    }
    LinearLayout board = bar(false);
    put(page, board, 6);
    int size = Math.min(
        67, Math.max(36, (getResources().getConfiguration().screenHeightDp - 90) / rows / 3));
    for (int r = 0; r < rows; r++) {
      LinearLayout line = bar(true);
      put(board, line, 1);
      for (int c = 0; c < cols; c++) {
        int i = r * cols + c;
        key(line, game.visible[i] ? pictures[game.face(i)] : "？", size,
            game.visible[i] ? 0xffffffff : 0xffbde5d3, i);
        line.getChildAt(c).setContentDescription(
            game.visible[i] ? words[game.face(i)] : "第" + (i + 1) + "张，未翻开");
      }
    }
    LinearLayout bottom = bar(true);
    put(page, bottom, 1);
    for (int n : new int[] {4, 6, 8, 12, 16})
      key(bottom, n + " 张", 21, game.count == n ? teal : 0xffffffff, -n);
  }
  void act(int i) {
    if (i == -2) {
      say("guide");
      return;
    }
    if (i < 0) {
      if (i == -game.count)
        return;
      game = new Round(i <= -4 ? -i : game.count, i == -1 ? !game.duo : game.duo);
      draw();
      say(i == -1 ? (game.duo ? "two" : "solo") : "more");
      return;
    }
    if (!game.flip(i))
      return;
    draw();
    String word = "t" + game.face(i);
    if (game.first >= 0)
      say(word);
    else if (game.done())
      say(word, "done");
    else if (game.missA < 0)
      say(word, "pair");
    else if (game.duo)
      say(word, "miss", game.turn == 0 ? "first" : "second");
    else
      say(word, "miss");
  }
}

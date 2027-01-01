# 开心配对

从 [SECUSO Memo Game](https://github.com/SecUSo/privacy-friendly-memo-game) 的 MemoGameDeck 和 MemoGameCard 构建独立的简体中文版本。沿用上游 GPL-3.0 许可。只选用洗牌和配对数据结构，界面、语音和轮流规则独立维护。单人、双人同屏均可玩。没有原版照片导入、统计、备份、排行榜或计时。

默认四张。点两张图案，配成一对就保持翻开。没有配上时保留两张牌，下一次触摸才合上。点顶部模式切换会重新开局。双人配对成功后继续，配错后换人。翻牌时保持安静。「再听一次」重播规则。换牌数会开新局，旋转屏幕保留当前局。

仅自用。包名 local.garden.memo，与官方版分别安装及更新。后续发版保留签名、提高版本号。尽量在平板横屏或竖屏全屏使用。

每种玩法有五关。「下一关」提高难度，「再玩一次」同级重新出题，最后一关可从头开始。底栏可直接选关，应用记住上一次选择的关卡，不存未完成的局面。

## 构建和自测

1.1 自用包采用单独录制的普通话提示。在 spoken 目录放入与 prompts.json 键名一一对应的 MP3 文件即可构建。也可在没有录音的干净目录使用以下离线合成方案，音色会不同。

在本目录使用 Python 3.12、sherpa-onnx 2.0.4、numpy 2.6.0、ffmpeg 和 [vits-zh-hf-fanchen-C](https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/vits-zh-hf-fanchen-C.tar.bz2)。用 `python voice.py 解压后的模型目录` 从 prompts.json 生成本地语音。不提交生成的语音、签名文件或安装包。公开分发前核实模型与音频授权。

Ubuntu 构建依赖 OpenJDK 21、libandroid-23-java、dalvik-exchange、aapt、zipalign、zip 和 apksigner。设 S 为工具 usr 根目录，SIGN 指向存有 release.p12 和 password 的私有目录，配置 PATH 和库路径。在本目录执行以下命令。

```bash
export S=/usr
bash build.sh
# work 取上面 APK 所在目录
jar="$S/share/java/com.android.android-23.jar"
javac -cp "$jar:$work/classes" -d "$work/tests" Check.java
java -ea -cp "$work/tests:$work/classes:$jar" cn.simple.Check
```

检查范围包括游戏规则和 APK 签名，不包含实机语音、触摸及系统字体显示。

import json
import subprocess
import sys
from pathlib import Path

import numpy as np
import sherpa_onnx as s

p = Path(sys.argv[1])
d = Path("spoken")
d.mkdir(exist_ok=True)
v = s.OfflineTtsVitsModelConfig(
    model=str(next(p.glob("*.onnx"))),
    tokens=str(p / "tokens.txt"),
    lexicon=str(p / "lexicon.txt"),
    dict_dir=str(p / "dict"),
)
tts = s.OfflineTts(
    s.OfflineTtsConfig(model=s.OfflineTtsModelConfig(vits=v, num_threads=3))
)
texts = json.loads(Path("prompts.json").read_text())
for name, msg in texts.items():
    a = tts.generate(msg, sid=0, speed=0.94)
    x = np.array(a.samples, dtype="float32")
    assert np.max(abs(x)) > 0.01
    subprocess.run(
        [
            "ffmpeg",
            "-loglevel",
            "error",
            "-y",
            "-f",
            "f32le",
            "-ar",
            str(a.sample_rate),
            "-ac",
            "1",
            "-i",
            "-",
            "-b:a",
            "64k",
            str(d / (name + ".mp3")),
        ],
        input=x.tobytes(),
        check=True,
    )

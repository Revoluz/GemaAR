#!/usr/bin/env python3
"""Download and process the eight public-domain Angklung notes.

Source: Internet Archive, "Angklung Sound" by Freddie I. Hofman (2005),
Public Domain Mark 1.0 — https://archive.org/details/angklung_Sdo1

The app keeps only the processed OGG files; the source OGG files are downloaded
to a temporary directory and discarded.
"""

from __future__ import annotations

import subprocess
import tempfile
import urllib.request
import wave
from pathlib import Path

import numpy as np

ROOT = Path(__file__).resolve().parents[1]
OUTPUT_DIR = ROOT / "app/src/main/res/raw"
BASE = "https://archive.org/download/angklung_Sdo1/sound"
DURATION_SECONDS = 1.2
FADE_SECONDS = 0.10
TARGET_PEAK = 10 ** (-1 / 20)
OGG_QUALITY = "4"

# (source file, output resource name)
SAMPLES = [
    ("sdo.ogg", "angklung_1"),
    ("sre.ogg", "angklung_2"),
    ("smi.ogg", "angklung_3"),
    ("sfa.ogg", "angklung_4"),
    ("ssol.ogg", "angklung_5"),
    ("sla.ogg", "angklung_6"),
    ("ssi.ogg", "angklung_7"),
    ("sdo1.ogg", "angklung_1h"),
]


def download(url: str, destination: Path) -> None:
    with urllib.request.urlopen(url, timeout=120) as response:
        destination.write_bytes(response.read())


def to_wav(source: Path, destination: Path) -> None:
    subprocess.run(
        [
            "ffmpeg", "-y", "-loglevel", "error",
            "-i", str(source),
            "-ac", "1", "-ar", "44100",
            "-c:a", "pcm_s16le",
            str(destination),
        ],
        check=True,
    )


def read_wave(path: Path) -> tuple[np.ndarray, int]:
    with wave.open(str(path), "rb") as source:
        if source.getsampwidth() != 2:
            raise ValueError(f"{path.name}: only 16-bit PCM is supported")
        channels = source.getnchannels()
        sample_rate = source.getframerate()
        frames = source.readframes(source.getnframes())
    data = np.frombuffer(frames, dtype=np.int16).astype(np.float32) / 32768.0
    if channels > 1:
        data = data.reshape(-1, channels).mean(axis=1)
    return data, sample_rate


def write_wave(path: Path, samples: np.ndarray, sample_rate: int) -> None:
    pcm = np.clip(samples, -1.0, 1.0)
    pcm = (pcm * 32767.0).astype(np.int16)
    with wave.open(str(path), "wb") as target:
        target.setnchannels(1)
        target.setsampwidth(2)
        target.setframerate(sample_rate)
        target.writeframes(pcm.tobytes())


def process(source: Path, destination: Path) -> None:
    samples, sample_rate = read_wave(source)
    samples = samples[: int(DURATION_SECONDS * sample_rate)].copy()
    peak = float(np.max(np.abs(samples))) if samples.size else 0.0
    if peak > 0:
        samples *= TARGET_PEAK / peak
    fade_samples = min(int(FADE_SECONDS * sample_rate), samples.size)
    if fade_samples > 0:
        samples[-fade_samples:] *= np.linspace(
            1.0, 0.0, fade_samples, dtype=np.float32
        )

    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tmp:
        temp_path = Path(tmp.name)
    try:
        write_wave(temp_path, samples, sample_rate)
        destination.parent.mkdir(parents=True, exist_ok=True)
        subprocess.run(
            [
                "ffmpeg", "-y", "-loglevel", "error",
                "-i", str(temp_path),
                "-c:a", "libvorbis", "-q:a", OGG_QUALITY,
                str(destination),
            ],
            check=True,
        )
    finally:
        temp_path.unlink(missing_ok=True)
    print(f"{destination.name}: {destination.stat().st_size / 1024:.1f} KB")


def main() -> None:
    with tempfile.TemporaryDirectory(prefix="gemaar-angklung-") as tmp:
        tmp_dir = Path(tmp)
        for source_name, output_name in SAMPLES:
            destination = OUTPUT_DIR / f"{output_name}.ogg"
            source_ogg = tmp_dir / source_name
            source_wav = tmp_dir / f"{output_name}.wav"
            print(f"downloading {source_name}")
            download(f"{BASE}/{source_name}", source_ogg)
            to_wav(source_ogg, source_wav)
            process(source_wav, destination)


if __name__ == "__main__":
    main()

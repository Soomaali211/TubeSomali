"""Parse subtitle text already obtained through an authorized caption source.

The parser works in memory: it does not read, write, fetch, or export caption files.
"""

from __future__ import annotations

import re

from app.contracts import Segment

_TIMESTAMP = re.compile(
    r"(?P<hours>\d{2,}):(?P<minutes>[0-5]\d):(?P<seconds>[0-5]\d)[,.](?P<millis>\d{1,3})"
    r"|(?P<short_minutes>[0-5]?\d):(?P<short_seconds>[0-5]\d)[,.](?P<short_millis>\d{1,3})"
)
_CUE_TIME = re.compile(r"^\s*(.*?)\s+-->\s+(\S+)")
_IGNORED_BLOCKS = ("NOTE", "STYLE", "REGION")


def _milliseconds(value: str) -> int:
    match = _TIMESTAMP.fullmatch(value.strip())
    if match is None:
        raise ValueError("Invalid subtitle timestamp")

    if match.group("hours") is not None:
        hours = int(match.group("hours") or "0")
        minutes = int(match.group("minutes") or "0")
        seconds = int(match.group("seconds") or "0")
        millis = int((match.group("millis") or "0").ljust(3, "0"))
    else:
        hours = 0
        minutes = int(match.group("short_minutes") or "0")
        seconds = int(match.group("short_seconds") or "0")
        millis = int((match.group("short_millis") or "0").ljust(3, "0"))

    return ((hours * 60 + minutes) * 60 + seconds) * 1000 + millis


def parse_subtitle_text(content: str) -> list[Segment]:
    """Parse SRT or WebVTT text into timestamp-preserving segments."""
    if not isinstance(content, str) or not content.strip():
        raise ValueError("Subtitle text is empty")

    normalized = content.lstrip("\ufeff").replace("\r\n", "\n").replace("\r", "\n")
    blocks = re.split(r"\n\s*\n", normalized.strip())
    segments: list[Segment] = []

    for block in blocks:
        lines = [line.strip() for line in block.split("\n") if line.strip()]
        if not lines:
            continue
        if lines[0].startswith("WEBVTT") or lines[0].startswith(_IGNORED_BLOCKS):
            continue

        time_index = next((i for i, line in enumerate(lines) if "-->" in line), -1)
        if time_index < 0:
            continue

        timing = _CUE_TIME.match(lines[time_index])
        if timing is None:
            raise ValueError("Invalid subtitle cue timing")

        start_ms = _milliseconds(timing.group(1))
        end_ms = _milliseconds(timing.group(2))
        if end_ms <= start_ms:
            raise ValueError("Subtitle cue end must be after its start")

        text_lines = lines[time_index + 1 :]
        if not text_lines:
            continue

        segments.append(
            Segment(
                id=f"cue-{len(segments) + 1}",
                source_start=start_ms / 1000,
                source_end=end_ms / 1000,
                source_text="\n".join(text_lines),
            )
        )

    if not segments:
        raise ValueError("No valid subtitle cues found")
    return segments

from __future__ import annotations

import pytest

from app.subtitles.parser import parse_subtitle_text


def test_parse_srt_preserves_timestamps_and_multiline_text() -> None:
    result = parse_subtitle_text(
        "1\\r\\n00:00:01,250 --> 00:00:03,500\\r\\nHello\\r\\nworld\\r\\n\\r\\n"
        "2\\r\\n00:00:04,000 --> 00:00:05,125\\r\\nGoodbye"
    )

    assert len(result) == 2
    assert result[0].source_start == 1.25
    assert result[0].source_end == 3.5
    assert result[0].source_text == "Hello\\nworld"
    assert result[1].source_start == 4.0
    assert result[1].source_end == 5.125


def test_parse_webvtt_accepts_short_timestamps_and_cue_settings() -> None:
    result = parse_subtitle_text(
        "\\ufeffWEBVTT\\n\\n"
        "intro\\n00:01.2 --> 00:02.50 align:start\\nSalaan\\n\\n"
        "00:03.000 --> 00:04.000\\nNabadgelyo"
    )

    assert [(cue.source_start, cue.source_end) for cue in result] == [
        (1.2, 2.5),
        (3.0, 4.0),
    ]


@pytest.mark.parametrize(
    "content",
    [
        "",
        "WEBVTT\\n\\nNOTE nothing here",
        "1\\n00:00:03,000 --> 00:00:01,000\\nBad order",
        "1\\nnot-a-time --> 00:00:02,000\\nBad time",
    ],
)
def test_invalid_or_empty_subtitles_are_rejected(content: str) -> None:
    with pytest.raises(ValueError):
        parse_subtitle_text(content)

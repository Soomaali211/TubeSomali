"""Official YouTube Data API v3 caption access.

The caller must supply an OAuth access token for an account permitted to edit the
video. Caption bytes are returned to the caller in memory; this module never
writes caption files or logs tokens/transcript text.
"""

from __future__ import annotations

import json
import re
from dataclasses import dataclass
from typing import Any, cast
from urllib.error import HTTPError, URLError
from urllib.parse import quote, urlencode
from urllib.request import Request, urlopen

_API = "https://www.googleapis.com/youtube/v3"
_VIDEO_ID = re.compile(r"^[A-Za-z0-9_-]{11}$")


class CaptionApiError(Exception):
    """Safe, stable error category for the YouTube captions API."""

    def __init__(self, code: str) -> None:
        self.code = code
        super().__init__(code)


@dataclass(frozen=True)
class CaptionTrack:
    id: str
    language: str
    name: str
    track_kind: str
    is_draft: bool


class YouTubeCaptionsClient:
    """Small stdlib-only client; inject OAuth access tokens per request."""

    def __init__(self, *, timeout: float = 15.0) -> None:
        if timeout <= 0:
            raise ValueError("timeout must be positive")
        self.timeout = timeout

    @staticmethod
    def _headers(access_token: str) -> dict[str, str]:
        token = access_token.strip()
        if not token or "\r" in token or "\n" in token:
            raise CaptionApiError("OAUTH_REQUIRED")
        return {
            "Authorization": f"Bearer {token}",
            "Accept": "application/json, text/vtt, application/octet-stream",
        }

    def _request(self, url: str, access_token: str, *, accept: str) -> bytes:
        headers = self._headers(access_token)
        headers["Accept"] = accept
        request = Request(url, headers=headers, method="GET")
        try:
            with urlopen(request, timeout=self.timeout) as response:
                return cast(bytes, response.read())
        except HTTPError as exc:
            if exc.code == 403:
                raise CaptionApiError("CAPTIONS_PERMISSION_DENIED") from None
            if exc.code == 404:
                raise CaptionApiError("CAPTIONS_NOT_FOUND") from None
            if exc.code == 429:
                raise CaptionApiError("RATE_LIMITED") from None
            if exc.code in (401,):
                raise CaptionApiError("OAUTH_REQUIRED") from None
            if exc.code >= 500:
                raise CaptionApiError("YOUTUBE_TEMPORARILY_UNAVAILABLE") from None
            raise CaptionApiError("YOUTUBE_API_ERROR") from None
        except (TimeoutError, URLError):
            raise CaptionApiError("YOUTUBE_NETWORK_ERROR") from None

    def list_tracks(self, video_id: str, access_token: str) -> list[CaptionTrack]:
        """List tracks visible to this OAuth user; an empty list means no visible tracks."""
        if not _VIDEO_ID.fullmatch(video_id):
            raise CaptionApiError("INVALID_VIDEO_ID")

        query = urlencode({"part": "snippet", "videoId": video_id})
        payload = self._request(
            f"{_API}/captions?{query}",
            access_token,
            accept="application/json",
        )
        try:
            decoded: Any = json.loads(payload)
            items = decoded.get("items", [])
            if not isinstance(items, list):
                raise TypeError("items must be a list")
            tracks: list[CaptionTrack] = []
            for item in items:
                snippet = item.get("snippet", {})
                track_id = item.get("id")
                language = snippet.get("language")
                if not isinstance(track_id, str) or not isinstance(language, str):
                    continue
                tracks.append(
                    CaptionTrack(
                        id=track_id,
                        language=language,
                        name=str(snippet.get("name") or ""),
                        track_kind=str(snippet.get("trackKind") or "standard"),
                        is_draft=bool(snippet.get("isDraft", False)),
                    )
                )
            return tracks
        except (AttributeError, TypeError, ValueError, json.JSONDecodeError):
            raise CaptionApiError("YOUTUBE_INVALID_RESPONSE") from None

    def download_track(
        self,
        track_id: str,
        access_token: str,
        *,
        language: str | None = None,
    ) -> str:
        """Return caption text in memory as WebVTT; never creates a local file."""
        if not track_id or "\r" in track_id or "\n" in track_id:
            raise CaptionApiError("INVALID_CAPTION_TRACK")
        params = {"tfmt": "vtt"}
        if language is not None:
            if not re.fullmatch(r"[a-z]{2}", language):
                raise CaptionApiError("INVALID_CAPTION_LANGUAGE")
            params["tlang"] = language
        query = urlencode(params)
        payload = self._request(
            f"{_API}/captions/{quote(track_id, safe='')}?{query}",
            access_token,
            accept="text/vtt, application/octet-stream",
        )
        try:
            return payload.decode("utf-8-sig")
        except UnicodeDecodeError:
            raise CaptionApiError("CAPTIONS_ENCODING_UNSUPPORTED") from None

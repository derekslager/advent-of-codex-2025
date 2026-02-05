from __future__ import annotations

from importlib import import_module
from types import ModuleType


def load_day(day: int) -> ModuleType:
    try:
        return import_module(f"aoc2025.days.day{day:02d}")
    except ModuleNotFoundError as exc:
        raise ValueError(f"day {day} not implemented") from exc

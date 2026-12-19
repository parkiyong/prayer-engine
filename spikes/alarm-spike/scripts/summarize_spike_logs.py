#!/usr/bin/env python3
"""
Pengolah log ekspor Spike A (CSV atau JSONL) menjadi ringkasan metrik per perangkat & varian.

Menghitung secara terpisah (sesuai PRD 2.1 §12):
- Jumlah SCHEDULED (N)
- TRIGGER_RECEIVED dan persentasenya terhadap SCHEDULED
- AUDIO_STARTED dan persentasenya terhadap SCHEDULED
- AUDIO_FAILED, PERMISSION_BLOCKED, UNKNOWN_AFTER_OS_RESTRICTION
- Median dan P95 delta_ms untuk TRIGGER_RECEIVED & AUDIO_STARTED
"""

from __future__ import annotations

import argparse
import csv
import json
import math
import sys
from collections import defaultdict
from dataclasses import dataclass
from pathlib import Path
from typing import Iterable


@dataclass(frozen=True)
class SpikeEvent:
    alarm_id: str
    variant: str
    stage: str
    delta_ms: int
    scenario_tag: str
    manufacturer: str
    model: str
    android_version: str


def parse_csv_file(path: Path) -> list[SpikeEvent]:
    events: list[SpikeEvent] = []
    with path.open("r", encoding="utf-8", newline="") as f:
        reader = csv.DictReader(f)
        for row in reader:
            if not row.get("stage"):
                continue
            events.append(
                SpikeEvent(
                    alarm_id=row.get("alarm_id", ""),
                    variant=row.get("variant", "unknown"),
                    stage=row.get("stage", ""),
                    delta_ms=int(row.get("delta_ms") or 0),
                    scenario_tag=row.get("scenario_tag", ""),
                    manufacturer=row.get("manufacturer", "unknown"),
                    model=row.get("model", "unknown"),
                    android_version=row.get("android_version", "unknown"),
                )
            )
    return events


def parse_jsonl_or_json_file(path: Path) -> list[SpikeEvent]:
    raw = path.read_text(encoding="utf-8").strip()
    if not raw:
        return []
    records: list[dict]
    if raw.startswith("["):
        records = json.loads(raw)
    else:
        records = [json.loads(line) for line in raw.splitlines() if line.strip()]

    events: list[SpikeEvent] = []
    for o in records:
        events.append(
            SpikeEvent(
                alarm_id=str(o.get("alarmId", "")),
                variant=str(o.get("variant", "unknown")),
                stage=str(o.get("stage", "")),
                delta_ms=int(o.get("deltaMs", 0)),
                scenario_tag=str(o.get("scenarioTag", "")),
                manufacturer=str(o.get("manufacturer", "unknown")),
                model=str(o.get("model", "unknown")),
                android_version=str(o.get("androidVersion", "unknown")),
            )
        )
    return events


def load_events(paths: Iterable[Path]) -> list[SpikeEvent]:
    all_events: list[SpikeEvent] = []
    for p in paths:
        suffix = p.suffix.lower()
        if suffix == ".csv":
            all_events.extend(parse_csv_file(p))
        else:
            all_events.extend(parse_jsonl_or_json_file(p))
    return all_events


def percentile(sorted_values: list[int], p: float) -> float | None:
    if not sorted_values:
        return None
    if len(sorted_values) == 1:
        return float(sorted_values[0])
    idx = (len(sorted_values) - 1) * p
    lo = math.floor(idx)
    hi = math.ceil(idx)
    if lo == hi:
        return float(sorted_values[lo])
    frac = idx - lo
    return sorted_values[lo] * (1.0 - frac) + sorted_values[hi] * frac


def summarize(events: list[SpikeEvent], group_by_scenario: bool = False) -> list[dict]:
    groups: dict[tuple[str, ...], list[SpikeEvent]] = defaultdict(list)
    for ev in events:
        device = f"{ev.manufacturer} {ev.model} (Android {ev.android_version})".strip()
        if group_by_scenario:
            key = (device, ev.variant, ev.scenario_tag)
        else:
            key = (device, ev.variant)
        groups[key].append(ev)

    summaries: list[dict] = []
    for key in sorted(groups.keys()):
        group = groups[key]
        scheduled_ids = {e.alarm_id for e in group if e.stage == "SCHEDULED" and e.alarm_id}
        trigger_events = [e for e in group if e.stage == "TRIGGER_RECEIVED"]
        audio_started_events = [e for e in group if e.stage == "AUDIO_STARTED"]

        # Jika log tidak memiliki alarm_id unik, hitung berdasarkan jumlah event
        n_sched = len(scheduled_ids) if scheduled_ids else sum(1 for e in group if e.stage == "SCHEDULED")
        n_trig = len({e.alarm_id for e in trigger_events if e.alarm_id}) if scheduled_ids else len(trigger_events)
        n_audio = len({e.alarm_id for e in audio_started_events if e.alarm_id}) if scheduled_ids else len(audio_started_events)

        n_audio_failed = sum(1 for e in group if e.stage == "AUDIO_FAILED")
        n_perm_blocked = sum(1 for e in group if e.stage == "PERMISSION_BLOCKED")
        n_unknown = sum(1 for e in group if e.stage == "UNKNOWN_AFTER_OS_RESTRICTION")

        trig_deltas = sorted(e.delta_ms for e in trigger_events)
        audio_deltas = sorted(e.delta_ms for e in audio_started_events)

        trig_pct = round((n_trig / n_sched) * 100.0, 2) if n_sched > 0 else None
        audio_pct = round((n_audio / n_sched) * 100.0, 2) if n_sched > 0 else None

        row = {
            "device": key[0],
            "variant": key[1],
            "scenario": key[2] if group_by_scenario else "ALL",
            "scheduled": n_sched,
            "trigger_received": n_trig,
            "trigger_pct": trig_pct,
            "audio_started": n_audio,
            "audio_pct": audio_pct,
            "audio_failed": n_audio_failed,
            "permission_blocked": n_perm_blocked,
            "unknown_after_os_restriction": n_unknown,
            "trigger_median_ms": percentile(trig_deltas, 0.50),
            "trigger_p95_ms": percentile(trig_deltas, 0.95),
            "audio_median_ms": percentile(audio_deltas, 0.50),
            "audio_p95_ms": percentile(audio_deltas, 0.95),
        }
        summaries.append(row)
    return summaries


def format_markdown(rows: list[dict]) -> str:
    if not rows:
        return "Tidak ada baris log ditemukan.\n"
    lines = [
        "| Perangkat | Varian | Skenario | N (`SCHEDULED`) | `TRIGGER_RECEIVED` | `AUDIO_STARTED` | Med/P95 Trigger (ms) | `AUDIO_FAILED` | `PERM_BLOCKED` | `UNKNOWN_OS` |",
        "|---|---|---|---:|---:|---:|---:|---:|---:|---:|",
    ]
    for r in rows:
        trig_str = f"{r['trigger_received']} ({r['trigger_pct']}%)" if r["trigger_pct"] is not None else f"{r['trigger_received']} (n/a)"
        aud_str = f"{r['audio_started']} ({r['audio_pct']}%)" if r["audio_pct"] is not None else f"{r['audio_started']} (n/a)"
        med = f"{r['trigger_median_ms']:.0f}" if r["trigger_median_ms"] is not None else "-"
        p95 = f"{r['trigger_p95_ms']:.0f}" if r["trigger_p95_ms"] is not None else "-"
        lines.append(
            f"| {r['device']} | {r['variant']} | {r['scenario']} | {r['scheduled']} | "
            f"{trig_str} | {aud_str} | {med} / {p95} | "
            f"{r['audio_failed']} | {r['permission_blocked']} | {r['unknown_after_os_restriction']} |"
        )
    return "\n".join(lines) + "\n"


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Ringkas log CSV/JSON/JSONL dari Spike A alarm-spike.")
    parser.add_argument("files", nargs="+", type=Path, help="Berkas log (.csv, .jsonl, atau .json)")
    parser.add_argument("--by-scenario", action="store_true", help="Kelompokkan juga per scenario_tag")
    parser.add_argument("--json", action="store_true", help="Keluarkan output dalam format JSON")
    args = parser.parse_args(argv)

    events = load_events(args.files)
    rows = summarize(events, group_by_scenario=args.by_scenario)
    if args.json:
        print(json.dumps(rows, indent=2))
    else:
        print(format_markdown(rows), end="")
    return 0


if __name__ == "__main__":
    sys.exit(main())

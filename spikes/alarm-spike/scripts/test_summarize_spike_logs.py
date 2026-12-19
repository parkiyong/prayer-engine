import tempfile
import unittest
from pathlib import Path

from summarize_spike_logs import load_events, percentile, summarize


class SummarizeSpikeLogsTest(unittest.TestCase):
    def test_percentile_basic(self) -> None:
        self.assertIsNone(percentile([], 0.5))
        self.assertEqual(percentile([120], 0.95), 120.0)
        self.assertEqual(percentile([100, 200, 300, 400], 0.50), 250.0)

    def test_summarize_csv_and_jsonl(self) -> None:
        csv_content = "\n".join(
            [
                "alarm_id,variant,scheduled_at_epoch_ms,scheduled_at_iso,stage,event_at_epoch_ms,event_at_iso,delta_ms,scenario_tag,manufacturer,model,android_version,sdk_int,exact_alarm_permission,battery_optimization_ignored,standby_bucket,detail",
                "a1,V3_SET_ALARM_CLOCK,1000,iso,SCHEDULED,900,iso,-100,soak_7d,Xiaomi,Redmi Note,14,34,GRANTED,false,ACTIVE(10),ok",
                "a1,V3_SET_ALARM_CLOCK,1000,iso,TRIGGER_RECEIVED,1200,iso,200,soak_7d,Xiaomi,Redmi Note,14,34,GRANTED,false,ACTIVE(10),ok",
                "a1,V3_SET_ALARM_CLOCK,1000,iso,AUDIO_STARTED,1350,iso,350,soak_7d,Xiaomi,Redmi Note,14,34,GRANTED,false,ACTIVE(10),ok",
                "a2,V3_SET_ALARM_CLOCK,2000,iso,SCHEDULED,1900,iso,-100,soak_7d,Xiaomi,Redmi Note,14,34,GRANTED,false,ACTIVE(10),ok",
                "a2,V3_SET_ALARM_CLOCK,2000,iso,UNKNOWN_AFTER_OS_RESTRICTION,5000,iso,3000,soak_7d,Xiaomi,Redmi Note,14,34,GRANTED,false,ACTIVE(10),missed",
            ]
        )
        with tempfile.TemporaryDirectory() as tmp:
            p = Path(tmp) / "sample.csv"
            p.write_text(csv_content, encoding="utf-8")
            events = load_events([p])
            rows = summarize(events)
            self.assertEqual(len(rows), 1)
            r = rows[0]
            self.assertEqual(r["scheduled"], 2)
            self.assertEqual(r["trigger_received"], 1)
            self.assertEqual(r["trigger_pct"], 50.0)
            self.assertEqual(r["audio_started"], 1)
            self.assertEqual(r["audio_pct"], 50.0)
            self.assertEqual(r["unknown_after_os_restriction"], 1)
            self.assertEqual(r["trigger_median_ms"], 200.0)


if __name__ == "__main__":
    unittest.main()

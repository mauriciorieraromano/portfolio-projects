import unittest
from pathlib import Path

import report

SAMPLE = Path(__file__).with_name("sample.csv")


class ReportTest(unittest.TestCase):
    def test_loads_valid_rows_and_reports_bad_ones(self):
        rows, errors = report.load(SAMPLE)
        self.assertEqual(len(rows), 5)
        self.assertEqual(len(errors), 1)
        self.assertIn("line 7", errors[0])

    def test_summary_by_area(self):
        summary = report.summarize(report.load(SAMPLE)[0])
        self.assertEqual(summary["Support"], {"total": 2, "open": 1, "avg_days": 1.0})
        self.assertEqual(summary["Networks"]["avg_days"], 4.0)

    def test_html_is_escaped(self):
        page = report.render({"<b>": {"total": 1, "open": 1, "avg_days": None}}, [])
        self.assertIn("&lt;b&gt;", page)


if __name__ == "__main__":
    unittest.main()

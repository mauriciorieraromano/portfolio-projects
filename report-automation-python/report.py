"""Turns a CSV of service requests into an HTML summary report."""
import argparse
import csv
import html
from collections import Counter
from datetime import date
from pathlib import Path

COLUMNS = {"id", "area", "opened", "closed"}


def load(path):
    """Returns (valid_rows, errors). Bad rows are reported, not silently dropped."""
    rows, errors = [], []
    with open(path, newline="", encoding="utf-8-sig") as file:
        reader = csv.DictReader(file)
        missing = COLUMNS - set(reader.fieldnames or [])
        if missing:
            raise ValueError(f"Missing columns: {', '.join(sorted(missing))}")
        for line, row in enumerate(reader, start=2):
            try:
                area = row["area"].strip()
                opened = date.fromisoformat(row["opened"].strip())
                closed_text = (row["closed"] or "").strip()
                closed = date.fromisoformat(closed_text) if closed_text else None
                if not area:
                    raise ValueError("empty area")
                if closed and closed < opened:
                    raise ValueError("closed before opened")
            except (ValueError, AttributeError) as error:
                errors.append(f"line {line}: {error}")
                continue
            rows.append({"area": area, "opened": opened, "closed": closed})
    return rows, errors


def summarize(rows):
    result = {}
    for area, total in sorted(Counter(r["area"] for r in rows).items()):
        days = [(r["closed"] - r["opened"]).days for r in rows if r["area"] == area and r["closed"]]
        result[area] = {
            "total": total,
            "open": total - len(days),
            "avg_days": round(sum(days) / len(days), 1) if days else None,
        }
    return result


def render(summary, errors):
    body = "".join(
        f"<tr><td>{html.escape(area)}</td><td>{s['total']}</td><td>{s['open']}</td>"
        f"<td>{'-' if s['avg_days'] is None else s['avg_days']}</td></tr>"
        for area, s in summary.items()
    )
    problems = "".join(f"<li>{html.escape(e)}</li>" for e in errors)
    return (
        '<!DOCTYPE html><meta charset="utf-8"><title>Service report</title>'
        "<style>body{font-family:system-ui;margin:2rem}td,th{border:1px solid #ccc;padding:.4rem .8rem}"
        "table{border-collapse:collapse}</style><h1>Service report</h1>"
        "<table><tr><th>Area</th><th>Requests</th><th>Open</th><th>Avg. days to close</th></tr>"
        f"{body}</table>" + (f"<h2>Skipped rows</h2><ul>{problems}</ul>" if errors else "")
    )


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("csv_file")
    parser.add_argument("-o", "--output", default="report.html")
    args = parser.parse_args()
    rows, errors = load(args.csv_file)
    Path(args.output).write_text(render(summarize(rows), errors), encoding="utf-8")
    print(f"{len(rows)} rows processed, {len(errors)} skipped -> {args.output}")


if __name__ == "__main__":
    main()

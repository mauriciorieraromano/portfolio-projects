# Report automation (Python)

Reads a CSV of service requests and produces an HTML report: requests per area, open cases and average days to close. Invalid rows are listed in the report instead of being silently ignored. Standard library only.

```bash
python report.py sample.csv -o report.html
python -m unittest
```

The sample data is fictional.

**En español:** automatiza un reporte de solicitudes de soporte a partir de un CSV.

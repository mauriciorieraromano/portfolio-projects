import sqlite3
import unittest
from pathlib import Path

HERE = Path(__file__).parent


def read(name):
    return (HERE / name).read_text(encoding="utf-8")


class SalesTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.db = sqlite3.connect(":memory:")
        cls.db.executescript(read("schema.sql") + read("seed.sql"))
        statements = [s for s in read("queries.sql").split(";\n") if s.strip()]
        cls.results = [cls.db.execute(s).fetchall() for s in statements]

    def test_monthly_revenue(self):
        self.assertEqual(self.results[0], [("2027-01", 12000, 12000), ("2027-02", 1700, 13700)])

    def test_top_customer(self):
        self.assertEqual(self.results[1][0], ("Comercial Andina", 9800, 1))

    def test_best_seller(self):
        self.assertEqual(self.results[2][0], ("Keyboard", 6))

    def test_gaps(self):
        self.assertEqual(self.results[3], [("Nuevo Cliente",)])
        self.assertEqual(self.results[4], [("Webcam",)])

    def test_constraints(self):
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute("INSERT INTO order_items VALUES (1, 4, 0, 220)")


if __name__ == "__main__":
    unittest.main()

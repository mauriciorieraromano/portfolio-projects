# Inventory (PHP + SQLite)

Web app to manage products and stock movements. Plain PHP 8 with PDO, no framework.

- Add and delete products, register stock in and out
- Stock can never go negative; low stock is highlighted
- Prepared statements, output escaping and CSRF protection

```bash
php -S localhost:8000 -t public   # open http://localhost:8000
php tests/run.php
```

Requires PHP 8.1+ with `pdo_sqlite`. Demo project: it has no user login.

**En español:** control de inventario con entradas, salidas y alerta de stock bajo.

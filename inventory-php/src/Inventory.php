<?php
declare(strict_types=1);

final class Inventory
{
    public function __construct(private PDO $db)
    {
        $db->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
        $db->exec('CREATE TABLE IF NOT EXISTS products (
            id INTEGER PRIMARY KEY,
            name TEXT NOT NULL UNIQUE,
            stock INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
            min_stock INTEGER NOT NULL DEFAULT 0
        )');
    }

    public function add(string $name, int $stock, int $minStock): int
    {
        $name = trim($name);
        if ($name === '' || $stock < 0 || $minStock < 0) {
            throw new InvalidArgumentException('Name is required and quantities cannot be negative');
        }
        $exists = $this->db->prepare('SELECT 1 FROM products WHERE name = ?');
        $exists->execute([$name]);
        if ($exists->fetchColumn()) {
            throw new InvalidArgumentException('Product already exists');
        }
        $this->db->prepare('INSERT INTO products (name, stock, min_stock) VALUES (?, ?, ?)')
            ->execute([$name, $stock, $minStock]);
        return (int) $this->db->lastInsertId();
    }

    /** Positive quantity = stock in, negative = stock out. */
    public function move(int $id, int $quantity): void
    {
        $update = $this->db->prepare('UPDATE products SET stock = stock + :q WHERE id = :id AND stock + :q >= 0');
        $update->bindValue(':q', $quantity, PDO::PARAM_INT);
        $update->bindValue(':id', $id, PDO::PARAM_INT);
        $update->execute();
        if ($update->rowCount() === 0) {
            throw new InvalidArgumentException('Unknown product or not enough stock');
        }
    }

    public function delete(int $id): void
    {
        $this->db->prepare('DELETE FROM products WHERE id = ?')->execute([$id]);
    }

    /** @return array<int, array{id:int,name:string,stock:int,min_stock:int}> */
    public function all(): array
    {
        return $this->db->query('SELECT * FROM products ORDER BY name')->fetchAll(PDO::FETCH_ASSOC);
    }
}

<?php
declare(strict_types=1);
require __DIR__ . '/../src/Inventory.php';

function check(bool $ok, string $label): void
{
    if (!$ok) {
        fwrite(STDERR, "FAIL: $label\n");
        exit(1);
    }
    echo "ok - $label\n";
}

function rejects(callable $action): bool
{
    try {
        $action();
    } catch (InvalidArgumentException) {
        return true;
    }
    return false;
}

$inventory = new Inventory(new PDO('sqlite::memory:'));
$id = $inventory->add('Keyboard', 5, 2);
check($inventory->all()[0]['stock'] === 5, 'adds a product');
$inventory->move($id, 3);
$inventory->move($id, -8);
check($inventory->all()[0]['stock'] === 0, 'registers stock in and out');
check(rejects(fn() => $inventory->move($id, -1)), 'never goes below zero');
check(rejects(fn() => $inventory->add('Keyboard', 1, 1)), 'rejects duplicates');
check(rejects(fn() => $inventory->add(' ', 1, 1)), 'rejects empty names');
$inventory->delete($id);
check($inventory->all() === [], 'deletes a product');

<?php
declare(strict_types=1);
require __DIR__ . '/../src/Inventory.php';

session_start();
$_SESSION['csrf'] ??= bin2hex(random_bytes(16));
$inventory = new Inventory(new PDO('sqlite:' . __DIR__ . '/../inventory.db'));
$error = '';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (!hash_equals($_SESSION['csrf'], (string) ($_POST['csrf'] ?? ''))) {
        http_response_code(403);
        exit('Invalid request');
    }
    try {
        match ($_POST['action'] ?? '') {
            'add' => $inventory->add((string) $_POST['name'], (int) $_POST['stock'], (int) $_POST['min_stock']),
            'in' => $inventory->move((int) $_POST['id'], abs((int) $_POST['quantity'])),
            'out' => $inventory->move((int) $_POST['id'], -abs((int) $_POST['quantity'])),
            'delete' => $inventory->delete((int) $_POST['id']),
            default => throw new InvalidArgumentException('Unknown action'),
        };
        header('Location: /');
        exit;
    } catch (InvalidArgumentException $e) {
        $error = $e->getMessage();
    }
}

function e(string|int $value): string
{
    return htmlspecialchars((string) $value, ENT_QUOTES, 'UTF-8');
}
$csrf = '<input type="hidden" name="csrf" value="' . e($_SESSION['csrf']) . '">';
?>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Inventory</title>
  <style>
    body { font-family: system-ui, sans-serif; max-width: 44rem; margin: 2rem auto; padding: 0 1rem; }
    table { width: 100%; border-collapse: collapse; margin-top: 1rem; }
    td, th { padding: .5rem; border-bottom: 1px solid #ddd; text-align: left; }
    input, button { font: inherit; padding: .35rem .6rem; }
    input[type=number] { width: 6rem; }
    .low { background: #fef3c7; }
    .error { color: #b91c1c; }
  </style>
</head>
<body>
  <h1>Inventory</h1>
  <?php if ($error): ?><p class="error"><?= e($error) ?></p><?php endif ?>
  <form method="post">
    <?= $csrf ?>
    <input name="name" placeholder="Product" required>
    <input name="stock" type="number" min="0" placeholder="Stock" required>
    <input name="min_stock" type="number" min="0" placeholder="Minimum" required>
    <button name="action" value="add">Add</button>
  </form>
  <table>
    <tr><th>Product</th><th>Stock</th><th>Minimum</th><th>Movement</th></tr>
    <?php foreach ($inventory->all() as $p): ?>
    <tr class="<?= $p['stock'] <= $p['min_stock'] ? 'low' : '' ?>">
      <td><?= e($p['name']) ?></td>
      <td><?= e($p['stock']) ?></td>
      <td><?= e($p['min_stock']) ?></td>
      <td>
        <form method="post">
          <?= $csrf ?>
          <input type="hidden" name="id" value="<?= e($p['id']) ?>">
          <input name="quantity" type="number" min="1" value="1">
          <button name="action" value="in">In</button>
          <button name="action" value="out">Out</button>
          <button name="action" value="delete">Delete</button>
        </form>
      </td>
    </tr>
    <?php endforeach ?>
  </table>
</body>
</html>

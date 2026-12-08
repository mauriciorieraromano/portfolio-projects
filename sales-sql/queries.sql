-- 1. Monthly revenue with running total
SELECT month, revenue, SUM(revenue) OVER (ORDER BY month) AS running_total
FROM (SELECT substr(ordered_on, 1, 7) AS month, SUM(total) AS revenue FROM order_totals GROUP BY month)
ORDER BY month;

-- 2. Customers ranked by spending
SELECT c.name, SUM(t.total) AS spent, RANK() OVER (ORDER BY SUM(t.total) DESC) AS position
FROM customers c
JOIN order_totals t ON t.customer_id = c.id
GROUP BY c.id
ORDER BY position;

-- 3. Best selling products by units
SELECT p.name, SUM(i.quantity) AS units
FROM order_items i
JOIN products p ON p.id = i.product_id
GROUP BY p.id
ORDER BY units DESC, p.name;

-- 4. Customers without orders
SELECT c.name FROM customers c
WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.customer_id = c.id);

-- 5. Products never sold
SELECT p.name FROM products p
LEFT JOIN order_items i ON i.product_id = p.id
WHERE i.product_id IS NULL;

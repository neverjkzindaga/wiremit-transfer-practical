-- Pending transfers that have been waiting for more than one hour.
SELECT
    t.id AS transfer_id,
    c.full_name AS customer_name,
    r.full_name AS recipient_name,
    t.amount,
    t.fee,
    t.currency,
    t.created_at
FROM transfers t
JOIN customers c ON c.id = t.customer_id
JOIN recipients r ON r.id = t.recipient_id
WHERE t.status = 'PENDING'
  AND t.created_at < CURRENT_TIMESTAMP - INTERVAL '1 hour'
ORDER BY t.created_at;

-- Transfer amount and fees per customer for the current month, highest amount first.
SELECT
    c.id AS customer_id,
    c.full_name AS customer_name,
    SUM(t.amount) AS transfer_amount,
    SUM(t.fee) AS fees
FROM transfers t
JOIN customers c ON c.id = t.customer_id
WHERE t.created_at >= DATE_TRUNC('month', CURRENT_DATE)
  AND t.created_at < DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month'
GROUP BY c.id, c.full_name
ORDER BY transfer_amount DESC;

-- Customers who have not sent a transfer.
SELECT c.id, c.full_name, c.email
FROM customers c
WHERE NOT EXISTS (
    SELECT 1
    FROM transfers t
    WHERE t.customer_id = c.id
)
ORDER BY c.full_name;

USE currency_converter;
SELECT * FROM currencies;
SELECT * FROM currencies WHERE code = 'EUR';
SELECT COUNT(*) AS currency_count FROM currencies;
SELECT * FROM currencies ORDER BY usd_per_unit DESC LIMIT 1;

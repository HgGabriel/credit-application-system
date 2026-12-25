-- DECIMAL with no precision rounds to whole numbers in H2, so 1500.75 was saved as 1501
ALTER TABLE credit ALTER COLUMN credit_value SET DATA TYPE DECIMAL(19, 2);

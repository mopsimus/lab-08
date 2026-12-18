INSERT INTO warehouses(id,name,quantity)
SELECT 1,'Основной',100 WHERE NOT EXISTS(SELECT 1 FROM warehouses WHERE id=1);
INSERT INTO warehouses(id,name,quantity)
SELECT 2,'Магазин',20 WHERE NOT EXISTS(SELECT 1 FROM warehouses WHERE id=2);
INSERT INTO warehouses(id,name,quantity)
SELECT 3,'Резерв',0 WHERE NOT EXISTS(SELECT 1 FROM warehouses WHERE id=3);

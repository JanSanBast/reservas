INSERT INTO pista (nombre, id_deporte)
SELECT 'Prueba ' || n, (SELECT id FROM deporte WHERE nombre = 'Pádel')
FROM generate_series(1, 20) AS n;

INSERT INTO reserva (id_pista, id_socio, inicio, fin, estado_reserva, creada_en)
SELECT p.id,
       (SELECT min(id) FROM socio),
       dia + make_interval(hours => hora),
       dia + make_interval(hours => hora + 1),
       'CONFIRMADA',
       now()
FROM pista p
         CROSS JOIN generate_series(TIMESTAMP '2025-01-01', TIMESTAMP '2025-12-31', INTERVAL '1 day') AS dia
         CROSS JOIN generate_series(8, 21) AS hora
WHERE p.nombre LIKE 'Prueba %';
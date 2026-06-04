## PREGUNTA 1: explica como funciona la relacion 1:N entre soc e incidente tanto en sql como en java
sql: La tabla INCIDENTES tiene una columna FK_SOC_ID con FOREIGN KEY que referencia al ID de SOC. Un SOC puede aparecer en muchas filas de INCIDENTES, pero cada INCIDENTE solo tiene un SOC.

java: La clase INCIDENTES contiene un atributo "private SOC soc". Cuando hacemos el mapping en el DAO, construimos el objeto SOC y se lo asignamos al INCIDENTE. Así el DAO devuelve objetos relacionados, no IDs sueltos.

## PREGUNTA 2: Explica por qué en Java utilizamos: private Soc soc; y no: private int socId
Usamos "private SOC soc" en lugar de "private int socId" porque el DAO debe devolver objetos Java completamente relacionados, no datos SQL crudos. Si guardamos solo el ID, obligamos a quien use el objeto a hacer otra consulta para obtener el soc, lo cual rompe la encapsulación y la arquitectura DAO. Con el objeto completo, tenemos acceso directo a todos sus atributos (soc.getNombre(), soc.getPais()) sin consultas adicionales.

## PREGUNTA 3: Explica qué ventaja aporta PreparedStatement frente a concatenar SQL manualmente
PreparedStatement: precompila la SQL con parámetros marcados con "?". Las ventajas son:
Seguridad: evita SQL Injection porque los valores nunca se insertan directamente en la cadena SQL.
Rendimiento: la base de datos compila el plan de ejecución una vez y lo reutiliza.
Limpieza: el código es más legible y mantenible que concatenar Strings.

Con concatenación manual, "WHERE id = " + id, un usuario podría inyectar código SQL malicioso. Con PreparedStatement eso es imposible.
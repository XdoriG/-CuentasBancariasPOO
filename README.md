# Cuentas Bancarias POO (ahorros y corrientes)

Proyecto en Java que mejora los ejercicios 2 y 3 de clase (cuentas bancarias con herencia y polimorfismo).
Funciona por consola con un menú y maneja dos tipos de cuenta:

- **Ahorros**: gana un interés (%) sobre su saldo y no puede quedar en negativo.
- **Corriente**: cobra un costo de operaciones (%) sobre el saldo positivo y permite un sobregiro hasta un límite.

## Estructura

```
src/
  entidad/       Cuenta (abstracta), Ahorros, Corriente, Titular
  excepciones/   SaldoInsuficienteException
  banco/         Banco (administra la lista de cuentas)
  app/           Main (menú) y PruebasAutomaticas
```

## Cómo compilar y ejecutar

Requiere Java 8 o superior (JDK).

Linux / macOS:

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out app.Main                 # programa con menú
java -cp out app.PruebasAutomaticas   # pruebas automáticas
```

Windows (PowerShell o CMD):

```bat
javac -encoding UTF-8 -d out src\entidad\*.java src\excepciones\*.java src\banco\*.java src\app\*.java
java -cp out app.Main
java -cp out app.PruebasAutomaticas
```

También se puede abrir en NetBeans o IntelliJ: crear un proyecto Java y copiar la carpeta `src`.

## Conceptos de POO aplicados

Abstracción (clase `Cuenta`), herencia (`Ahorros` y `Corriente`), polimorfismo (`calcularPorcentaje`,
`getDisponible`, `getTipo`), encapsulamiento (atributos privados con validación), composición
(`Cuenta` tiene un `Titular`; `Banco` tiene una lista de `Cuenta`) y manejo de excepciones.

# CRUD Notas de Estudiantes — Patrones Strategy & Observer

Nuevo proyecto en **Java 17/21** estructurado en las cuatro capas **`datos`**, **`logica`**, **`modelo`** y **`presentacion`**, aplicando los patrones de comportamiento GoF **Strategy** y **Observer** (sin Prototype ni Adapter).

---

## 1. Reglas de Negocio y Validaciones Implementadas

| Campo | Tipo | Regla implementada |
| :--- | :--- | :--- |
| `id` | Texto | Obligatorio y único con formato `L00XXXXXX` (ej. `L00000001`). Permite ingreso manual o generación automática si se deja vacío. |
| `apellidos` | Texto | Obligatorio (no vacío). |
| `nombres` | Texto | Obligatorio (no vacío). |
| `edad` | Entero | Obligatoria, validada entre **18 y 60 años**. |
| `email` | Texto | Obligatorio, formato válido `usuario@dominio`. |
| `notaP1, notaP2, notaP3` | Decimal | Obligatorias, entre **0 y 20**. |
| `promedio` | Decimal | Calculado internamente: `(notaP1 + notaP2 + notaP3) / 3` con **2 decimales**. **No editable por el usuario.** |
| `resultado` | Texto | `"Aprobado"` si `promedio >= 14`; en caso contrario, `"No aprobado"`. **No editable por el usuario.** |

### Datos iniciales precargados (4 estudiantes: 2 aprobados y 2 reprobados)
1. `L00000001` — Mendoza Silva Carlos Andrés (`16.50, 15.00, 17.50` → Promedio `16.33` → **Aprobado**)
2. `L00000002` — Morales Vega Lucía Fernanda (`14.00, 14.50, 15.00` → Promedio `14.50` → **Aprobado**)
3. `L00000003` — Herrera Castro Mateo Sebastián (`11.00, 12.50, 10.00` → Promedio `11.17` → **No aprobado**)
4. `L00000004` — Ríos Salazar Valentina Sofía (`13.50, 12.00, 13.00` → Promedio `12.83` → **No aprobado**)

---

## 2. Cómo compilar y ejecutar

### En PowerShell / Terminal de VS Code o IntelliJ
```powershell
cd "c:\Users\NW\OneDrive\Attachments\Escritorio\Análisis\crudNotasEstudiantes"
if (!(Test-Path out)) { mkdir out | Out-Null }
javac -encoding UTF-8 -Xlint:all -Werror -d out (Get-ChildItem -Recurse -Filter *.java src).FullName

# Interfaz gráfica (CRUD + Reporte de Aprobación + Strategy + Observer)
java "-Dfile.encoding=UTF-8" -cp out Main

# Pruebas automatizadas
java "-Dfile.encoding=UTF-8" -cp out presentacion.PruebaCrudNotasEstudiantes
```

### En CMD
```cmd
cd /d "c:\Users\NW\OneDrive\Attachments\Escritorio\Análisis\crudNotasEstudiantes"
if not exist out mkdir out
javac -encoding UTF-8 -Xlint:all -Werror -d out src\Main.java src\datos\*.java src\logica\*.java src\modelo\*.java src\presentacion\*.java
java -Dfile.encoding=UTF-8 -cp out Main
```

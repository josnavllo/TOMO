import os

path = r"e:\2o\Proyecto_intermodular\Hito_4\app\src\main\java\com\example\proyecto_inter\ui\screens\book\ReviewScreen.kt"

with open(path, 'r', encoding='utf-8') as f:
    lines = f.readlines()

for i, line in enumerate(lines):
    if "Cargar datos existentes cuando" in line:
        lines[i] = "    // Cargar datos existentes cuando el estado esté listo\n"
    elif "Navegar atr" in line and "al guardar" in line:
        lines[i] = "    // Navegar atrás al guardar\n"
    elif "Editar rese" in line and "else" in line:
        lines[i] = "                        text = if (state.existingReview != null) \"Editar reseña\" else \"Añadir reseña\",\n"
    elif "Estrella de fondo (vac" in line:
        lines[i] = "                // Estrella de fondo (vacía)\n"

with open(path, 'w', encoding='utf-8') as f:
    f.writelines(lines)

print("Done")

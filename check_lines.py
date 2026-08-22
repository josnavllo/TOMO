import os

path = r"e:\2o\Proyecto_intermodular\Hito_4\app\src\main\java\com\example\proyecto_inter\ui\screens\book\ReviewScreen.kt"

standard = set("áéíóúÁÉÍÓÚñÑ¡¿üÜ")
with open(path, 'r', encoding='utf-8') as f:
    lines = f.readlines()

for i, line in enumerate(lines):
    for c in line:
        if ord(c) > 127 and c not in standard:
            print(f"Line {i+1}: {line.strip()}")
            break

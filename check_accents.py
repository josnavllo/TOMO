import re

path = r"e:\2o\Proyecto_intermodular\Hito_4\app\src\main\java\com\example\proyecto_inter\ui\screens\book\ReviewScreen.kt"

with open(path, 'r', encoding='utf-8') as f:
    content = f.read()

# Find any non-ASCII characters that are not standard Spanish accents/punctuation
# Standard Spanish: áéíóúÁÉÍÓÚñÑ¡¿üÜ
standard = set("áéíóúÁÉÍÓÚñÑ¡¿üÜ")
weird = set()

for c in content:
    if ord(c) > 127 and c not in standard:
        weird.add(c)

print(f"Weird chars found: {weird}")

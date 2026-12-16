# Кастомные структуры SteamCore

`structure_examples` — встроенный датапак с небольшой тестовой руиной. Включи **Примеры структур SteamCore** в меню датапаков при создании тестового мира. На выделенном сервере новый мир можно создать с `initial-enabled-packs=vanilla,mod/steamcore:structure_examples` в `server.properties`. Генерация действует в новых чанках. Команда `/place structure steamcore:example_ruin` проверяет всю цепочку, а `/place template steamcore:example_ruin` размещает сам шаблон.

| Файл внутри `data/<namespace>/` | За что отвечает |
| --- | --- |
| `structure/<id>.nbt` | Шаблон, экспортированный структурным блоком |
| `worldgen/template_pool/<id>/start.json` | Стартовый пул шаблонов для jigsaw |
| `worldgen/structure/<id>.json` | Биомы, высота и правила размещения |
| `worldgen/structure_set/<id>.json` | Частота генерации и отдельный salt |
| `tags/worldgen/biome/has_structure/<id>.json` | Набор биомов для структуры |

Скопируй [пример](src/main/resources/structure_examples) в свой датапак и замени идентификаторы и NBT. Для размещения только командами достаточно убрать файл `structure_set`. Для проверки изменений в worldgen перезапусти мир.

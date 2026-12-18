# Pulpy Visual

Fabric-мод (клиентский) с визуальными эффектами и чёрно-белым меню с сакурой.
Меню открывается на **Right Shift**.

## Функции
Animations · Block Overlay · Hit Color · Fullbright · Target ESP · China Hat ·
Jump Circles · Nimbus · Freelook (удерживай Left Alt) · FPS Counter · Player Model (Among Us) · Rainbow

ЛКМ по карточке — вкл/выкл, ПКМ — настройка (цвет Hit Color, режим Block Overlay).
Настройки сохраняются в `config/pulpy_visual.json`.

## Как получить .jar через GitHub
1. Создай новый репозиторий на GitHub (пустой).
2. Загрузи в него всё содержимое этой папки (Add file → Upload files, либо через git push).
3. Открой вкладку **Actions** → workflow **Build Pulpy Visual** → дождись зелёной галочки.
4. Внутри запуска в разделе **Artifacts** скачай **Pulpy-Visual-jar** — внутри `pulpy-visual-1.0.0.jar`.
5. Положи jar в `.minecraft/mods` вместе с Fabric API.

Чтобы получить jar в Releases: создай тег, например `v1.0.0` — сборка прикрепится к релизу сама.

## Совместимость
Код собирается по API Minecraft 1.21.4. Каждый модуль обёрнут в защиту: если в более новой версии
(1.21.5–1.21.11) какой-то вызов изменился, модуль сам отключается и пишет причину в лог — игра не вылетает.
Миксины помечены как необязательные (`required: false`), поэтому несовпадение метода тоже не роняет игру.

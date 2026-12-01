package perfume;

import java.util.List;
import java.util.Map;

final class Page {
    private static final Map<String,String> PHOTO = Map.of("Древесные","wood","Цветочные","floral","Цитрусовые","citrus","Восточные","amber");
    private record BottlePhoto(String id, String label) {}
    private static final Map<String,BottlePhoto> EXAMPLES = Map.of(
            "Кедр", new BottlePhoto("326830", "M041"),
            "Ирис", new BottlePhoto("411829", "Дух Запада"),
            "Бергамот", new BottlePhoto("411826", "Вечное пламя"),
            "Амбра", new BottlePhoto("411827", "Чёрное солнце"),
            "Сандал", new BottlePhoto("477805", "W910"),
            "Пион", new BottlePhoto("411822", "Голубой ультрамарин"),
            "Мандарин", new BottlePhoto("173", "W117"),
            "Ветивер", new BottlePhoto("411820", "Божественный зелёный"));
    static String escape(String text) {
        return text.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");
    }
    private static String options(List<String> values, String selected) {
        var html = new StringBuilder();
        for (String value : values)
            html.append("<option").append(value.equals(selected) ? " selected" : "").append(">").append(escape(value)).append("</option>");
        return html.toString();
    }
    static String render(List<Catalog.Sample> catalog, List<Catalog.Sample> result, String message,
                         String family, int count, int budget, String note) {
        var h = new StringBuilder("""
            <!doctype html><html lang="ru"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
            <title>ESSENS — парфюмерная мастерская</title><link rel="stylesheet" href="/assets/studio.css">
            <script defer src="/assets/studio.js"></script><link rel="stylesheet" href="/assets/theme.css"><script src="/assets/theme.js"></script></head><body>
            <header><nav aria-label="Главное меню"><a href="/" class="brand">ESSENS</a><div><a href="#collection">Коллекция</a><a href="#edits">Наборы</a><a href="#finder">Подбор</a><a href="#tray">Мой набор <span id="nav-count">0</span></a><button type="button" class="theme-toggle" aria-label="Светлая тема" aria-pressed="false">Светлая тема</button></div></nav></header>
            <a data-atlas class="atlas-tab" href="/atlas">Атлас ↗</a>
            <dialog id="atlas-drawer" aria-label="Атлас флаконов"><div class="drawer-bar"><b>ESSENS</b><a href="/compass">Компас ↗</a><button type="button" class="theme-toggle" aria-label="Светлая тема" aria-pressed="false">Светлая тема</button><button type="button" id="close-atlas" aria-label="Закрыть атлас">×</button></div><iframe title="Коллекция флаконов ESSENS"></iframe></dialog>
            
            <main><section class="hero"><div><p class="over">ESSENS / Парфюмерная библиотека</p><h1>Ароматы<br><i>по нотам</i></h1>
            <a class="light-button" href="#collection">Смотреть каталог ↓</a></div></section>
            <section class="category-picker"><h2>Выбор из основных категорий</h2><div class="category-list"><a data-atlas href="/atlas"><span><svg aria-hidden="true" viewBox="0 0 32 32"><rect x="7" y="9" width="18" height="19" rx="4"/><path d="M12 9V4h8v5M11 18h10"/></svg></span>Все парфюмы</a>
<a data-atlas href="/atlas?group=%D0%94%D0%BB%D1%8F+%D0%B6%D0%B5%D0%BD%D1%89%D0%B8%D0%BD"><span><svg aria-hidden="true" viewBox="0 0 32 32"><path d="M6 22C6 13 14 9 25 6c1 13-6 21-16 17m0 4 12-15"/></svg></span>Для женщин</a>
<a data-atlas href="/atlas?group=%D0%94%D0%BB%D1%8F+%D0%BC%D1%83%D0%B6%D1%87%D0%B8%D0%BD"><span><svg aria-hidden="true" viewBox="0 0 32 32"><path d="m6 22 8-14 5 9 3-5 5 10z"/></svg></span>Для мужчин</a>
<a data-atlas href="/atlas?group=Luxury"><span><svg aria-hidden="true" viewBox="0 0 32 32"><path d="m5 12 6-7h10l6 7-11 15zM5 12h22m-16-7 5 22 5-22"/></svg></span>Luxury</a>
<a data-atlas href="/atlas?character=%D0%A5%D0%BE%D0%BB%D0%BE%D0%B4%D0%BD%D1%8B%D0%B5"><span><svg aria-hidden="true" viewBox="0 0 32 32"><path d="M16 3v26M5 9l22 14M5 23 27 9M12 6l4 4 4-4M12 26l4-4 4 4"/></svg></span>Холодные</a>
<a data-atlas href="/atlas?character=%D0%A6%D0%B8%D1%82%D1%80%D1%83%D1%81%D0%BE%D0%B2%D1%8B%D0%B5"><span><svg aria-hidden="true" viewBox="0 0 32 32"><path d="M4 16h24a12 12 0 0 1-24 0zm12 0v9m0-9-7 6m7-6 7 6M16 12q-1-8 9-7-2 7-9 7z"/></svg></span>Цитрусовые</a>
<a data-atlas href="/atlas?character=%D0%A6%D0%B2%D0%B5%D1%82%D0%BE%D1%87%D0%BD%D1%8B%D0%B5"><span><svg aria-hidden="true" viewBox="0 0 32 32"><path d="M16 12c-8-15-17 1-6 5-10 8 4 16 6 4 7 12 17 0 6-4 10-8-3-16-6-5z"/><circle cx="16" cy="16" r="3"/></svg></span>Цветочные</a>
<a data-atlas href="/atlas?character=%D0%94%D1%80%D0%B5%D0%B2%D0%B5%D1%81%D0%BD%D1%8B%D0%B5"><span><svg aria-hidden="true" viewBox="0 0 32 32"><path d="m16 3-8 11h4L5 23h22l-7-9h4zM16 23v6"/></svg></span>Древесные</a>
<a data-atlas href="/atlas?character=%D0%A2%D1%91%D0%BF%D0%BB%D1%8B%D0%B5+%D0%B8+%D0%BF%D1%80%D1%8F%D0%BD%D1%8B%D0%B5"><span><svg aria-hidden="true" viewBox="0 0 32 32"><path d="M17 3c3 9-5 10-2 16 4-1 6-5 6-8 11 13-1 21-9 16-8-5-3-11 1-15 0 4 1 4 1 4-1-5 1-8 3-13z"/></svg></span>Тёплые и пряные</a>
<a data-atlas href="/atlas?character=%D0%A1%D0%BB%D0%B0%D0%B4%D0%BA%D0%B8%D0%B5"><span><svg aria-hidden="true" viewBox="0 0 32 32"><path d="M11 11c5-7 14 2 9 8s-15-1-9-8zm-1 0L4 8l1 8 5-1m11 2 6-1 1 8-7-4"/></svg></span>Сладкие</a></div></section>
            <section id="collection"><div class="heading"><h2>Каталог ароматов</h2><input id="search" type="search" aria-label="Поиск по названию или ноте" placeholder="Название или нота"></div>
            <div class="tools"><div id="families" aria-label="Семейства ароматов"><button data-filter="" aria-pressed="true">Все</button>
            """);
        for (String f : Catalog.FAMILIES) h.append("<button data-filter='").append(f).append("' aria-pressed=false>").append(f).append("</button>");
        h.append("""
            </div><label>Сортировка <select id="sort"><option value="catalog">По коллекции</option><option value="low">Сначала дешевле</option><option value="high">Сначала дороже</option></select></label></div>
            <div class="cards">
            """);
        for (var s : catalog) {
            String name = escape(s.name()), notes = escape(s.notes());
            BottlePhoto bottle = EXAMPLES.get(s.name());
            String photo = bottle == null ? PHOTO.get(s.family()) : "bottles/" + bottle.id();
            h.append("<article data-name=\"").append(name).append("\" data-family=\"").append(s.family()).append("\" data-notes=\"").append(notes)
             .append("\" data-price=\"").append(s.price()).append("\"><button class=portrait data-action=detail aria-label=\"Открыть аромат ").append(name)
             .append("\"><img loading=lazy alt='' src='/assets/").append(photo).append(".jpg'>");
            if (bottle != null) h.append("<span class=photo-credit>На фото · ESSENS ").append(bottle.label()).append("</span>");
            h.append("</button><small>").append(s.family()).append(" / 2 мл</small><h3>").append(name).append("</h3><p>")
             .append(notes.isEmpty() ? "Ноты пока не указаны" : notes.replace(",", " · ")).append("</p><strong>").append(s.price())
             .append(" ₽</strong><div class=actions><button data-action=set>В набор</button><button class=ghost data-action=compare>Сравнить</button></div></article>");
        }
        h.append("""
            </div><p id="empty" hidden>По этому запросу ароматов нет.</p></section>
            <dialog id="product" aria-labelledby="product-name"><button id="close-product" aria-label="Закрыть карточку">×</button>
            <img id="product-photo" alt=""><div class="product-info"><small id="product-family"></small><h2 id="product-name"></h2>
            <dl id="pyramid"></dl><strong id="product-price"></strong><button id="product-add">В набор</button></div></dialog>
            <section id="edits"><h2>Готовые наборы</h2><div class="edits" id="presets"></div></section>
            <section id="finder"><h2>Подбор пробников</h2><form class="finder" action="/select#finder">
            """);
        h.append("<label>Семейство<select name=family>").append(options(Catalog.FAMILIES,family)).append("</select></label>")
         .append("<label>Любимая нота<select name=note><option value=''>Любая</option>").append(options(Catalog.NOTES,note)).append("</select></label>")
         .append("<label>Количество<input type=number min=1 max=3 required name=count value=").append(count).append("></label>")
         .append("<label>Бюджет, ₽<input type=number min=1 required name=budget value=").append(budget).append("></label><button>Подобрать</button></form>");
        if (!message.isEmpty()) h.append("<p class=notice role=status>").append(escape(message)).append("</p>");
        if (!result.isEmpty()) {
            h.append("<div class=match><h3>Ваш подбор</h3><ul>");
            for (var s : result) h.append("<li data-match=\"").append(escape(s.name())).append("\">").append(escape(s.name())).append(" · ").append(s.price()).append(" ₽</li>");
            h.append("</ul><strong>Итого ").append(result.stream().mapToInt(Catalog.Sample::price).sum()).append(" ₽</strong> <button id=use-match>Сохранить этот набор</button></div>");
        }
        h.append("""
            </section>
            <section class="workspace"><div id="compare"><h2>Сравнение</h2><div id="comparison"></div></div>
            <div id="tray"><h2>Мой набор</h2><div id="selection"></div></div></section>
            <p id="status" role="status" aria-live="polite"></p>
            <details id="add"><summary>Добавить аромат в каталог</summary><form method="post" action="/add" class="finder">
            <label>Название<input required maxlength="60" name="name"></label>
            """).append("<label>Семейство<select name=family>").append(options(Catalog.FAMILIES,"")).append("</select></label>");
        String[][] levels={{"top","Верхняя нота","Бергамот"},{"heart","Нота сердца","Кедр"},{"base","Базовая нота","Мускус"}};
        for(var level:levels) h.append("<label>").append(level[1]).append("<select name=").append(level[0]).append(">").append(options(Catalog.NOTES,level[2])).append("</select></label>");
        return h.append("<label>Цена за 2 мл, ₽<input required type=number name=price min=1 max=100000></label><button>Добавить</button></form></details></main></body></html>").toString();
    }
}

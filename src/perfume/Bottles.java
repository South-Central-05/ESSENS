package perfume;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static perfume.Page.escape;

final class Bottles {
    record Bottle(String id, String group, String name, String url) {}
    static final List<String> GROUPS = List.of("Для женщин", "Для мужчин", "Luxury");
    private final List<Bottle> collection;

    static final List<String> CHARACTERS = List.of("Холодные","Цитрусовые","Цветочные","Древесные","Тёплые и пряные","Сладкие");
    private final Map<String,Map<String,String>> tags = new HashMap<>();

    Bottles() throws IOException {
        try (var stream = Bottles.class.getResourceAsStream("web/character.tsv")) {
            if (stream == null) throw new IOException("Отсутствуют метки ароматов.");
            try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                for (String line; (line = reader.readLine()) != null;) {
                    var fields = line.split("\t");
                    tags.computeIfAbsent(fields[0], k -> new LinkedHashMap<>()).put(fields[1], fields[2]);
                }
            }
        }
        try (var stream = Bottles.class.getResourceAsStream("web/bottles.tsv")) {
            if (stream == null) throw new IOException("Отсутствует каталог флаконов.");
            try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                collection = reader.lines().map(line -> line.split("\t")).map(p -> new Bottle(p[0],p[1],p[2],p[3])).toList();
            }
        }
    }

    String compass(String first, String second) {
        boolean submitted = !first.isEmpty() || !second.isEmpty();
        var h = new StringBuilder("""
            <!doctype html><html lang="ru"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
            <title>Парфюмерный компас · ESSENS</title><link rel="stylesheet" href="/assets/atlas.css"><link rel="stylesheet" href="/assets/navigation.css"><link rel="stylesheet" href="/assets/theme.css"><script src="/assets/theme.js"></script></head><body>
            """).append(Navigation.header()).append("""
            <main class="compass-page"><section class="compass-cover"><h1>Парфюмерный <em>компас</em></h1>
            <p>Какие два характера хочется почувствовать в одном флаконе?</p></section>
            <form class="compass-form" action="/compass#matches">
            """);
        String[] keys = {"first","second"};
        for (String key : keys) {
            boolean primary = key.equals("first");
            String selected = submitted ? (primary ? first : second) : (primary ? "Холодные" : "Древесные");
            h.append("<label>").append(primary ? "Первый характер" : "Второй характер").append("<select name=").append(key).append(">");
            for (String c:CHARACTERS) h.append("<option").append(c.equals(selected)?" selected":"").append(">").append(c).append("</option>");
            h.append("</select></label>");
        }
        h.append("<button>Найти сочетание</button></form><section id=matches>");
        if (submitted) {
            if (!CHARACTERS.contains(first) || !CHARACTERS.contains(second) || first.equals(second)) {
                h.append("<p>Выберите два разных характера.</p>");
            } else {
                var picks = collection.stream().filter(b -> {
                    var p = tags.getOrDefault(b.id(),Map.of());
                    return p.containsKey(first) && p.containsKey(second);
                }).toList();
                h.append("<h2>Подходящие ароматы · ").append(picks.size()).append("</h2><div class=pick-grid>");
                for (Bottle b:picks) {
                    var profile = tags.get(b.id());
                    h.append("<article><img loading=lazy alt='' src='/assets/bottles/").append(b.id()).append(".jpg'><div><small>").append(escape(b.group()))
                     .append("</small><h3>").append(escape(b.name())).append("</h3><dl><dt>").append(first).append("</dt><dd>")
                     .append(escape(profile.get(first))).append("</dd><dt>").append(second).append("</dt><dd>").append(escape(profile.get(second)))
                     .append("</dd></dl><a href='/atlas?q=").append(Navigation.encode(b.name())).append("#results'>Посмотреть флакон →</a></div></article>");
                }
                h.append("</div>");
                if(picks.isEmpty()) h.append("<p>Совпадений пока нет. Попробуйте поменять одно предпочтение.</p>");
            }
        }
        return h.append("</section></main></body></html>").toString();
    }

    String render(String query, String group, String character, boolean panel) {
        String route = panel ? "/atlas-panel" : "/atlas";
        String term = query.strip().toLowerCase(Locale.ROOT);
        var results = collection.stream().filter(b -> group.isEmpty() || b.group().equals(group))
            .filter(b -> character.isEmpty() || tags.getOrDefault(b.id(), Map.of()).containsKey(character))
            .filter(b -> b.name().toLowerCase(Locale.ROOT).contains(term)).toList();
        var h = new StringBuilder("""
            <!doctype html><html lang="ru"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
            <title>Атлас флаконов · ESSENS</title><link rel="stylesheet" href="/assets/index.css"><link rel="stylesheet" href="/assets/theme.css"><script src="/assets/theme.js"></script></head><body>
            """);
        if (!panel) h.append("<nav><a href='/'>ESSENS</a><a href='/compass'>Компас ↗</a><button type='button' class='theme-toggle' aria-label='Светлая тема' aria-pressed='false'>Светлая тема</button></nav>");
        h.append("<main><h1>Атлас флаконов</h1><form action='").append(route).append("'>")
         .append("<div class=search><input type=search aria-label='Название или код' name=q placeholder='Название или код' value=\"")
         .append(escape(query)).append("\"><button>Найти</button></div><details class=filters");
        if (!group.isEmpty() || !character.isEmpty()) h.append(" open");
        h.append("><summary>Фильтры</summary><div class=fields><label>Коллекция<select name=group><option value=''>Все коллекции</option>");
        for(String g:GROUPS) h.append("<option").append(g.equals(group)?" selected":"").append(">").append(g).append("</option>");
        h.append("</select></label><label>Характер аромата<select name=character><option value=''>Любой характер</option>");
        for(String tag:CHARACTERS) h.append("<option").append(tag.equals(character)?" selected":"").append(">").append(tag).append("</option>");
        h.append("</select></label><button>Применить</button></div></details></form>");
        h.append("<section id=results aria-label='Результаты поиска'><div class=count>Найдено: ").append(results.size());
        if (!query.isEmpty() || !group.isEmpty() || !character.isEmpty()) h.append("<a href='").append(route).append("'>Сбросить</a>");
        h.append("</div><div class=shelves>");
        for (Bottle b:results) {
            h.append("<details class=bottle><summary><img loading=lazy alt='' src='/assets/bottles/").append(b.id())
             .append(".jpg'><small>").append(escape(b.group())).append("</small><strong>").append(escape(b.name()))
             .append("</strong></summary><div class=detail>");
            var profile = tags.getOrDefault(b.id(), Map.of());
            if(!profile.isEmpty()) {
                h.append("<p class=caption>Характер по описанию и нотам ESSENS</p><dl class=evidence>");
                profile.forEach((tag,notes) -> h.append("<dt>").append(escape(tag)).append("</dt><dd>").append(escape(notes)).append("</dd>"));
                h.append("</dl>");
            }
            h.append("<a target='_blank' rel='noopener' href=\"").append(escape(b.url()))
             .append("\">Карточка ESSENS ↗</a></div></details>");
        }
        if(results.isEmpty()) h.append("<p>Попробуйте изменить характер аромата, коллекцию или поисковый запрос.</p>");
        return h.append("</div></section></main></body></html>").toString();
    }
}

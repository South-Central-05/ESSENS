package perfume;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

final class Navigation {
    static String encode(String value) { return URLEncoder.encode(value, StandardCharsets.UTF_8); }
    static String header() {
        var h=new StringBuilder("""
          <header class="mast"><div class="utility"><span>Парфюмерная библиотека</span><a href="/studio#tray">Мой набор <span id="nav-count"></span> ↗</a></div>
          <nav aria-label="Главное меню"><a href="/" class="wordmark">ESSENS</a><div class="links"><a href="/atlas">Атлас</a>
          """);
        menu(h,"Коллекции","group",Bottles.GROUPS);
        menu(h,"Характер","character",Bottles.CHARACTERS);
        return h.append("""
          <a href="/studio">Пробники</a></div><div class="navtools"><details><summary>Поиск</summary><form action="/atlas#results"><label>
          Название или код<input name="q" type="search" placeholder="Например, w203" required></label><button>Найти</button></form></details>
          <a class="compass-link" href="/compass">Компас ↗</a><button type="button" class="theme-toggle" aria-label="Светлая тема" aria-pressed="false">Светлая тема</button></div></nav></header>
          """).toString();
    }
    private static void menu(StringBuilder h,String title,String key,java.util.List<String> values) {
        h.append("<details><summary>").append(title).append("</summary><div class=dropdown>");
        for(String v:values) h.append("<a href='/atlas?").append(key).append("=").append(encode(v)).append("#results'>").append(v).append("</a>");
        h.append("</div></details>");
    }
}

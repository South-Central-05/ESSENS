package perfume;

import java.nio.file.*;

public class CatalogTest {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Проверка не пройдена");
    }
    private static void rejected(Runnable action) {
        try { action.run(); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Ожидался отказ");
    }
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("perfume-test");
        Path file = dir.resolve("catalog.tsv");
        try {
            var c = new Catalog(file);
            check(c.select("Древесные",3,1500).stream().mapToInt(Catalog.Sample::price).sum() == 1500);
            rejected(() -> c.select("Древесные",3,1499));
            rejected(() -> c.select("Восточные",2,9999));
            rejected(() -> c.select("Древесные",0,500));
            rejected(() -> new Catalog.Sample("Вишня","Цветочные",-5));
            c.add(new Catalog.Sample("Кипарис","Древесные",300));
            check(c.select("Древесные",3,1500).get(0).name().equals("Кипарис"));
            check(new Catalog(file).all().equals(c.all()));
            try {
                c.add(new Catalog.Sample("кипарис","Древесные",750));
                throw new AssertionError("Повторное название пропущено");
            } catch (IllegalArgumentException expected) { check(c.all().size() == 9); }
            check(c.select("Древесные", 2, 1000, "Бергамот").size() == 2);
            rejected(() -> c.select("Древесные", 3, 3000, "Бергамот"));
            Files.writeString(file, "Кедр\tДревесные\t450\nАвторский\tЦветочные\t390\n");
            var legacy = new Catalog(file);
            check(legacy.all().get(0).notes().contains("Кедр"));
            check(legacy.all().get(1).notes().isEmpty());
            legacy.add(new Catalog.Sample("Роса","Цветочные",420,"Роза,Ирис,Мускус"));
            check(new Catalog(file).all().equals(legacy.all()));
            System.out.println("Все проверки каталога пройдены.");
        } finally { Files.deleteIfExists(file); Files.deleteIfExists(dir); }
    }
}

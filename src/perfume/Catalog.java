package perfume;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

final class Catalog {
    static final List<String> FAMILIES = List.of("Древесные", "Цветочные", "Цитрусовые", "Восточные");
    static final List<String> NOTES = List.of("Кедр", "Бергамот", "Мускус", "Роза", "Ваниль", "Ирис", "Сандал", "Ветивер", "Амбра", "Пион", "Мандарин");
    private static final Map<String, String> PROFILES = Map.of(
            "Кедр","Бергамот,Кедр,Мускус", "Сандал","Ирис,Сандал,Ваниль",
            "Ветивер","Бергамот,Ветивер,Кедр", "Ирис","Бергамот,Ирис,Мускус",
            "Пион","Пион,Роза,Мускус", "Бергамот","Бергамот,Мандарин,Кедр",
            "Мандарин","Мандарин,Бергамот,Мускус", "Амбра","Роза,Амбра,Ваниль");
    record Sample(String name, String family, int price, String notes) {
        Sample(String name, String family, int price) {
            this(name, family, price, PROFILES.getOrDefault(name, ""));
        }
        Sample {
            name = name.strip();
            if (!notes.isEmpty() && (notes.split(",", -1).length != 3 ||
                    !Arrays.stream(notes.split(",", -1)).allMatch(NOTES::contains)))
                throw new IllegalArgumentException("Выберите три ноты пирамиды.");
            if (name.isEmpty() || name.length() > 60 || name.chars().anyMatch(Character::isISOControl))
                throw new IllegalArgumentException("Введите название длиной от 1 до 60 символов.");
            if (family == null || !FAMILIES.contains(family)) throw new IllegalArgumentException("Выберите семейство из списка.");
            if (price < 1 || price > 100000) throw new IllegalArgumentException("Цена должна быть от 1 до 100 000 ₽.");
        }
    }

    private final Path file;
    private final List<Sample> samples = new ArrayList<>();

    Catalog(Path file) throws IOException {
        this.file = file.toAbsolutePath();
        if (Files.exists(this.file)) {
            for (String line : Files.readAllLines(this.file, StandardCharsets.UTF_8)) {
                String[] fields = line.split("\t", -1);
                if (fields.length != 3 && fields.length != 4) throw new IOException("Некорректная строка каталога.");
                int price = Integer.parseInt(fields[2]);
                samples.add(fields.length == 3 ? new Sample(fields[0], fields[1], price)
                        : new Sample(fields[0], fields[1], price, fields[3]));
            }
        } else {
            samples.addAll(List.of(new Sample("Кедр", "Древесные", 450), new Sample("Сандал", "Древесные", 500),
                    new Sample("Ветивер", "Древесные", 550), new Sample("Ирис", "Цветочные", 400),
                    new Sample("Пион", "Цветочные", 470), new Sample("Бергамот", "Цитрусовые", 420),
                    new Sample("Мандарин", "Цитрусовые", 390), new Sample("Амбра", "Восточные", 580)));
            save(samples);
        }
    }

    synchronized List<Sample> all() { return List.copyOf(samples); }

    synchronized void add(Sample sample) throws IOException {
        if (samples.stream().anyMatch(s -> s.name().equalsIgnoreCase(sample.name())))
            throw new IllegalArgumentException("Аромат с таким названием уже есть.");
        var updated = new ArrayList<>(samples);
        updated.add(sample);
        save(updated);
        samples.add(sample);
    }

    private void save(List<Sample> values) throws IOException {
        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), "catalog-", ".tmp");
        try {
            var lines = values.stream().map(s -> String.join("\t", s.name(), s.family(), Integer.toString(s.price()), s.notes())).toList();
            Files.write(temporary, lines, StandardCharsets.UTF_8);
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temporary); }
    }

    synchronized List<Sample> select(String family, int count, int budget) {
        return select(family, count, budget, "");
    }

    synchronized List<Sample> select(String family, int count, int budget, String note) {
        if (!note.isEmpty() && !NOTES.contains(note)) throw new IllegalArgumentException("Неизвестная нота.");
        if (!FAMILIES.contains(family) || count < 1 || count > 3 || budget < 1)
            throw new IllegalArgumentException("Выберите семейство, от 1 до 3 пробников и положительный бюджет.");
        var cheapest = samples.stream().filter(s -> s.family().equals(family))
                .filter(s -> note.isEmpty() || Arrays.asList(s.notes().split(",")).contains(note))
                .sorted(Comparator.comparingInt(Sample::price).thenComparing(Sample::name)).limit(count).toList();
        if (cheapest.size() < count) throw new IllegalArgumentException("С выбранными условиями доступно только " + cheapest.size() + " разных пробников.");
        int total = cheapest.stream().mapToInt(Sample::price).sum();
        if (total > budget) throw new IllegalArgumentException("Минимальная стоимость такого набора — " + total + " ₽.");
        return cheapest;
    }
}

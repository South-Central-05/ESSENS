'use strict';
const cards = [...document.querySelectorAll('article[data-name]')];
// Alternate families in the opening display.
const groups = new Map();
for (const card of cards) {
    const family = card.dataset.family;
    if (!groups.has(family)) groups.set(family, []);
    groups.get(family).push(card);
}
const displayOrder = [];
while (displayOrder.length < cards.length) {
    for (const group of groups.values()) if (group.length) displayOrder.push(group.shift());
}
const catalog = new Map(cards.map(card => [card.dataset.name, card.dataset]));
const key = 'essens.discovery-set.v1';
let tray = [];
try {
    const saved = JSON.parse(localStorage.getItem(key) || '[]');
    if (Array.isArray(saved)) tray = [...new Set(saved.filter(name => catalog.has(name)))].slice(0, 3);
} catch { /* The set remains usable without browser storage. */ }
let comparison = [];
let timer;
function announce(text) {
    const status = document.querySelector('#status');
    status.textContent = text;
    clearTimeout(timer);
    timer = setTimeout(() => status.textContent = '', 3500);
}
function element(tag, text) {
    const node = document.createElement(tag);
    node.textContent = text;
    return node;
}
function save() {
    try { localStorage.setItem(key, JSON.stringify(tray)); }
    catch { announce('Набор доступен до закрытия страницы.'); }
}
function toggle(names, name, max) {
    if (names.includes(name)) return names.filter(item => item !== name);
    if (names.length === max) {
        announce('Сначала уберите один аромат. Максимум — ' + max + '.');
        return names;
    }
    return [...names, name];
}
function draw() {
    document.querySelector('#nav-count').textContent = tray.length;
    const selection = document.querySelector('#selection');
    selection.textContent = '';
    let total = 0;
    for (const name of tray) {
        const sample = catalog.get(name);
        total += Number(sample.price);
        const line = element('div','');
        line.className = 'row';
        const remove = element('button','Убрать');
        remove.className = 'remove';
        remove.setAttribute('aria-label','Убрать ' + name);
        remove.onclick = () => { tray = tray.filter(item => item !== name); save(); draw(); };
        line.append(element('span',name + ' · ' + sample.price + ' ₽'),remove);
        selection.append(line);
    }
    selection.append(element('p',tray.length ? 'Итого ' + total + ' ₽' : 'Добавьте пробники из коллекции.'));
    const target = document.querySelector('#comparison');
    target.textContent = '';
    if (comparison.length) {
        const table = element('table','');
        const rows = [['Аромат',...comparison], ['Семейство',...comparison.map(n => catalog.get(n).family)]];
        ['Верхняя нота','Сердце','База'].forEach((level,i) => rows.push([level,...comparison.map(n => catalog.get(n).notes.split(',')[i] || '—')]));
        rows.push(['Цена',...comparison.map(n => catalog.get(n).price + ' ₽')]);
        for (const fields of rows) {
            const row = table.insertRow();
            fields.forEach((value,i) => row.append(element(i ? 'td' : 'th',value)));
        }
        target.append(table);
    } else target.append(element('p','Отметьте ароматы кнопкой «Сравнить».'));
    for (const card of cards) {
        const name = card.dataset.name;
        const selected = card.querySelector('[data-action=set]');
        const compared = card.querySelector('[data-action=compare]');
        selected.textContent = tray.includes(name) ? 'Убрать из набора' : 'В набор';
        selected.setAttribute('aria-pressed', tray.includes(name));
        compared.textContent = comparison.includes(name) ? 'В сравнении ✓' : 'Сравнить';
        compared.setAttribute('aria-pressed', comparison.includes(name));
    }
}
for (const card of cards) {
    card.querySelector('[data-action=set]').onclick = () => { tray = toggle(tray,card.dataset.name,3); save(); draw(); };
    card.querySelector('[data-action=compare]').onclick = () => { comparison = toggle(comparison,card.dataset.name,2); draw(); };
}
let familyFilter = '';
const search = document.querySelector('#search');
const sorting = document.querySelector('#sort');
function filterCatalog() {
    const query = search.value.toLowerCase().trim();
    for (const card of cards) {
        const scent = card.dataset;
        const matchesText = [scent.name, scent.notes, scent.family].join(' ').toLowerCase().includes(query);
        card.hidden = !matchesText || (familyFilter !== '' && scent.family !== familyFilter);
    }
    const sorted = [...displayOrder];
    if (sorting.value !== 'catalog') {
        const direction = sorting.value === 'low' ? 1 : -1;
        sorted.sort((a,b) => direction * (Number(a.dataset.price) - Number(b.dataset.price)));
    }
    document.querySelector('.cards').append(...sorted);
    document.querySelector('#empty').hidden = cards.some(card => !card.hidden);
}
filterCatalog();
search.oninput = filterCatalog;
sorting.onchange = filterCatalog;
for (const button of document.querySelectorAll('[data-filter]')) {
    button.onclick = () => {
        familyFilter = button.dataset.filter;
        for (const item of document.querySelectorAll('[data-filter]')) item.setAttribute('aria-pressed', item === button);
        filterCatalog();
    };
}
const product = document.querySelector('#product');
const productAdd = document.querySelector('#product-add');
for (const card of cards) {
    card.querySelector('[data-action=detail]').onclick = () => {
        const scent = card.dataset;
        document.querySelector('#product-name').textContent = scent.name;
        document.querySelector('#product-family').textContent = scent.family + ' · пробник 2 мл';
        document.querySelector('#product-photo').src = card.querySelector('img').src;
        document.querySelector('#product-price').textContent = scent.price + ' ₽';
        const notes = document.querySelector('#pyramid');
        notes.textContent = '';
        ['Верхняя нота','Нота сердца','Базовая нота'].forEach((level,i) => {
            notes.append(element('dt',level),element('dd',scent.notes.split(',')[i] || 'Не указана'));
        });
        productAdd.textContent = tray.includes(scent.name) ? 'Убрать из набора' : 'Добавить в набор';
        productAdd.onclick = () => {
            tray = toggle(tray,scent.name,3);
            save(); draw(); product.close();
        };
        product.showModal();
    };
}
document.querySelector('#close-product').onclick = () => product.close();
const presets = [
    {title:'Лес после дождя',names:['Кедр','Ветивер','Бергамот']},
    {title:'Цветочный этюд',names:['Ирис','Пион','Мандарин']}
];
const edits = document.querySelector('#presets');
for (const preset of presets) {
    if (!preset.names.every(name => catalog.has(name))) continue;
    const item = element('div','');
    item.className = 'edit';
    const price = preset.names.reduce((total,name) => total + Number(catalog.get(name).price),0);
    const button = element('button','Выбрать набор · ' + price + ' ₽');
    button.onclick = () => { tray = [...preset.names]; save(); draw(); location.hash = 'tray'; };
    item.append(element('small','3 × 2 мл'),element('h3',preset.title),element('p',preset.names.join(' · ')),button);
    edits.append(item);
}
if (!edits.children.length) document.querySelector('#edits').hidden = true;
const useMatch = document.querySelector('#use-match');
if (useMatch) useMatch.onclick = () => {
    tray = [...document.querySelectorAll('[data-match]')].map(node => node.dataset.match);
    save(); draw(); location.hash = 'tray';
};
draw();

const atlasDrawer = document.querySelector('#atlas-drawer');
const atlasFrame = atlasDrawer.querySelector('iframe');
for (const link of document.querySelectorAll('a[data-atlas]')) {
    link.addEventListener('click', event => {
        if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
        event.preventDefault();
        atlasFrame.src = '/atlas-panel' + new URL(link.href).search;
        atlasDrawer.showModal();
    });
}
document.querySelector('#close-atlas').addEventListener('click', () => atlasDrawer.close());
atlasDrawer.addEventListener('click', event => {
    if (event.target === atlasDrawer && event.clientX >= atlasDrawer.getBoundingClientRect().right) atlasDrawer.close();
});

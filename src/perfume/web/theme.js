(() => {
    const key = 'essens.theme';
    function readTheme() {
        try { return localStorage.getItem(key); }
        catch { return document.documentElement.dataset.theme; }
    }
    function apply(value) {
        const light = value === 'light';
        document.documentElement.dataset.theme = light ? 'light' : 'dark';
        for (const button of document.querySelectorAll('.theme-toggle')) {
            button.setAttribute('aria-pressed', String(light));
            button.textContent = light ? '☾ Тёмная тема' : '☼ Светлая тема';
        }
    }
    apply(readTheme());
    document.addEventListener('DOMContentLoaded', () => apply(readTheme()));
    document.addEventListener('click', event => {
        if (!event.target.closest('.theme-toggle')) return;
        const next = document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark';
        apply(next);
        try { localStorage.setItem(key, next); } catch { /* Available for this page only. */ }
    });
    window.addEventListener('storage', event => {
        if (event.key === key || event.key === null) apply(readTheme());
    });
    window.addEventListener('pageshow', () => apply(readTheme()));
})();

(function () {
    function initAnimations() {
        const reduced = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

        // 1. Stagger table rows & timeline/notification items
        const rows = document.querySelectorAll('table tbody tr, .list-group-item');
        rows.forEach((row, idx) => {
            if (!reduced) {
                row.classList.add('row-animate');
                row.style.animationDelay = Math.min(idx * 55, 550) + 'ms';
            }
        });

        // 2. Smooth KPI number count-up (handles integers, decimals, %, h, / 5)
        if (!reduced) {
            document.querySelectorAll('.kpi-card .h3').forEach((el) => {
                const raw = el.textContent.trim();
                const match = raw.match(/^(\d+(?:\.\d+)?)(.*)$/);
                if (!match) return;

                const target = parseFloat(match[1]);
                const suffix = match[2] || '';
                const decimals = match[1].includes('.') ? match[1].split('.')[1].length : 0;
                if (isNaN(target) || target <= 0) return;

                const duration = 650;
                const startTime = performance.now();

                function step(now) {
                    const progress = Math.min((now - startTime) / duration, 1);
                    const eased = 1 - Math.pow(1 - progress, 3);
                    const current = target * eased;
                    el.textContent = (decimals > 0 ? current.toFixed(decimals) : Math.round(current)) + suffix;
                    if (progress < 1) {
                        requestAnimationFrame(step);
                    } else {
                        el.textContent = raw;
                    }
                }
                requestAnimationFrame(step);
            });
        }

        // 3. Highlight active navbar link
        const currentPath = window.location.pathname;
        document.querySelectorAll('.navbar .nav-link').forEach((link) => {
            const href = link.getAttribute('href');
            if (href && currentPath.endsWith(href.replace(/^.*\/HelpDeskPro/, ''))) {
                link.classList.remove('text-white-50');
                link.classList.add('text-white', 'fw-semibold');
            }
        });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initAnimations);
    } else {
        initAnimations();
    }
})();
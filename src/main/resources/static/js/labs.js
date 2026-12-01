// The lab showcase on the start page: a button calls the live endpoint and the answer is shown
// under the lab, with the HTTP status and the time it took (the time matters for lab 13).
(function () {
    function outFor(el) {
        const lab = el.closest('.lab');
        let out = lab.querySelector('.lab-out');
        if (!out) {
            out = document.createElement('pre');
            out.className = 'lab-out';
            lab.append(out);
        }
        return out;
    }

    function show(out, title, status, ms, body) {
        let text = body;
        try { text = JSON.stringify(JSON.parse(body), null, 2); } catch (e) { /* not JSON */ }
        out.textContent = title + '\nHTTP ' + status + ' in ' + ms + ' ms\n\n' + (text || '(empty body)');
        out.hidden = false;
    }

    async function call(out, title, url, options) {
        out.hidden = false;
        out.textContent = title + '\n...';
        const t0 = performance.now();
        try {
            const r = await fetch(url, Object.assign({ credentials: 'same-origin', redirect: 'manual' }, options));
            const ms = Math.round(performance.now() - t0);
            if (r.type === 'opaqueredirect') {
                show(out, title, '302', ms, 'Not signed in: log in as user / user123 or admin / admin123 first.');
                return;
            }
            const body = await r.text();
            let note = '';
            const bearer = options && options.headers && options.headers.Authorization;
            if (r.status === 403 && !bearer) note = 'Forbidden for this user (try admin / admin123).\n\n';
            if (r.status === 401 && bearer) note = 'The token was rejected: ' + (r.headers.get('WWW-Authenticate') || '') + '\n\n';
            if (r.status === 403 && bearer) note = 'The token is valid, but access is denied: ' + (r.headers.get('WWW-Authenticate') || 'RBAC or ABAC rule') + '\n\n';
            show(out, title, r.status, ms, note + body);
        } catch (e) {
            show(out, title, 'error', Math.round(performance.now() - t0), String(e));
        }
    }

    async function csrfHeaders() {
        const r = await fetch('/api/csrf', { credentials: 'same-origin', redirect: 'manual' });
        if (!r.ok) return {};
        const t = await r.json();
        return { [t.headerName]: t.token };
    }

    document.addEventListener('click', async function (ev) {
        const el = ev.target.closest('.lab-links a, .lab-links button');
        if (!el) return;
        const href = el.getAttribute('href') || '';

        if (el.dataset.token) {                       // lab 11: get a training token, then call the API with it
            ev.preventDefault();
            const out = outFor(el);
            const kind = el.dataset.token;
            const tr = await fetch('/lab11/token?kind=' + encodeURIComponent(kind));
            const token = (await tr.text()).trim();
            await call(out, 'GET /api/invoices/' + el.dataset.invoice + ' with a "' + kind + '" token',
                '/api/invoices/' + el.dataset.invoice, { headers: { Authorization: 'Bearer ' + token } });
            return;
        }
        if (el.dataset.post) {                        // POST with the CSRF token of the session
            ev.preventDefault();
            const out = outFor(el);
            out.hidden = false;
            out.textContent = 'POST ' + el.dataset.post + '\n...';
            await call(out, 'POST ' + el.dataset.post, el.dataset.post, { method: 'POST', headers: await csrfHeaders() });
            return;
        }
        if (el.dataset.show) {                        // results of a separate project, kept in the page
            ev.preventDefault();
            const out = outFor(el);
            out.textContent = document.getElementById(el.dataset.show).content.textContent.trim();
            out.hidden = false;
            return;
        }
        if (href.startsWith('/api/') || href.startsWith('/actuator/')) {
            ev.preventDefault();
            await call(outFor(el), 'GET ' + href, href);
        }
    });
})();

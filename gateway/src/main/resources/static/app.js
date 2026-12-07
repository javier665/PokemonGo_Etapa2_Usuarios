
const API = 'http://localhost:8080';

let token = localStorage.getItem('pokemonToken');
let role = localStorage.getItem('pokemonRole');
let items = [];
let users = [];

const el = id => document.getElementById(id);

if (token && !['ADMIN', 'ENTRENADOR'].includes(role)) {
    token = null;
    role = null;
    localStorage.removeItem('pokemonToken');
    localStorage.removeItem('pokemonRole');
}

function isAdmin() {
    return !!token && role === 'ADMIN';
}

function page(p) {
    if (p === 'usuarios' && !isAdmin()) {
        p = token ? 'home' : 'login';
    }

    if (p === 'usuarios') loadUsers();

    ['home', 'pokemons', 'login', 'usuarios'].forEach(
        x => el(x).classList.add('hide')
    );

    el(p).classList.remove('hide');

    el('title').textContent =
        p === 'usuarios' ? 'Usuarios' :
            p === 'home' ? 'Inicio' :
                p === 'pokemons' ? 'Pokémon' : 'Acceso';
}

function headers() {
    return {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: 'Bearer ' + token } : {})
    };
}

function start() {
    el('usersNav').classList.toggle('hide', !isAdmin());
    el('usersNav').style.display = isAdmin() ? '' : 'none';

    el('badge').textContent =
        isAdmin() ? 'Administrador' :
            token && role === 'ENTRENADOR' ? 'Entrenador' :
                'Visitante';

    el('logout').classList.toggle('hide', !token);
    el('new').classList.toggle('hide', !isAdmin());
    el('new').style.display = isAdmin() ? '' : 'none';

    page(token ? 'home' : 'login');
    draw();
    load();
}

el('loginBtn').onclick = async () => {
    try {
        let r = await fetch(API + '/api/acceso', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                username: el('user').value,
                password: el('pass').value
            })
        });

        if (!r.ok) {
            throw Error('Usuario o contraseña incorrectos');
        }

        let d = await r.json();

        if (!d.token || !['ADMIN', 'ENTRENADOR'].includes(d.role)) {
            throw Error('Respuesta de autenticación inválida');
        }

        token = d.token;
        role = d.role;

        localStorage.setItem('pokemonToken', token);
        localStorage.setItem('pokemonRole', role);

        el('loginError').textContent = '';
        el('pass').value = '';

        start();

    } catch (e) {
        el('loginError').textContent = e.message;
    }
};

el('logout').onclick = () => {
    token = null;
    role = null;
    users = [];

    localStorage.removeItem('pokemonToken');
    localStorage.removeItem('pokemonRole');

    el('usersCards').innerHTML = '';
    start();
};

document.querySelectorAll('[data-page]').forEach(b => {
    b.onclick = () => page(b.dataset.page);
});

async function load() {
    try {
        let r = await fetch(API + '/api/coleccion');

        if (!r.ok) throw Error('API HTTP ' + r.status);

        items = await r.json();
        el('total').textContent = items.length;
        draw();

    } catch (e) {
        el('cards').textContent =
            'No se conecta el backend. ' + e.message;
    }
}

function emoji(t = '') {
    t = (t || '').toLowerCase();

    return t.includes('agua') ? '💧' :
        t.includes('fuego') ? '🔥' :
            t.includes('planta') ? '🌿' :
                t.includes('eléctr') ? '⚡' : '🎮';
}

function safe(s = '') {
    return String(s).replace(/[&<>"']/g, c => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    }[c]));
}

function draw() {
    let q = el('search').value.toLowerCase();

    el('cards').innerHTML = items
        .filter(x =>
            (x.nombre + (x.tipo || ''))
                .toLowerCase().includes(q)
        )
        .map(x => `
            <article class="poke">

                <div class="emoji">${emoji(x.tipo)}</div>

                <span class="tag">
                    ${safe(x.tipo || 'Sin tipo')}
                </span>

                <h3>${safe(x.nombre)}</h3>

                <div class="statgrid">
                    <span>HP ${x.hp ?? '—'}</span>
                    <span>Ataque ${x.ataque ?? '—'}</span>
                    <span>Defensa ${x.defensa ?? '—'}</span>
                    <span>Velocidad ${x.velocidad ?? '—'}</span>
                </div>

                ${isAdmin() ? `
                    <div class="btns">

                        <button onclick="editP(${x.id})"
                            style="background:#e9edfa;color:#445">
                            Editar
                        </button>

                        <button onclick="deleteP(${x.id})">
                            Borrar
                        </button>

                    </div>
                ` : ''}

            </article>
        `).join('');
}

el('search').oninput = draw;

function reset() {
    if (!isAdmin()) return;

    el('id').value = '';

    ['name', 'type', 'hp', 'atk', 'def', 'speed']
        .forEach(i => el(i).value = '');

    el('modalTitle').textContent = 'Nuevo Pokémon';
    el('formError').textContent = '';
    el('modal').showModal();
}

el('new').onclick = reset;
el('cancel').onclick = () => el('modal').close();

window.editP = id => {
    if (!isAdmin()) return;

    let p = items.find(x => x.id === id);

    if (!p) return;

    el('id').value = id;
    el('name').value = p.nombre;
    el('type').value = p.tipo || '';
    el('hp').value = p.hp ?? '';
    el('atk').value = p.ataque ?? '';
    el('def').value = p.defensa ?? '';
    el('speed').value = p.velocidad ?? '';

    el('modalTitle').textContent = 'Editar Pokémon';
    el('formError').textContent = '';
    el('modal').showModal();
};

window.deleteP = async id => {
    if (!isAdmin()) return;

    if (!confirm('¿Eliminar este Pokémon?')) return;

    try {
        let r = await fetch(API + '/api/coleccion/' + id, {
            method: 'DELETE',
            headers: headers()
        });

        if (!r.ok) {
            throw Error('No autorizado o error de servidor');
        }

        await load();

    } catch (e) {
        alert(e.message);
    }
};

el('form').onsubmit = async e => {
    e.preventDefault();

    if (!isAdmin()) return;

    let id = el('id').value;

    let payload = {
        nombre: el('name').value.trim(),
        tipo: el('type').value || null,
        hp: val('hp'),
        ataque: val('atk'),
        defensa: val('def'),
        velocidad: val('speed')
    };

    try {
        let r = await fetch(
            API + (id
                ? '/api/coleccion/' + id
                : '/api/coleccion'),
            {
                method: id ? 'PUT' : 'POST',
                headers: headers(),
                body: JSON.stringify(payload)
            }
        );

        if (!r.ok) {
            throw Error('No se guardó. Revisa permisos y datos.');
        }

        el('modal').close();
        await load();

    } catch (err) {
        el('formError').textContent = err.message;
    }
};

function val(i) {
    return el(i).value === ''
        ? null
        : Number(el(i).value);
}

async function userRequest(path = '', method = 'GET', data) {

    if (!isAdmin()) {
        throw Error('No tienes permisos de administrador');
    }

    const r = await fetch(API + '/api/cuentas' + path, {
        method,
        headers: headers(),
        ...(data ? { body: JSON.stringify(data) } : {})
    });

    if (!r.ok) {
        throw Error('Error HTTP ' + r.status +
            ' (revisa datos, permisos o servicio)');
    }

    return r.status === 204 ? null : r.json();
}

async function loadUsers() {
    if (!isAdmin()) return;

    el('usersError').textContent = '';

    try {
        users = await userRequest();

        if (!isAdmin()) return;

        el('usersCards').innerHTML = users.map(u => `
            <article class="poke">

                <h3>${safe(u.nombre)}</h3>

                <p>${safe(u.username)}</p>

                <span class="tag">${safe(u.rol)}</span>

                <div class="btns">

                    <button onclick="openUser(${u.id})">
                        Editar
                    </button>

                    <button onclick="removeUser(${u.id})">
                        Borrar
                    </button>

                </div>

            </article>
        `).join('') || 'No hay usuarios registrados.';

    } catch (e) {
        el('usersCards').textContent = '';
        el('usersError').textContent = e.message;
    }
}

function openUser(id) {
    if (!isAdmin()) return;

    const u = users.find(x => x.id === id);

    el('uid').value = u?.id || '';
    el('uname').value = u?.username || '';
    el('ufull').value = u?.nombre || '';
    el('urole').value = u?.rol || 'ENTRENADOR';
    el('upass').value = '';
    el('upass').required = !u;

    el('userTitle').textContent =
        u ? 'Editar usuario' : 'Nuevo usuario';

    el('userError').textContent = '';
    el('userModal').showModal();
}

el('newUser').onclick = () => openUser();

el('userCancel').onclick = () => {
    el('userModal').close();
};

el('userForm').onsubmit = async e => {
    e.preventDefault();

    if (!isAdmin()) return;

    let id = el('uid').value;

    try {
        await userRequest(
            id ? '/' + id : '',
            id ? 'PUT' : 'POST',
            {
                username: el('uname').value,
                nombre: el('ufull').value,
                rol: el('urole').value,
                password: el('upass').value
            }
        );

        el('userModal').close();
        await loadUsers();

    } catch (e) {
        el('userError').textContent = e.message;
    }
};

async function removeUser(id) {
    if (!isAdmin()) return;

    if (!confirm('¿Eliminar este usuario?')) return;

    try {
        await userRequest('/' + id, 'DELETE');
        await loadUsers();

    } catch (e) {
        el('usersError').textContent = e.message;
    }
}

start();

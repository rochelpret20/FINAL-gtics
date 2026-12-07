'use strict';
const filtro = document.querySelector('#filtro');
const lista = document.querySelector('#posts');
const estado = document.querySelector('#estado');

function texto(etiqueta, contenido) {
    const elemento = document.createElement(etiqueta);
    elemento.textContent = contenido;
    return elemento;
}

filtro.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    const boton = filtro.querySelector('button');
    boton.disabled = true;
    estado.textContent = 'Buscando…';
    try {
        const url = new URL(filtro.dataset.url, location.origin);
        url.searchParams.set('titulo', filtro.elements.titulo.value);
        const respuesta = await fetch(url, {headers: {Accept: 'application/json'}});
        if (respuesta.status === 401) throw new Error('La sesión venció. Vuelve a iniciar sesión.');
        if (!respuesta.ok) throw new Error('Error HTTP ' + respuesta.status);
        const {data} = await respuesta.json();
        lista.replaceChildren(...data.map((post) => {
            const tarjeta = document.createElement('li');
            tarjeta.append(texto('h2', post.titulo), texto('p', post.mensaje),
                texto('small', [post.codigo, post.categoria, post.autor].join(' · ')));
            return tarjeta;
        }));
        estado.textContent = data.length ? data.length + ' resultado(s)' : 'Sin resultados';
    } catch (error) {
        estado.textContent = error.message;
    } finally {
        boton.disabled = false;
    }
});

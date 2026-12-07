'use strict';
const BASE = '/api/partidas';
const inicio = document.querySelector('#inicio');
const tablero = document.querySelector('#tablero');
const estado = document.querySelector('#estado');
const contador = document.querySelector('#contador');
const historial = document.querySelector('#historial');
let partida = null;
let ocupado = false;

async function pedir(url, cuerpo) {
    const respuesta = await fetch(url, cuerpo === undefined ? {} : {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(cuerpo)
    });
    if (!respuesta.ok) {
        const error = await respuesta.json().catch(() => ({}));
        throw Object.assign(new Error(error.msg || 'Error HTTP ' + respuesta.status),
            {status: respuesta.status});
    }
    return respuesta.json();
}

function dibujar() {
    tablero.replaceChildren();
    if (!partida) return;
    const n = partida.lado;
    tablero.style.setProperty('--lado', n);
    contador.textContent = 'Movimientos: ' + partida.movimientos;
    for (const [indice, ficha] of partida.tablero.entries()) {
        if (ficha === 0) {
            const vacio = document.createElement('span');
            vacio.className = 'vacio';
            vacio.setAttribute('aria-label', 'Espacio vacío');
            tablero.append(vacio);
            continue;
        }
        const pieza = document.createElement('button');
        const numero = document.createElement('span');
        numero.textContent = ficha;
        pieza.append(numero);
        pieza.type = 'button';
        pieza.className = 'ficha';
        pieza.dataset.indice = indice;
        pieza.disabled = ocupado || partida.resuelta;
        pieza.setAttribute('aria-label', 'Mover ficha ' + ficha);
        const fila = Math.floor((ficha - 1) / n);
        const columna = (ficha - 1) % n;
        pieza.style.backgroundSize = (100 * n) + '% ' + (100 * n) + '%';
        pieza.style.backgroundPosition = (100 * columna / (n - 1)) + '% ' + (100 * fila / (n - 1)) + '%';
        tablero.append(pieza);
    }
}

async function actualizarHistorial() {
    const eventos = await pedir(BASE + '/' + partida.id + '/historial');
    const filas = eventos.slice(-5).reverse().map((item) => {
        const fila = document.createElement('li');
        fila.textContent = 'Jugada ' + item.numero + ': casilla ' + (item.origen + 1) + ' → ' + (item.destino + 1);
        return fila;
    });
    historial.replaceChildren(...filas);
}

async function bloquear(accion) {
    if (ocupado) return;
    ocupado = true;
    inicio.querySelector('button').disabled = true;
    dibujar();
    try {
        await accion();
    } catch (error) {
        estado.textContent = error.message;
    } finally {
        ocupado = false;
        inicio.querySelector('button').disabled = false;
        dibujar();
    }
}

function estadoNormal() {
    return partida.resuelta ? '¡Rompecabezas resuelto!' : 'Selecciona una ficha junto al espacio vacío.';
}

inicio.addEventListener('submit', (e) => {
    e.preventDefault();
    bloquear(async () => {
        partida = await pedir(BASE, {lado: Number(inicio.elements.lado.value)});
        sessionStorage.setItem('gticsPuzzleId', partida.id);
        historial.replaceChildren();
        estado.textContent = estadoNormal();
    });
});

tablero.addEventListener('click', (e) => {
    const ficha = e.target.closest('button[data-indice]');
    if (!ficha || ocupado || !partida || partida.resuelta) return;
    bloquear(async () => {
        const ruta = BASE + '/' + partida.id;
        try {
            partida = await pedir(ruta + '/movimientos',
                {origen: Number(ficha.dataset.indice), version: partida.version});
        } catch (error) {
            if (error.status === 409) {
                partida = await pedir(ruta);
                await actualizarHistorial();
            }
            if (error.status === 404) {
                partida = null;
                sessionStorage.removeItem('gticsPuzzleId');
                historial.replaceChildren();
                contador.textContent = 'Movimientos: 0';
                throw new Error('La sesión anterior venció. Inicia una nueva partida.');
            }
            throw error;
        }
        await actualizarHistorial();
        estado.textContent = estadoNormal();
    });
});

const anterior = sessionStorage.getItem('gticsPuzzleId');
if (anterior) {
    bloquear(async () => {
        try {
            partida = await pedir(BASE + '/' + encodeURIComponent(anterior));
            inicio.elements.lado.value = partida.lado;
            await actualizarHistorial();
            estado.textContent = estadoNormal();
        } catch (error) {
            if (error.status === 404) {
                sessionStorage.removeItem('gticsPuzzleId');
                estado.textContent = 'La sesión anterior venció. Inicia una nueva partida.';
                return;
            }
            throw error;
        }
    });
}

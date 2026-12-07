'use strict';
$(() => {
    const base = '/panel/incidencias';
    const tecnico = $('main').data('tecnico') === true;
    const siguiente = {ABIERTA: 'EN_ATENCION', EN_ATENCION: 'RESUELTA'};
    const etiqueta = {ABIERTA: 'Abierta', EN_ATENCION: 'En atención', RESUELTA: 'Resuelta'};
    const token = $('meta[name="csrf"]').attr('content');
    const header = $('meta[name="csrf-header"]').attr('content');
    let consulta;
    let consultaHistorial;

    function mensaje(texto) { $('#mensaje').text(texto); }

    function fallo(xhr, motivo) {
        if (motivo === 'abort') return;
        mensaje(xhr.status === 401 ? 'Inicia sesión de nuevo.'
            : xhr.responseJSON?.msg || 'Error HTTP ' + xhr.status);
    }

    function escribir(url, method, datos) {
        return $.ajax({url, method, contentType: 'application/json', dataType: 'json',
            data: JSON.stringify(datos), headers: {[header]: token}});
    }

    function cargar() {
        if (consulta) consulta.abort();
        consulta = $.ajax({url: base, dataType: 'json', data: {estado: $('#filtro').val()}})
            .done(registros => {
                const lista = $('#lista').empty();
                if (!registros.length) lista.append($('<li>').text('No hay incidencias en esta vista.'));
                for (const r of registros) {
                    const item = $('<li>').append(
                        $('<h3>').text(r.codigo + ' · ' + r.titulo),
                        $('<p>').text(r.descripcion),
                        $('<small>').text(etiqueta[r.estado] + ' · Reportado por ' + r.reportadoPor));
                    const botones = $('<div>').addClass('barra');
                    botones.append($('<button>').addClass('secundario ver').text('Ver historial').val(r.codigo));
                    if (tecnico && siguiente[r.estado]) {
                        botones.append($('<button>').addClass('avanzar')
                            .text('Pasar a ' + etiqueta[siguiente[r.estado]])
                            .data({codigo: r.codigo, estado: siguiente[r.estado], version: r.version}));
                    }
                    item.append(botones);
                    lista.append(item);
                }
            }).fail(fallo);
    }

    function historial(codigo) {
        if (consultaHistorial) consultaHistorial.abort();
        const ruta = base + '/' + encodeURIComponent(codigo);
        consultaHistorial = $.ajax({url: ruta + '/historial', dataType: 'json'}).done(eventos => {
            $('#historial-titulo').text('Historial de ' + codigo);
            $('#historial').empty();
            for (const evento of eventos) {
                $('#historial').append($('<li>').text(evento.accion + ' · ' + etiqueta[evento.estado] + ' · ' + evento.actor));
            }
        }).fail(fallo);
    }

    $('#alta').on('submit', function (e) {
        e.preventDefault();
        const formulario = this;
        const boton = $(this).find('button').prop('disabled', true);
        const datos = Object.fromEntries(new FormData(formulario));
        escribir(base, 'POST', datos).done(creada => {
            formulario.reset();
            $('#filtro').val('');
            mensaje('Incidencia registrada: ' + creada.codigo);
            cargar();
            historial(creada.codigo);
        }).fail(fallo).always(() => boton.prop('disabled', false));
    });
    $('#filtro').on('change', cargar);
    $('#lista').on('click', '.ver', function () { historial($(this).val()); });
    $('#lista').on('click', '.avanzar', function () {
        const boton = $(this).prop('disabled', true);
        const {codigo, estado, version} = boton.data();
        escribir(base + '/' + encodeURIComponent(codigo) + '/estado', 'PATCH', {estado, version})
            .done(() => {
                mensaje('Estado actualizado');
                cargar();
                historial(codigo);
            }).fail((xhr, motivo) => {
                fallo(xhr, motivo);
                if (xhr.status === 409) cargar();
            }).always(() => boton.prop('disabled', false));
    });
    cargar();
});

'use strict';
$(() => {
    const almacen = $('main').data('almacen') === true;
    let carga;
    let devolviendo = false;
    const campos = ['codigo', 'responsable', 'equipo', 'cantidad', 'estado'];

    function avisar(error) {
        $('#estado').text(error.status === 401 ? 'Inicia sesión nuevamente.'
            : error.responseJSON?.msg || 'Error HTTP ' + error.status);
    }

    function cargar() {
        if (carga) carga.abort();
        carga = $.ajax({url: '/api/prestamos', data: {estado: $('#filtro').val()}, dataType: 'json'})
            .done(({data}) => {
                $('#filas').empty();
                for (const p of data) {
                    const fila = $('<tr>');
                    for (const k of campos) fila.append($('<td>').text(p[k]));
                    if (almacen) {
                        const accion = $('<td>');
                        if (p.estado === 'ACTIVO') {
                            accion.append($('<button>').text('Devolver').attr('data-codigo', p.codigo));
                        }
                        fila.append(accion);
                    }
                    $('#filas').append(fila);
                }
                $('#estado').text(data.length ? '' : 'No hay préstamos para este estado.');
            })
            .fail((error, causa) => { if (causa !== 'abort') avisar(error); });
    }

    function inventario() {
        $.ajax({url: '/api/equipos', dataType: 'json'})
            .done(({data}) => {
                $('#inventario').empty();
                for (const e of data) {
                    $('#inventario').append($('<li>').text(e.nombre + ': ' + e.disponibles));
                }
            }).fail(avisar);
    }

    $('#filtro').on('change', cargar);
    $('#filas').on('click', 'button[data-codigo]', function () {
        if (devolviendo) return;
        devolviendo = true;
        const boton = $(this).prop('disabled', true);
        const header = $('meta[name="csrf-header"]').attr('content');
        $.ajax({url: '/api/prestamos/' + encodeURIComponent(boton.attr('data-codigo')) + '/devolucion',
            method: 'POST', dataType: 'json', headers: {[header]: $('meta[name="csrf"]').attr('content')}})
            .done(() => { cargar(); inventario(); })
            .fail(avisar)
            .always(() => {
                devolviendo = false;
                boton.prop('disabled', false);
            });
    });
    inventario();
});

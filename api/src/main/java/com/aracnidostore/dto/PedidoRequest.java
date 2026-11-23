package com.aracnidostore.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

/**
 * JSON que entra al crear un pedido (igual al ejemplo de la consigna):
 *
 *   { "itemsPedido": [ { "productoId": 10, "cantidad": 2 } ] }
 *
 * usuarioId es opcional: el pedido es del usuario del token. Solo un ADMIN
 * puede indicar otro usuarioId.
 *
 * @Valid sobre la lista hace que también se validen los ítems uno por uno.
 */
public record PedidoRequest(
        Long usuarioId,

        @NotEmpty(message = "El pedido debe tener al menos un producto")
        @Valid
        List<ItemPedidoRequest> itemsPedido
) {
}

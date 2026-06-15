# language: es
Característica: Procesamiento de Órdenes de Compra (Orders)
  Como cliente registrado del sistema
  Quiero poder realizar órdenes de compra de libros
  Para adquirir los productos del catálogo

  Escenario: Crear una orden de compra válida
    Dado que existe un libro en el catálogo con stock disponible
    Y tengo los datos para crear una orden para el usuario 3003
    Cuando envío una solicitud POST para registrar la orden de compra
    Entonces la orden se registra exitosamente con código 201
    Y la respuesta indica éxito y contiene el ID de la orden

  Escenario: Consultar una orden de compra existente
    Dado que he registrado una orden de compra válida
    Cuando consulto la orden de compra por su ID
    Entonces el servicio responde con código 200
    Y la respuesta contiene los detalles correctos de la orden

  Escenario: Intentar cancelar una orden de compra (Operación no permitida)
    Dado que he registrado una orden de compra válida
    Cuando intento cancelar la orden por su ID enviando una solicitud DELETE
    Entonces el servicio rechaza la solicitud retornando código 405 o 404

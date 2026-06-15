# language: es
Característica: Gestión del Catálogo de Libros (Catalogue)
  Como administrador del sistema
  Quiero poder gestionar los libros del catálogo
  Para mantener actualizado el inventario de la tienda

  Escenario: Crear un nuevo libro en el catálogo
    Dado que tengo los datos de un nuevo libro
      | title           | Rayuela               |
      | author          | Julio Cortazar        |
      | publicationDate | 1963-06-28           |
      | isbn            | 9788420471839        |
      | category        | Novela               |
      | visibility      | true                 |
      | unitPrice       | 22.50                |
      | stock           | 50                   |
      | rating          | 4.7                  |
    Cuando envío una solicitud POST para crear el libro
    Entonces el libro se crea exitosamente con código 200
    Y la respuesta contiene un ID de libro válido

  Escenario: Buscar un libro creado en el catálogo por ID
    Dado que he creado un libro en el catálogo
    Cuando consulto el libro por su ID
    Entonces el catálogo responde con código 200
    Y los detalles del libro coinciden con los datos originales

  Escenario: Actualizar la información de un libro
    Dado que he creado un libro en el catálogo
    Cuando envío una solicitud PUT para actualizar el título a "Rayuela (Edición Conmemorativa)" y el stock a 80
    Entonces el libro se actualiza exitosamente con código 200
    Y al consultar el libro el stock es 80

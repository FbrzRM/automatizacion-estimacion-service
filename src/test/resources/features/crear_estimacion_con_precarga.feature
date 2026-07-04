# language: es
Característica: Crear estimación con precarga de datos de ejecutiva

  Como Ejecutiva de ventas
  Quiero que al crear una estimación los datos de ejecutiva se precarguen automáticamente
  Para no tener que ingresar esos datos manualmente en cada estimación

  Antecedentes:
    Dado que existe una ejecutiva con nombre "María García López", departamento "Ventas Norte" y oficina "Oficina Central Monterrey"
    Y que existe un cliente con id 10 y nombre "Empresa ABC S.A." con la ejecutiva asignada
    Y que existe un cliente con id 20 y nombre "Empresa XYZ S.A." sin ejecutiva asignada

  Escenario: Cliente con ejecutiva crea estimación con datos precargados
    Cuando se crea una estimación para el cliente con id 10
    Entonces la respuesta tiene código HTTP 201
    Y la estimación retornada tiene ejecutivaPrecargada igual a verdadero
    Y la estimación retornada contiene el nombre de ejecutiva "María García López"
    Y la estimación retornada contiene el departamento "Ventas Norte"
    Y la estimación retornada contiene la oficina "Oficina Central Monterrey"

  Escenario: Cliente sin ejecutiva crea estimación con campos vacíos
    Cuando se crea una estimación para el cliente con id 20
    Entonces la respuesta tiene código HTTP 201
    Y la estimación retornada tiene ejecutivaPrecargada igual a falso
    Y la estimación retornada tiene ejecutivaComercial nula
    Y la estimación retornada tiene departamento nulo
    Y la estimación retornada tiene oficina nula

  Escenario: Cliente inexistente al crear estimación devuelve 404
    Cuando se crea una estimación para el cliente con id 9999
    Entonces la respuesta tiene código HTTP 404

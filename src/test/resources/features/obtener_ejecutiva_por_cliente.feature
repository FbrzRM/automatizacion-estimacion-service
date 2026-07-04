# language: es
Característica: Obtener ejecutiva comercial por cliente

  Como Ejecutiva de ventas
  Quiero consultar los datos de ejecutiva asignada a un cliente
  Para precargar automáticamente los campos en la estimación

  Antecedentes:
    Dado que existe una ejecutiva con nombre "María García López", departamento "Ventas Norte" y oficina "Oficina Central Monterrey"
    Y que existe un cliente con id 10 y nombre "Empresa ABC S.A." con la ejecutiva asignada
    Y que existe un cliente con id 20 y nombre "Empresa XYZ S.A." sin ejecutiva asignada

  Escenario: Cliente con ejecutiva asignada devuelve datos completos
    Cuando se consultan los datos de ejecutiva del cliente con id 10
    Entonces la respuesta tiene código HTTP 200
    Y la respuesta contiene el nombre de ejecutiva "María García López"
    Y la respuesta contiene el departamento "Ventas Norte"
    Y la respuesta contiene la oficina "Oficina Central Monterrey"

  Escenario: Cliente sin ejecutiva asignada devuelve 204
    Cuando se consultan los datos de ejecutiva del cliente con id 20
    Entonces la respuesta tiene código HTTP 204

  Escenario: Cliente inexistente devuelve 404
    Cuando se consultan los datos de ejecutiva del cliente con id 9999
    Entonces la respuesta tiene código HTTP 404

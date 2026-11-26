"""
Escribir un programa que implemente una agenda. En la agenda se podrán guardar nombres y números de teléfono.
    El programa nos dará el siguiente menú:

    Añadir/modificar: Nos pide un nombre. Si el nombre se encuentra en la agenda,
        debe mostrar el teléfono y, opcionalmente, permitir modificarlo si no es correcto.
        Si el nombre no se encuentra, debe permitir ingresar el teléfono correspondiente.
    Buscar: Nos pide una cadena de caracteres, y nos muestras todos los contactos cuyos nombres comiencen por dicha cadena.
    Borrar: Nos pide un nombre y si existe nos preguntará si queremos borrarlo de la agenda.
    Listar: Nos muestra todos los contactos de la agenda.

Implementar el programa con un diccionario.
"""

agenda={"patata":"123456789"}

def menu():
    no_encontrado=True
    while(no_encontrado):
        try:
            OPCIONES=["1","2","3","4","5"]
            print("  AGENDA")
            print("\t1)Añadir/modificar")
            print("\t2)Buscar")
            print("\t3)Borrar")
            print("\t4)Listar")
            print("\t5)Salir")
            opcion=input("Elige una opcion: ")
            return OPCIONES.index(opcion)
        except:
            print("Introduce una opcion valida, opciones validas:",OPCIONES)


def agregar_modificar():
    nombre=input("Introduce un nombre: ")
    tlfn=agenda.get(nombre)
    if(tlfn!=None):
        print("Teléfono:",tlfn)
        correcto_str=input("¿Es correcto? Si/No: ")
        if(correcto_str.lower()=="no"):
            nuevo_tlfn=input("Introduce el nuevo teléfono: ")
            agenda[nombre]=nuevo_tlfn
            print("Teléfono guardado correctamente:")
            print(nombre,":",agenda[nombre])
    else:
        nuevo_str=input("No se encuentra el contacto en la agenda, ¿quieres añadirlo? Si/No: ")
        if(nuevo_str.lower()=="si"):
            nuevo_tlfn=input("Introduce el teléfono para el nuevo contacto: ")
            agenda[nombre]= nuevo_tlfn
            print("Contacto guardado correctamente:")
            print(nombre,":",agenda[nombre])

def buscar():
    busqueda=input("Introduce el nombre que quieres buscar en la agenda: ")
    resultados=[]
    for nombre in agenda.keys():
        if(nombre.lower().startswith(busqueda.lower())):
            resultados.append(nombre)
    if(len(resultados)==0):
        print("No se han encontrado nombres que coincidan")
    else:
        print("Los nombres que coinciden con", busqueda , "son:" , resultados)

def borrar():
    nombre_borrar=input("Introduce el nombre que quieres borrar de la agenda: ")
    if(nombre_borrar in agenda):
        respuesta=input("¿Seguro que quieres borrarlo? Si/No: ")
        if(respuesta.lower()=="si"):
            agenda.pop(nombre_borrar)
            print("contacto borrado")
    else:
        print("El contacto no está en la agenda")

def listar():
    for nombre in agenda.keys():
        print(nombre,"---",agenda[nombre])

def main():
    ejecucion=True
    while(ejecucion):
        funciones=[agregar_modificar,buscar,borrar,listar]
        opcion=menu()
        if(opcion!=4):
            funciones[opcion]() #profe me apetecía hacer un array de funciones, lo siento mucho
        else:
            ejecucion=False

main()
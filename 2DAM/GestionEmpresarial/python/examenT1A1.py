import random

capitales = {
    "Albania": "Tirana", "Alemania": "Berlín", "Austria": "Viena",
    "Bélgica": "Bruselas",
    "Bosnia y Herzegovina": "Sarajevo", "Bulgaria": "Sofía", "Croacia":
    "Zagreb",
    "Dinamarca": "Copenhague", "Eslovaquia": "Bratislava", "Eslovenia":
    "Liubliana",
    "España": "Madrid", "Estonia": "Tallín", "Finlandia": "Helsinki",
    "Francia": "París",
    "Grecia": "Atenas", "Hungría": "Budapest", "Irlanda": "Dublín",
    "Islandia": "Reikiavik",
    "Italia": "Roma", "Letonia": "Riga", "Lituania": "Vilna",
    "Luxemburgo": "Luxemburgo",
    "Malta": "La Valeta", "Moldavia": "Chisinau", "Montenegro":
    "Podgorica", "Noruega": "Oslo",
    "Países Bajos": "Ámsterdam", "Polonia": "Varsovia", "Portugal":
    "Lisboa", "Reino Unido": "Londres",
    "República Checa": "Praga", "Rumanía": "Bucarest", "Serbia":
    "Belgrado", "Suecia": "Estocolmo",
    "Suiza": "Berna", "Ucrania": "Kiev"
}
paises = {
    1: "Albania", 2: "Alemania", 3: "Austria", 4: "Bélgica",
    5: "Bosnia y Herzegovina", 6: "Bulgaria", 7: "Croacia",
    8: "Dinamarca", 9: "Eslovaquia", 10: "Eslovenia",
    11: "España", 12: "Estonia", 13: "Finlandia", 14: "Francia",
    15: "Grecia", 16: "Hungría", 17: "Irlanda", 18: "Islandia",
    19: "Italia", 20: "Letonia", 21: "Lituania", 22: "Luxemburgo",
    23: "Malta", 24: "Moldavia", 25: "Montenegro", 26: "Noruega",
    27: "Países Bajos", 28: "Polonia", 29: "Portugal", 30: "Reino Unido",
    31: "República Checa", 32: "Rumanía", 33: "Serbia", 34: "Suecia",
    35: "Suiza", 36: "Ucrania"
}

def genera_aleatorios():
    lista=[]
    while ( len (lista) < 10):
        n=random.randint(1,36)
        if n not in lista:
            lista.append(n)
    return lista

aciertos = 0
aleatorios = genera_aleatorios()
for n in aleatorios:
    pais=paises[n]
    capital=capitales[pais]
    respuesta = input("¿Cuál es la capital de " + pais + "?: ")
    if(respuesta.lower() == capital.lower()):
        aciertos += 1
        print("Respuesta correcta")
    else:
        aciertos -= 0.2
        print ("Respuesta incorrecta. la capital de", pais,"es", capital)

print(f"Tu nota final es un {aciertos}")
#Si tenemos una cadena con un nombre y apellidos, realizar un programa que muestre las iniciales en mayúsculas.


nombre=input("Introduce tu nombre: ")

print("Tus iniciales son: ",end="")
palabras=nombre.split()
for p in palabras:
    print(p[0].capitalize(),end=".")
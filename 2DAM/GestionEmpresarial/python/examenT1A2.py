n_propositos = int(input("Introduce el número de propositos: "))
prop=[]
tipos_validos =( "Salud", "Familia", "Trabajo", "Ocio")

for i in range(n_propositos):
    tipo = input("Tipo (Salud, Familia, Trabajo, Ocio): ")
    while tipo not in tipos_validos:
        print("Tipo no válido")
        tipo = input("Tipo (Salud, Familia, Trabajo, Ocio): ")
    descripcion = input("Descripción del propósito: ")
    prop.append({"tipo": tipo, "descripcion": descripcion})

print ("TUS PROPOSITOS DE ANO NUEVO")
for p in prop:
    print(p["tipo"], "Descripción:", p["descripcion"])

conteo_tipos = {"Salud": 0, "Familia": 0, "Trabajo": 0, "Ocio": 0}
for p in prop:
    conteo_tipos[p["tipo"]] = conteo_tipos[p["tipo"]] + 1

for tipo, cantidad in conteo_tipos.items():
    print("Tienes", cantidad, "propósitos de tipo", tipo)
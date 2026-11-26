"""
Queremos guardar la temperatura mínima y máxima de 5 días. Realiza un programa que de la siguiente información:

    - La temperatura media de cada día
    - Los días con menos temperatura
    - Se lee una temperatura por teclado y se muestran los días cuya temperatura
        máxima coincide con ella. si no existe ningún día se muestra un mensaje de información.

"""

t_minimas=[4,-2,3,9,13]
t_maximas=[15,13,15,20,25]
t_medias=[]
t_menor=t_minimas[0]
t_menor_i=0

t_introducida=int(input("Introduce una temperatura: "))
dias_coinciden=[]

for i in range(len(t_minimas)):
    t_medias.append((t_minimas[i]+t_maximas[i])/2)

    if(t_menor>t_minimas[i]):
        t_menor=t_minimas[i]
        t_menor_i=i

    if(t_introducida==t_maximas[i]):
        dias_coinciden.append(i)

print("Las temperaturas medias son:")
for m in t_medias:
    print(m,end="ºC ")
print()
print("El día con menos temperatura es el "+str(t_menor_i+1)+"º"+" con una temperatura de "+str(t_menor)+"ºC")
if(len(dias_coinciden)==0):
    print("No hay días que coincidan con la temperatura introducida")
elif(len(dias_coinciden)==1):
    print("El "+str(dias_coinciden[0]+1)+"º dia tiene una temperatura máxima de "+str(t_introducida)+"ºC")
else:
    print("Los dias que tienen una temperatura de",str(t_introducida)+"ºC son:")
    for i in dias_coinciden:
        print(i+1,end="º ")








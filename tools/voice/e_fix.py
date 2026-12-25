from fix import *
import parselmouth as pm
def track(x):
    F=pm.Sound(x,SR).to_formant_burg(maximum_formant=5500); f,t=pw.harvest(x,SR,120,500)
    return f,t,[[F.get_value_at_time(n,q) or 0 for n in(1,2,3)] for q in t]
x1=load(V+key('雪')+'.mp3')
b,_=sf.read('snd/b28.wav'); 
for name,x in (('雪',x1),('椰子的椰',b)):
    f,t,F=track(x); e=env(x)[::120]
    print(name,[(round(t[i],2),int(f[i]),*[int(z) for z in F[i][:2]]) for i in range(0,len(f),4) if f[i]>0 and e[min(i,len(e)-1)]>e.max()*.15])

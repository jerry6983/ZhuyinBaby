from sym import *
import os,subprocess,numpy as np,pyworld as pw
def load(p): return np.frombuffer(subprocess.check_output(['ffmpeg','-v','error','-i',p,'-f','f64le','-ac','1','-ar','24000','-']),'<f8').copy()
if __name__!="__main__": S=[]
for s,r,w,c,p in S:
    f1=V+key(r)+'.mp3'; f2=V+key(f'{r}，{w}的{c}')+'.mp3'; f3=V+key('換你唸唸看，'+r)+'.mp3'
    x=load(f1); f,t=pw.harvest(x,24000,120,500); f=pw.stonemask(x,f,t,24000)
    v=np.where(f>0)[0]; e=np.sqrt(np.convolve(x**2,np.ones(240)/240,'same'))[::120][:len(f)]
    v=[i for i in v if e[min(i,len(e)-1)]>e.max()*.12]
    q=[int(np.median(f[a])) for a in np.array_split(v,6)]
    print(s,r,f'{len(x)/24000:.2f}s voiced {t[v[0]]:.2f}-{t[v[-1]]:.2f}',q,'2nd:',os.path.exists(f2),f'{len(load(f2))/24000:.2f}' if os.path.exists(f2) else '', '3rd:',os.path.exists(f3))

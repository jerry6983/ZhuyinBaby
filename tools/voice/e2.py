from fix import *
from e_fix import track
x,_=sf.read('snd/b28.wav'); f,t=pw.harvest(x,SR,120,500); f=pw.stonemask(x,f,t,SR); sp=pw.cheaptrick(x,f,t,SR); ap=pw.d4c(x,f,t,SR)
N=124; src=156+3.5*(1-np.cos(np.linspace(0,2*np.pi,N)))/2; lo=src.astype(int); w=(src-lo)[:,None]
S2=np.exp(np.log(sp[lo])*(1-w)+np.log(sp[lo+1])*w); A2=ap[lo]*(1-w)+ap[lo+1]*w
tt=np.linspace(0,1,N); F2=np.interp(tt,[0,.12,.6,1],[284,293,295,286]); P=S2.sum(1); S2=S2/P[:,None]*P.mean()
g=np.interp(tt,[0,.06,.65,1],[.05,1,.95,.35]); pad=8
S2=np.vstack([S2[:1].repeat(pad,0),S2*(g[:,None]**2),S2[-1:].repeat(pad,0)*.001]); S2[:pad]*=1e-4
A2=np.vstack([A2[:1].repeat(pad,0),A2,A2[-1:].repeat(pad,0)]); F2=np.concatenate([np.zeros(pad),F2,np.zeros(pad)])
y=norm(trim(pw.synthesize(F2,S2,A2,SR),.02,.06,.01)); sf.write('snd/a28.wav',y,SR)
for k in (28,30):
    y,_=sf.read(f'snd/a{k}.wav'); f,t,F=track(y); print(S[k-1][0],len(y)/SR,[(round(float(t[i]),2),int(f[i]),*[int(z) for z in F[i][:2]]) for i in range(8,len(f),12) if f[i]>0])
for k in ():
    x,_=sf.read(f'snd/b{k}.wav'); e=env(x)[::240]; print(S[k-1][0],' '.join(f'{int(100*q/e.max())}' for q in e))

from sym import *
from f0 import load
import pyworld as pw, soundfile as sf, numpy as np, os, json
SR=24000; os.makedirs('snd',exist_ok=True)
def env(x,w=240): return np.sqrt(np.convolve(x**2,np.ones(w)/w,'same'))
def trim(x,pre=.03,post=.08,th=.02):
    e=env(x); i=np.where(e>e.max()*th)[0]; a=max(0,i[0]-int(pre*SR)); b=min(len(x),i[-1]+int(post*SR)); y=x[a:b].copy()
    n=int(.02*SR); y[:n]*=np.linspace(0,1,n)**2; m=int(.05*SR); y[-m:]*=np.linspace(1,0,m); return y
def norm(x,r=.12):
    e=env(x,1200); y=x*(r/np.sqrt(np.mean(x[e>e.max()*.3]**2))); return np.tanh(y*1.0/.95)*.95 if abs(y).max()>.95 else y
def solo(x,vow=.60):
    x=trim(x); f,t=pw.harvest(x,SR,120,500); f=pw.stonemask(x,f,t,SR); sp=pw.cheaptrick(x,f,t,SR); ap=pw.d4c(x,f,t,SR)
    e=env(x)[::120][:len(f)]; e=np.pad(e,(0,len(f)-len(e)),'edge')
    v=(f>150)&(f<420)&(e>e.max()*.15)
    # 最長的一段有聲
    best=(0,0);i=0
    while i<len(v):
        if v[i]:
            j=i
            while j<len(v) and v[j]: j+=1
            if j-i>best[1]-best[0]: best=(i,j)
            i=j
        else: i+=1
    a,b=best; n=b-a; on=min(8,n//5); N=int(vow/.005); mid=N-on
    # 時間軸：子音和起音保留，中間拉長
    src=np.concatenate([np.arange(0,a+on),np.linspace(a+on,b-1,mid),np.arange(b,len(f))])
    lo=np.floor(src).astype(int); hi=np.minimum(lo+1,len(f)-1); w=(src-lo)[:,None]
    S2=np.exp(np.log(sp[lo])*(1-w)+np.log(sp[hi])*w); A2=ap[lo]*(1-w)+ap[hi]*w
    tt=np.linspace(0,1,N); base=np.interp(tt,[0,.12,.6,1],[284,293,295,286])
    F2=np.zeros(len(src)); F2[a:a+N]=base
    # 母音尾巴自然變小聲
    g=np.ones(len(src)); g[a:a+N]=np.interp(tt,[0,.62,1],[1,.95,.42]); 
    P=S2.sum(1); ref=np.median(P[a+on:a+on+mid//2]); cur=np.sqrt(np.maximum(P[a+on:a+N],1e-12)/ref); g[a+on:a+N]/=np.clip(cur,.35,3)
    g[a+N:]*=np.interp(np.arange(len(src)-a-N),[0,20],[.42,.1])
    y=pw.synthesize(F2,S2*(g[:,None]**2),A2,SR)
    # 子音（無聲部分）用原音，接到合成的母音
    c=max(0,(a-1)*120); k=min(240,c)
    if c>480:
        y[:c-k]=x[:c-k]; r=np.linspace(0,1,k); y[c-k:c]=x[c-k:c]*(1-r)+y[c-k:c]*r
    return norm(trim(y,.02,.06,.01)), n*.005
def gaps(x,th=.03,mn=.07):
    e=env(x); q=e<e.max()*th; out=[];i=0
    while i<len(q):
        if q[i]:
            j=i
            while j<len(q) and q[j]: j+=1
            if (j-i)/SR>mn: out.append((i/SR,j/SR))
            i=j
        else: i+=1
    return out
if __name__=='__main__':
    for k,(s,r,w,c,p) in enumerate(S):
        y,n=solo(load(V+key(r)+'.mp3')); sf.write(f'snd/a{k+1:02d}.wav',y,SR)
        x=load(V+key(f'{r}，{w}的{c}')+'.mp3'); g=[(a,b) for a,b in gaps(x)]
        inner=[(a,b) for a,b in g if a>.3 and b<len(x)/SR-.4]; cut=max(inner,key=lambda q:q[1]-q[0]) if inner else None
        z=x[int((cut[1]-.02)*SR):] if cut else x; z=norm(trim(z)); sf.write(f'snd/b{k+1:02d}.wav',z,SR)
        print(s,f'原母音{n:.2f}s 新長度{len(y)/SR:.2f}s','停頓',[(round(a,2),round(b,2)) for a,b in inner],f'詞長{len(z)/SR:.2f}')

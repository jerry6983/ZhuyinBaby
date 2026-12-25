from fix import *
import subprocess
O='/home/claude/ZhuyinBaby/app/src/main/assets/voice/'; RAW='/home/claude/ZhuyinBaby/app/src/main/res/raw/'
def enc(y,p):
    sf.write('/tmp/t.wav',y,SR); subprocess.check_call(['ffmpeg','-v','error','-y','-i','/tmp/t.wav','-c:a','libvorbis','-q:a','5',p])
def orig(t,end=None): 
    x=load(V+key(t)+'.mp3'); x=x if end is None else x[:int(end*SR)]; return norm(trim(x))
for k in range(37):
    for c in 'ab': enc(sf.read(f'snd/{c}{k+1:02d}.wav')[0],O+f'{c}{k+1:02d}.ogg')
for n,t,e in [('listen','仔細聽，是哪一個符號？',None),('again1','再想想看喔！',None),('again2','差一點點，再試一次！',None),('good1','答對了！好棒！',None),('good2','太厲害了！',None),('good3','哇，答得真好！',None),('good4','你好聰明喔！',None),('good5','完全正確！',None),('yourturn','換你唸唸看，玻',1.45),('done','恭喜你完成這一關！',None),('paint','寫得真漂亮！',None)]:
    y=orig(t,e); enc(y,O+n+'.ogg'); print(n,round(len(y)/SR,2))
T=lambda d: np.arange(int(d*SR))/SR
def tone(f,d,dec,a=1): t=T(d); return a*np.sin(2*np.pi*f*t)*np.exp(-t*dec)
t=T(.13); pop=np.sin(2*np.pi*np.cumsum(420+900*t/.13)/SR)*np.exp(-t*28)*np.minimum(1,t/.004)*.55
rng=np.random.default_rng(3); m=np.zeros(int(1.05*SR))
for i in range(4):
    n=int(.12*SR); b=np.convolve(rng.normal(size=n),np.ones(9)/9,'same')*np.exp(-T(.12)[:n]*30)*np.minimum(1,T(.12)[:n]/.006); a=int(i*.25*SR); m[a:a+n]+=b*1.1; m[a:a+n]+=tone(170+20*(i%2),.12,40,.35)[:n]
star=np.zeros(int(1.5*SR))
for i,f in enumerate([784,988,1175,1568]):
    a=int(i*.09*SR); y=tone(f,1.1,5,.28)+tone(f*2,1.1,9,.1)+tone(f*3.01,1.1,14,.04); star[a:a+len(y)]+=y
for n,y in (('sfx_pop',pop),('sfx_munch',m),('sfx_star',star)): enc(np.clip(y,-.9,.9),RAW+n+'.ogg')

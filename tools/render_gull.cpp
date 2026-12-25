// Q 版立體物品：用距離場（SDF）描述每個造型，直接算圖，不需要 3D 軟體。用法見 make.py
#include <cmath>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <string>
#include <vector>
#include <algorithm>
using namespace std;
typedef float F;
struct V { F x, y, z; };
static V operator+(V a, V b) { return {a.x+b.x,a.y+b.y,a.z+b.z}; }
static V operator-(V a, V b) { return {a.x-b.x,a.y-b.y,a.z-b.z}; }
static V operator*(V a, F s) { return {a.x*s,a.y*s,a.z*s}; }
static V operator*(V a, V b) { return {a.x*b.x,a.y*b.y,a.z*b.z}; }
static F dot(V a, V b) { return a.x*b.x+a.y*b.y+a.z*b.z; }
static F len(V a) { return sqrtf(dot(a,a)); }
static F len2(F a, F b) { return sqrtf(a*a+b*b); }
static V norm(V a) { return a*(1/len(a)); }
static F cl(F x, F a=0, F b=1) { return x<a?a:x>b?b:x; }
static F ss(F a, F b, F x) { x=cl((x-a)/(b-a)); return x*x*(3-2*x); }
static V mix(V a, V b, F t) { return a*(1-t)+b*t; }
static V C(int h) { auto f=[](int v){ return powf(v/255.f,2.2f); }; return {f(h>>16&255),f(h>>8&255),f(h&255)}; }
struct R { F d; V c; F g; };  // 距離、顏色、光澤
static R U(R a, R b) { return a.d<b.d?a:b; }
static R SU(R a, R b, F k) { F h=cl(.5f+.5f*(b.d-a.d)/k); return {b.d*(1-h)+a.d*h-k*h*(1-h), mix(b.c,a.c,h), b.g*(1-h)+a.g*h}; }
static F smin(F a, F b, F k) { F h=cl(.5f+.5f*(b-a)/k); return b*(1-h)+a*h-k*h*(1-h); }
static F smax(F a, F b, F k) { return -smin(-a,-b,k); }
static F sph(V p, V c, F r) { return len(p-c)-r; }
static F ell(V p, V r) { F k0=len({p.x/r.x,p.y/r.y,p.z/r.z}), k1=len({p.x/(r.x*r.x),p.y/(r.y*r.y),p.z/(r.z*r.z)}); return k1<1e-5f?-min(r.x,min(r.y,r.z)):k0*(k0-1)/k1; }
static F cap(V p, V a, V b, F r1, F r2) { V pa=p-a, ba=b-a; F h=cl(dot(pa,ba)/dot(ba,ba)); return len(pa-ba*h)-(r1+(r2-r1)*h); }
static F box(V p, V b, F r) { V q={fabsf(p.x)-b.x+r,fabsf(p.y)-b.y+r,fabsf(p.z)-b.z+r}; return len({max(q.x,0.f),max(q.y,0.f),max(q.z,0.f)})+min(max(q.x,max(q.y,q.z)),0.f)-r; }
static V rz(V p, F a) { F c=cosf(a), s=sinf(a); return {c*p.x+s*p.y,-s*p.x+c*p.y,p.z}; }
static V rx(V p, F a) { F c=cosf(a), s=sinf(a); return {p.x,c*p.y+s*p.z,-s*p.y+c*p.z}; }
static V ry(V p, F a) { F c=cosf(a), s=sinf(a); return {c*p.x+s*p.z,p.y,-s*p.x+c*p.z}; }
static const V GREEN=C(0x5DBB3F), DGREEN=C(0x3E9A3A), INK=C(0x2A1510), WHITE=C(0xFFFFFF);

/** 胖葉子：從 base 往角度 a 長出去 */
static R leaf(V p, V b, F a, F L, V col=GREEN) { V q=rz(p-b,a); q.z-=.12f*q.x; F t=cl(q.x/L); q.y-=.10f*L*sinf(t*3.14f); F d=ell(q-V{L*.5f,0,0},{L*.55f,L*.27f,L*.15f}); d+=.012f*expf(-powf(q.y/(.03f*L/.5f),2)); return {d*.8f,col,.5f}; }
/** 梗加兩片葉子，花用 */
static R stalk(V p, F top) { R r={cap(p,{0,top,-.05f},{0,-.95f,0},.055f,.06f),DGREEN,.35f}; r=SU(r,leaf(p,{0.02f,-.9f,0},.55f,.52f),.04f); return SU(r,leaf(p,{-.02f,-.9f,0},3.14f-.55f,.52f),.04f); }

struct Face { F x, y, s; int kind; };  // kind：0 沒有、1 黑眼睛、2 白眼睛（黑底用）、3 側面一隻眼睛、4 車燈眼睛
static string it;
static Face face={0,0,0,0};

static R item(V p) {
  R r={1e3f,WHITE,.5f};
  F q=len2(p.x,p.z);
  if (it=="apple") {
    F w=1+.2f*ss(.1f,-.8f,p.y); F yy=(p.y+.1f)*.8f; F d=len2(q*w-.24f,yy)-.555f; if (q*w<.24f) d=max(d,fabsf(yy)-.555f+.15f*powf(1-q*w/.24f,1.4f));
    F st=.5f+.5f*sinf(atan2f(p.x,p.z)*9+p.y*3);
    r={d*.75f, mix(C(0xF0342C),C(0xFF6A3C),ss(.25f,.6f,p.y)*.6f+st*.06f),.95f};
    r=U(r,{cap(p,{0,.3f,0},{.07f,.84f,.02f},.045f,.06f),C(0x7A4A22),.3f}); r=U(r,leaf(p,{.05f,.66f,.05f},.4f,.55f));
  } else if (it=="orange") {
    F d=ell(p-V{0,-.1f,0},{.8f,.76f,.8f})+.05f*expf(-q*q/.02f)*(p.y>0);
    r={d*.85f,mix(C(0xFF8A12),C(0xFFB22E),ss(-.6f,.6f,p.y)),.75f};
    r=U(r,{ell(p-V{0,.63f,0},{.15f,.06f,.15f}),DGREEN,.3f}); r=U(r,leaf(p,{.02f,.64f,.05f},.5f,.55f)); r=U(r,{cap(p,{0,.6f,0},{-.02f,.78f,0},.04f,.05f),C(0x7A4A22),.3f});
  } else if (it=="peach") {
    F d=smin(ell(p-V{-.24f,-.06f,0},{.58f,.68f,.62f}),ell(p-V{.24f,-.06f,0},{.58f,.68f,.62f}),.09f); d=smin(d,sph(p,{0,-.62f,.02f},.12f),.35f);
    if (p.y<.25f) d=smin(d,ell(p-V{0,-.15f,.05f},{.6f,.55f,.62f}),.05f+.2f*ss(.3f,-.1f,p.y));
    r={d*.85f,mix(C(0xFFB27A),C(0xFF7F92),ss(-.35f,.55f,p.y+.3f*p.x)),.4f}; r=U(r,leaf(p,{.03f,.56f,.05f},.35f,.55f)); r=U(r,leaf(p,{-.03f,.56f,.05f},3.14f-.35f,.55f));
    r=U(r,{cap(p,{0,.4f,0},{0,.74f,0},.045f,.055f),C(0x7A4A22),.3f});
  } else if (it=="strawberry") {
    F t=cl((p.y+.9f)/1.4f), w=.74f*powf(sinf(min(t*1.75f,1.571f)),.75f); F d=smin(sph(p,{0,.12f,0},.68f),sph(p,{0,-.52f,0},.3f),.75f); (void)w;
    F v=(p.y+.9f)/.27f; int row=(int)floorf(v); F a=atan2f(p.x,p.z)/6.283f*11+(row&1)*.5f; F fu=(a-roundf(a))*.55f*max(q,.1f)*1.05f, fv=(v-row-.5f)*.27f; F sd=len2(fu*1.7f,fv)-.042f; bool ok=p.y<.52f;
    F m=ok?ss(.014f,-.006f,sd):0; r={(d+.018f*(ok?ss(.05f,-.03f,sd):0))*.8f,mix(C(0xF5303E),C(0xFFE07A),m),.95f};
    for (int i=0;i<6;i++) { F an=i*1.047f+.5f; V c={sinf(an),0,cosf(an)}; V pp=p-V{0,.72f,0}; F u=dot(pp,c), s=pp.x*c.z-pp.z*c.x; V l={u,pp.y+.55f*u*u,s}; r=U(r,{ell(l-V{.28f,0,0},{.34f,.055f,.15f})*.7f,GREEN,.4f}); }
    r=U(r,{cap(p,{0,.68f,0},{.05f,.93f,0},.05f,.06f),DGREEN,.4f});
  } else if (it=="banana") { p=(p-V{-.08f,-.02f,0})*1.2f;
    V c={.62f,.62f,0}; V o=p-c; F a=atan2f(-o.y,-o.x); F lo=-.62f, hi=2.1f; F aa=cl(a,lo,hi); if (a<-2.4f) aa=hi; F th=(aa-lo)/(hi-lo); F rad=.98f; V s={c.x-rad*cosf(aa),c.y-rad*sinf(aa),0}; F w=.08f+.27f*powf(cl(sinf(th*3.14159f)),.55f);
    F an=atan2f(p.z,len(V{o.x,o.y,0})-rad); F d=len(p-s)-w*(1-.035f*cosf(an*5)); F tip=max(ss(.075f,.02f,th),ss(.94f,.985f,th));
    r={d*.55f,mix(mix(C(0xFFD62E),C(0xB9D84A),ss(.2f,.04f,th)*.7f),C(0x7A5226),tip),.6f};
  } else if (it=="grape") {
    static const V g[]={{-.42f,.3f,-.02f},{.42f,.3f,-.02f},{0,.38f,-.1f},{-.62f,.02f,-.12f},{.62f,.02f,-.12f},{-.34f,-.4f,.02f},{.34f,-.4f,.02f},{0,-.72f,-.02f},{-.2f,.1f,-.4f},{.2f,-.2f,-.4f}};
    for (auto&c:g) r=U(r,{sph(p,c,.29f),C(0x8A4FD8),.95f}); r=SU(r,{sph(p,{0,-.05f,.12f},.44f),C(0x9A5CE8),.95f},.02f);
    r=U(r,{cap(p,{0,.5f,0},{.04f,.86f,0},.045f,.06f),C(0x7A4A22),.3f}); r=U(r,leaf(p,{.04f,.64f,.05f},.3f,.6f)); r=U(r,leaf(p,{-.02f,.64f,.05f},2.75f,.5f));
  } else if (it=="sakura") {
    for (int i=0;i<5;i++) { V l=rz(p,1.571f+i*1.2566f); l.z-=.16f*l.x*l.x; F d=smin(ell(l-V{.48f,.13f,0},{.4f,.28f,.15f}),ell(l-V{.48f,-.13f,0},{.4f,.28f,.15f}),.05f); r=SU(r,{d*.85f,mix(C(0xFF86AE),C(0xFFC3D8),ss(.25f,.85f,l.x)),.5f},.03f); }
    r=SU(r,{ell(p-V{0,0,.14f},{.36f,.36f,.2f}),C(0xFFE27A),.5f},.03f);
  } else if (it=="sunflower") {
    V o=p-V{0,.2f,0}; r=stalk(p,.1f); for (int k=0;k<2;k++) { F n=12, a=atan2f(o.y,o.x)/6.2832f*n+k*.5f; F ai=(roundf(a)-k*.5f)/n*6.2832f; V l=rz(o,ai); l.z+=k*.09f; r=U(r,{ell(l-V{.5f,0,0},{.27f,.14f,.08f})*.85f,k?C(0xFFB01F):C(0xFFD12E),.5f}); }
    F b=.008f*sinf(o.x*42)*sinf(o.y*42)*ss(.26f,.36f,len2(o.x,o.y)); r=U(r,{ell(o-V{0,0,.05f},{.44f,.44f,.2f})+b,C(0xB8703A),.4f});
  } else if (it=="tulip"||it=="rose") {
    bool t=it=="tulip"; r=stalk(p,-.1f); V o=(p-V{0,.28f,0})*(t?1.f:.86f); V c1=t?C(0xF062B0):C(0xEE2F45), c2=t?C(0xFF9ACB):C(0xFF6672);
    if (t) { F d=1e3f; V col=c1; for (int i=0;i<6;i++) { F a=i*1.0472f+(i&1?0.f:0.f); V l=ry(o,-a); F e=ell(rx(l-V{0,.02f,(i&1)?.2f:.27f},.12f),{.34f,.62f,.2f}); if (e<d) { d=e; col=(i&1)?c2:c1; } } r=U(r,{smax(d,o.y-.62f,.05f)*.85f,mix(col,c2,ss(.1f,.6f,o.y)),.6f}); r=SU(r,{ell(o-V{0,-.12f,0},{.46f,.44f,.46f}),c1,.6f},.05f); }
    else { F a=atan2f(o.z,o.x); F qq=len2(o.x,o.z); F d=ell(o,{.56f,.5f,.56f}); d=smax(d,o.y-.33f+.12f*qq*0,.09f); F sp=qq*2.2f-a/6.2832f; sp-=floorf(sp); F top=ss(.1f,.3f,o.y); d+=top*.09f*(1-ss(0,.35f,min(sp,1-sp)*2)); 
      for (int i=0;i<5;i++) { V l=ry(o,-(i*1.2566f+.63f)); F e=ell(rx(l-V{0,.02f,.36f},-.3f),{.36f,.36f,.12f}); d=smin(d,e,.025f); } d=smin(d,ell(o-V{0,-.12f,.22f},{.44f,.33f,.42f}),.06f); r=U(r,{d*.65f,mix(c1,c2,ss(.1f,.42f,o.y)*.7f),.6f}); r=U(r,{ell(p-V{0,-.2f,0},{.26f,.1f,.26f}),DGREEN,.4f}); }
  } else if (it=="clover") {
    V o=p-V{0,.12f,0}; for (int i=0;i<4;i++) { V l=rz(o,.7854f+i*1.5708f); F d=smin(ell(l-V{.45f,.15f,0},{.38f,.26f,.19f}),ell(l-V{.45f,-.15f,0},{.38f,.26f,.19f}),.04f); r=SU(r,{d*.85f,mix(C(0x35B152),C(0x7ADB6A),ss(.25f,.8f,l.x)),.6f},.03f); }
    r=SU(r,{ell(o-V{0,0,.12f},{.36f,.34f,.18f}),C(0x7ADB6A),.6f},.06f); r=U(r,{cap(p,{0,-.05f,-.1f},{.2f,-.93f,0},.05f,.075f),DGREEN,.4f});
  } else if (it=="fish"||it=="reef") {
    bool f=it=="fish"; V o=p-V{-.12f,0,0}; F d=ell(o,{.72f,f?.55f:.66f,.44f}); V a=f?C(0x3FA9F5):C(0xFF8A2A), b=f?C(0x2B7FE0):C(0xFF6A1F); V c=mix(a,WHITE,ss(-.12f,-.45f,p.y)*(f?.6f:0));
    if (!f) for (F x:{-.18f,.3f}) { F s=fabsf(p.x-x+.35f*o.y*o.y*(x<0?1:-1)); c=mix(c,INK,ss(.16f,.14f,s)); c=mix(c,WHITE,ss(.115f,.095f,s)); }
    r={d*.9f,c,.9f}; F t=min(ell(rz(p-V{.74f,.2f,0},.9f),{.34f,.19f,.1f}),ell(rz(p-V{.74f,-.2f,0},-.9f),{.34f,.19f,.1f})); r=SU(r,{t*.9f,b,.7f},.05f);
    r=SU(r,{ell(rz(p-V{-.02f,f?.56f:.64f,0},-.25f),{.32f,.2f,.09f})*.9f,b,.7f},.05f); r=SU(r,{ell(p-V{.0f,f?-.55f:-.64f,0},{.18f,.15f,.08f})*.9f,b,.7f},.05f);
    r=U(r,{ell(ry(rz(p-V{.16f,-.12f,.42f},.35f),.35f),{.2f,.13f,.07f}),b,.7f});
  } else if (it=="balloon") {
    F y=p.y-.2f, w=1+.16f*cl(-y,0,1); r={len({p.x*w,y*.94f,p.z*w})-.68f,C(0xFF4D5E),1.f}; r.d*=.85f; r=SU(r,{cap(p,{0,-.56f,0},{0,-.62f,0},.06f,.12f),C(0xE23A4C),.8f},.03f);
    F yy=cl(p.y,-1.f,-.66f); r=U(r,{len(p-V{.07f*sinf((yy+.66f)*17),yy,0})*.7f-.022f,C(0xFFFFFF),.3f});
  } else if (it=="star") {
    F a=atan2f(p.x,p.y+.03f), rr=len2(p.x,p.y+.03f); a=fabsf(a-roundf(a/1.2566f)*1.2566f); F x=rr*cosf(a), y=rr*sinf(a); V A={.74f,0,0}, B={.40f*cosf(.6283f),.40f*sinf(.6283f),0}; F ex=B.x-A.x, ey=B.y-A.y, h=cl(((x-A.x)*ex+(y-A.y)*ey)/(ex*ex+ey*ey)); F dd=len2(x-A.x-ex*h,y-A.y-ey*h); F sgn=(ex*(y-A.y)-ey*(x-A.x))>0?-1:1; dd*=sgn;
    F puff=.14f+.12f*ss(.7f,0,rr); F dz=fabsf(p.z)-puff; F d=smin(max(dd,dz),0.f,.08f)+len2(max(dd,0.f),max(dz,0.f))-.17f; r={d*.75f,mix(C(0xFFC21A),C(0xFFE24A),ss(-.5f,.6f,p.y)),.9f};
  } else if (it=="butterfly") {
    V o={fabsf(p.x),p.y,p.z}; V u=rz(o-V{.5f,.3f,-.04f},.75f), l=rz(o-V{.42f,-.36f,-.04f},-.7f); F d1=ell(u,{.5f,.38f,.12f}), d2=ell(l,{.38f,.29f,.11f});
    V c1=mix(C(0xFF9A3C),C(0xFFD84A),ss(.3f,.1f,len2(u.x-.08f,u.y))); c1=mix(c1,C(0xE8632A),ss(-.10f,-.04f,d1+fabsf(p.z+.04f)*0+ (len2(u.x/.5f,u.y/.38f)-1)*.38f)); V c2=mix(C(0xFF9A3C),C(0xFFD84A),ss(.2f,.06f,len2(l.x-.04f,l.y))); c2=mix(c2,C(0xE8632A),ss(-.09f,-.035f,(len2(l.x/.38f,l.y/.29f)-1)*.29f));
    r=U({d1*.85f,c1,.5f},{d2*.85f,c2,.5f}); r=U(r,{cap(p,{0,.0f,.1f},{0,-.55f,.05f},.15f,.09f),C(0x7A4A3A),.5f}); r=U(r,{sph(p,{0,.2f,.2f},.3f),C(0x9A6248),.6f});
    r=U(r,{min(cap(o,{.08f,.42f,.15f},{.24f,.78f,.1f},.028f,.028f),sph(o,{.25f,.8f,.1f},.065f)),C(0x7A4A3A),.5f});
  } else if (it=="ladybug") {
    V o=p-V{0,-.14f,0}; F d=ell(o,{.76f,.72f,.55f}); V c=C(0xF23A36); for (V s:{V{.3f,.2f,.15f},V{.44f,-.18f,.14f},V{.2f,-.46f,.11f}}) c=mix(c,INK,ss(.012f,-.012f,len2(fabsf(o.x)-s.x,o.y-s.y)-s.z)); F ln=fabsf(o.x)-.02f; c=mix(c,INK,ss(.01f,-.01f,ln)*(p.z>0)); r={(d+.02f*ss(.05f,0,fabsf(o.x))*(p.z>0))*.9f,c,1.f};
    r=U(r,{ell(p-V{0,.5f,.16f},{.46f,.36f,.4f}),C(0x3A2622),.8f}); V a={fabsf(p.x),p.y,p.z}; r=U(r,{min(cap(a,{.14f,.78f,.1f},{.28f,.94f,.1f},.03f,.03f),sph(a,{.29f,.95f,.1f},.065f)),C(0x3A2622),.6f});
  } else if (it=="mushroom") {
    F d=ell(p-V{0,.12f,0},{.86f,.74f,.8f}); d=smax(d,-(p.y-.06f),.13f); V c=C(0xF23B36); for (V s:{V{0,.62f,.21f},V{-.52f,.38f,.17f},V{.52f,.38f,.17f},V{0,.0f,.0f}}) { V e=norm({s.x,s.y-.1f,.6f}); V n=norm(p-V{0,.12f,0}); F m=acosf(cl(dot(e,n),-1,1))*.8f-s.z*1.15f; if (s.z>0) c=mix(c,C(0xFFF6E8),ss(.015f,-.015f,m)); }
    if (p.y<.1f) c=mix(c,C(0xFFE3C8),ss(.12f,.04f,p.y)); r={d*.85f,c,.85f}; r=SU(r,{ell(p-V{0,-.4f,0},{.5f,.55f,.46f}),C(0xFFEBD2),.4f},.05f);
  } else if (it=="cookie") {
    F rr=len2(p.x,p.y); F dz=fabsf(p.z)-.06f, dr=rr-.62f; F d=len2(max(dr,0.f),max(dz,0.f))+min(max(dr,dz),0.f)-.2f; d+=.006f*sinf(p.x*21+1)*sinf(p.y*19); r={d*.85f,mix(C(0xE7A85A),C(0xC47F35),ss(.55f,.8f,rr)),.3f};
    for (V s:{V{-.42f,.44f,.14f},V{.1f,.58f,.11f},V{.5f,.36f,.13f},V{-.62f,-.05f,.09f},V{-.4f,-.52f,.13f},V{.12f,-.62f,.1f},V{.52f,-.4f,.14f},V{.66f,.02f,.08f}}) r=U(r,{ell(p-V{s.x,s.y,.25f},{s.z,s.z*.85f,.08f}),C(0x5A2E18),.8f});
  } else if (it=="candy") {
    V o=rz(p,.45f); F rr=len(o); F a=atan2f(o.y,o.z+.001f)/6.2832f*6+o.x*1.6f; a-=floorf(a); V c=mix(C(0xFF5B9A),C(0xFFF4F8),ss(.46f,.54f,a)*ss(1.f,.96f,a)+0); r={rr-.52f,c,1.f};
    V e={fabsf(o.x),o.y,o.z}; F an=atan2f(e.y,e.z); F u=cl((e.x-.5f)/.42f); F wr=.08f+.32f*u; F f=len2(e.y,e.z*1.4f)-wr*(1+.1f*cosf(an*7)); F dd=smax(f,fabsf(e.x-.72f)-.2f,.06f); r=SU(r,{dd*.55f,C(0xFF86B6),.8f},.03f);
  } else if (it=="car"||it=="bus") {
    bool c=it=="car"; V o={fabsf(p.x),p.y,p.z}; V m=c?C(0xF23F3A):C(0xFFC21F);
    if (c) { r={box(p-V{0,-.26f,0},{.84f,.4f,.6f},.26f),m,1.f}; V k=p-V{0,.32f,-.1f}; k.x*=1+.25f*cl(k.y+.2f); r=SU(r,{box(k,{.62f,.42f,.42f},.24f)*.85f,m,1.f},.08f); V w=p-V{0,.33f,.27f}; w.x*=1+.25f*cl(w.y+.2f); r=U(r,{box(w,{.48f,.24f,.085f},.08f)*.85f,C(0x9ADDF7),1.f}); }
    else { r={box(p-V{0,.06f,0},{.74f,.8f,.55f},.24f),m,.95f}; r=U(r,{box(p-V{0,.38f,.5f},{.58f,.27f,.09f},.08f),C(0x9ADDF7),1.f}); r=U(r,{box(p-V{0,.78f,.45f},{.34f,.08f,.12f},.05f),C(0xFFF6E0),.5f}); r=U(r,{ell(o-V{.8f,.36f,.4f},{.1f,.17f,.1f}),C(0x54433A),.6f}); }
    F wy=c?-.66f:-.8f; r=U(r,{box(o-V{c?.58f:.5f,wy,.1f},{.17f,.2f,.36f},.1f),C(0x463A38),.4f}); r=U(r,{box(p-V{0,c?-.56f:-.62f,.56f},{c?.6f:.52f,.055f,.07f},.05f),C(0xF3EEE6),.7f});
  } else if (it=="chick") {
    r={smin(sph(p,{0,.12f,0},.62f),ell(p-V{0,-.3f,0},{.7f,.52f,.6f}),.2f),C(0xFFD83A),.35f}; V o={fabsf(p.x),p.y,p.z}; r=SU(r,{ell(rz(o-V{.68f,-.22f,.05f},-.9f),{.27f,.15f,.13f}),C(0xFFC41F),.35f},.06f);
    r=U(r,{ell(p-V{0,.02f,.62f},{.15f,.1f,.14f}),C(0xFF8A24),.6f}); r=SU(r,{min(cap(p,{0,.68f,0},{.06f,.92f,0},.07f,.04f),cap(p,{0,.68f,0},{-.12f,.86f,0},.06f,.035f)),C(0xFFD83A),.35f},.05f);
    r=U(r,{ell(o-V{.26f,-.82f,.18f},{.17f,.08f,.2f}),C(0xFF8A24),.5f});
  } else if (it=="gull") {
    V o={fabsf(p.x),p.y,p.z}; r={smin(sph(p,{0,.2f,0},.52f),ell(p-V{0,-.28f,0},{.62f,.52f,.55f}),.22f),C(0xFFFFFF),.4f};
    V w=rz(o-V{.62f,-.22f,.02f},-1.15f); r=SU(r,{ell(w,{.46f,.17f,.24f}),mix(C(0x9FB2C6),C(0x3A3F4A),ss(.2f,.27f,w.x)),.5f},.04f);
    r=U(r,{ell(p-V{0,.12f,.58f},{.15f,.085f,.24f}),mix(C(0xFFB21F),C(0xF2453A),ss(.72f,.78f,p.z)),.7f});
    r=U(r,{min(cap(o,{.2f,-.7f,.05f},{.2f,-.9f,.08f},.05f,.05f),ell(o-V{.21f,-.93f,.2f},{.15f,.05f,.18f})),C(0xFF9A2E),.5f});
  } else if (it=="rabbit") {
    V o={fabsf(p.x),p.y,p.z}; r={ell(p-V{0,-.32f,0},{.74f,.6f,.6f}),C(0xFFFFFF),.35f}; V e=rz(o-V{.3f,.5f,-.05f},-.14f); r=SU(r,{ell(e,{.19f,.47f,.14f}),C(0xFFFFFF),.35f},.08f); r=U(r,{ell(e-V{0,-.01f,.1f},{.1f,.34f,.065f}),C(0xFFB3C6),.35f});
    r=SU(r,{ell(p-V{0,-.42f,.5f},{.22f,.15f,.12f}),C(0xFFFFFF),.3f},.08f); r=U(r,{ell(p-V{0,-.33f,.62f},{.07f,.05f,.05f}),C(0xFF7F9E),.7f});
  } else if (it=="cat") {
    V o={fabsf(p.x),p.y,p.z}; V g=C(0xB9BEC9); V f=mix(g,C(0x8A90A0),(ss(.05f,.02f,fabsf(p.x))+ss(.05f,.02f,fabsf(o.x-.17f)))*(p.y>.22f)*(p.z>0)*ss(.22f,.3f,p.y)); r={ell(p-V{0,-.12f,0},{.8f,.64f,.62f}),f,.4f}; r=SU(r,{cap(o,{.42f,.3f,0},{.6f,.72f,0},.24f,.06f),g,.4f},.05f); r=U(r,{cap(o,{.44f,.36f,.17f},{.58f,.64f,.08f},.13f,.03f),C(0xFFB3C6),.4f});
    r=SU(r,{ell(p-V{0,-.3f,.5f},{.27f,.19f,.14f}),WHITE,.3f},.06f); r=U(r,{ell(p-V{0,-.18f,.64f},{.075f,.05f,.05f}),C(0xFF7F9E),.7f}); for (F k:{-.12f,.0f}) r=U(r,{cap(o,{.5f,-.24f+k*.3f,.5f},{.95f,-.24f+k*1.6f+.08f,.42f},.014f,.01f),WHITE,.3f});
  } else if (it=="frog") {
    V o={fabsf(p.x),p.y,p.z}; F d=ell(p-V{0,-.2f,0},{.84f,.62f,.62f}); V g=mix(C(0x62C84A),C(0xE6F5B4),ss(-.36f,-.46f,p.y+.12f*p.x*p.x)*(p.z>0)); r={d,g,.75f}; r=SU(r,{sph(o,{.42f,.42f,.02f},.3f),C(0x62C84A),.75f},.08f);
    r=U(r,{ell(o-V{.42f,.44f,.18f},{.215f,.215f,.17f}),WHITE,1.f}); r=U(r,{ell(o-V{.4f,.43f,.29f},{.13f,.145f,.085f}),INK,1.f}); r=U(r,{sph(p-V{.04f,.06f,0},{p.x>0?.4f:-.4f,.43f,.355f},.04f),WHITE,1.f});
  } else if (it=="turtle") {
    V o={fabsf(p.x),p.y,p.z}; V s=p-V{0,.12f,-.25f}; F d=smax(ell(s,{.84f,.76f,.6f}),-(p.y+.35f),.12f); F hx=p.x*3.4f, hy=(p.y-.3f)*3.4f; F bump=0; { F a=hx*.866f+hy*.5f,b=hx*.866f-hy*.5f; F g=min(min(fabsf(a-roundf(a)),fabsf(b-roundf(b))),fabsf(hy-roundf(hy))*1.f); bump=ss(.09f,0,g); } (void)bump;
    V c=C(0x2F9E5C); for (V k:{V{0,.62f,.2f},V{-.45f,.42f,.17f},V{.45f,.42f,.17f},V{-.66f,.02f,.13f},V{.66f,.02f,.13f}}) c=mix(c,C(0x7AD07A),ss(.02f,-.02f,len2(p.x-k.x,p.y-k.y)-k.z)); r={d*.9f,c,.9f}; r=U(r,{ell(p-V{0,-.36f,-.2f},{.9f,.13f,.62f}),C(0xE9C46A),.5f});
    r=U(r,{ell(p-V{0,-.12f,.42f},{.48f,.44f,.4f}),C(0x9BDB5E),.6f}); r=U(r,{ell(o-V{.56f,-.62f,.12f},{.21f,.2f,.24f}),C(0x86CC4E),.5f});
  } else if (it=="donut") {
    F rr=len2(p.x,p.y); F d=len2(rr-.5f,p.z)-.345f; F a=atan2f(p.y,p.x); r={d,C(0xE9A95C),.4f}; F edge=.05f*sinf(a*7)+.02f*sinf(a*4+1); F ic=max(d-.045f,-(p.z-.02f-edge)); ic=smax(d-.045f,-(p.z-.02f-edge),.06f); r=U(r,{ic*.8f,C(0xFF8FBF),1.f});
    static const V sp[]={{.2f,.62f,.4f},{-.25f,.66f,1.6f},{.55f,.4f,2.3f},{-.58f,.34f,.2f},{-.72f,-.02f,1.3f},{.72f,.02f,.7f},{.0f,.42f,2.7f},{.42f,.68f,1.f},{-.45f,.58f,2.4f}}; int i=0; int pal[]={0xFFFFFF,0xFFE04A,0x5CC8F2,0x8ADB5A};
    for (auto&s:sp) { F r0=len2(s.x,s.y); F z=sqrtf(max(0.f,.375f*.375f-(r0-.5f)*(r0-.5f))); V b={s.x,s.y,z}, e={cosf(s.z)*.05f,sinf(s.z)*.05f,0}; r=U(r,{cap(p,b-e,b+e,.03f,.03f),C(pal[i++%4]),.6f}); }
  } else if (it=="cheese") {
    V o=p-V{-.05f,-.12f,0}; auto side=[&](F ax,F ay,F bx,F by){ F ex=bx-ax,ey=by-ay,l=len2(ex,ey); return ((o.x-ax)*ey-(o.y-ay)*ex)/l; }; F t=max(max(side(-.78f,-.42f,.78f,-.42f),side(.78f,-.42f,.78f,.52f)),side(.78f,.52f,-.78f,-.12f)); t=max(t,-o.x-.78f); F d=smax(t,fabsf(p.z)-.4f,.1f)-.1f;
    V h=C(0xF2A81C), c=C(0xFFD23C); F hh=1e3f; for (V s:{V{.52f,.16f,.16f},V{-.52f,-.36f,.1f},V{.72f,-.42f,.13f},V{.1f,.24f,.1f},V{-.12f,-.52f,.08f}}) hh=min(hh,len({o.x-s.x,o.y-s.y,(p.z-.52f)})-s.z); F dd=smax(d,-hh,.03f); r={dd*.85f,hh<.02f?h:c,.6f};
  }
  return r;
}
static void faces() {
  struct { const char*n; Face f; } T[]={{"apple",{0,-.14f,.5f,1}},{"orange",{0,-.12f,.52f,1}},{"peach",{0,-.14f,.5f,1}},{"strawberry",{0,-.02f,.44f,1}},{"banana",{-.17f,-.09f,.31f,1}},{"grape",{0,-.05f,.34f,1}},{"sakura",{0,.0f,.27f,1}},{"sunflower",{0,.2f,.34f,1}},{"tulip",{0,.12f,.36f,1}},{"rose",{0,.15f,.4f,1}},{"clover",{0,.13f,.32f,1}},{"fish",{-.45f,.08f,.5f,3}},{"reef",{-.5f,.08f,.5f,3}},{"balloon",{0,.14f,.44f,1}},{"star",{0,-.04f,.4f,1}},{"butterfly",{0,.2f,.24f,1}},{"ladybug",{0,.5f,.34f,2}},{"mushroom",{0,-.38f,.36f,1}},{"cookie",{0,-.02f,.46f,1}},{"candy",{0,0,.38f,1}},{"car",{0,-.26f,.62f,4}},{"bus",{0,-.2f,.52f,4}},{"chick",{0,.12f,.52f,5}},{"gull",{0,.26f,.46f,5}},{"rabbit",{0,-.26f,.56f,6}},{"cat",{0,-.11f,.56f,6}},{"frog",{0,-.2f,.62f,7}},{"turtle",{0,-.12f,.36f,1}},{"donut",{0,-.47f,.36f,1}},{"cheese",{.12f,-.24f,.4f,1}}};
  for (auto&t:T) if (it==t.n) face=t.f; if (face.kind==1&&it!="turtle"&&it!="butterfly") face.s*=1.13f;
}
static F E(F x,F y,F cx,F cy,F a,F b,F w=.03f) { return ss(w,-w,(len2((x-cx)/a,(y-cy)/b)-1)*min(a,b)); }
/** 把表情畫在正面：眼睛、反光、腮紅、嘴巴 */
static void paint(V p, V n, V&c, F&g, F&em) {
  if (!face.kind||n.z<.1f||p.z<0) return; F u=(p.x-face.x)/face.s, v=(p.y-face.y)/face.s; if (fabsf(u)>1.4f||fabsf(v)>1.4f) return;
  int k=face.kind; F au=fabsf(u); auto P=[&](V col,F m,F gl){ c=mix(c,col,m); g=g*(1-m)+gl*m; };
  if (k==3) { P(WHITE,E(u,v,0,.12f,.3f,.33f),1); P(INK,E(u,v,-.04f,.1f,.2f,.24f),1); F h=max(E(u,v,.03f,.2f,.08f,.09f),E(u,v,-.1f,0,.04f,.045f)); P(WHITE,h,1); em=max(em,h); P(C(0xFF7F9E),E(u,v,.2f,-.36f,.17f,.1f,.08f)*.7f,.3f); F m=ss(.05f,.02f,fabsf(len2(u+.42f,v+.18f)-.17f))*(v<-.22f)*(u>-.5f); P(INK,m,.5f); return; }
  F ex=.46f, ey=.1f, rw=.175f, rh=.225f; if (k==4) { ex=.68f; rw=.26f; rh=.26f; P(C(0xF3EEE6),E(au,v,ex,ey,.34f,.34f),1); P(WHITE,E(au,v,ex,ey,.27f,.27f),1); rw=.17f; rh=.19f; } if (k==2) P(WHITE,E(au,v,ex,ey,.27f,.3f),1);
  if (k!=7) { P(INK,E(au,v,ex,ey,rw,rh),.12f); F sx=u>0?ex:-ex; F h=max(E(u,v,sx+.05f,ey+.075f,.066f,.074f,.02f),E(u,v,sx-.05f,ey-.08f,.028f,.03f,.02f)); P(WHITE,h,1); em=max(em,h); }
  F bx=k==4?.95f:k==7?.92f:.8f; if (k!=2&&k!=4) P(C(k==6||k==1?0xFF6F8C:0xFF7F78),E(au,v,bx,-.16f,.17f,.105f,.09f)*.62f,.3f);
  if (k==5||k==2) return; if (k==6) { F m=ss(.045f,.018f,fabsf(len2(au-.09f,v+.24f)-.09f))*(v<-.24f); P(INK,m,.4f); return; }
  if (k==7) { F m=ss(.04f,.015f,fabsf(v+.12f+.0f-.22f*u*u*1.f+.06f))*(au<.55f); P(INK,m,.4f); return; }
  F mw=k==4?.2f:.18f, my=-.07f; P(C(0x7A1F28),ss(.02f,-.02f,max((len2(u/mw,(v-my)/(mw*1.05f))-1)*mw,(v-my))),.4f); P(C(0xFF7F8E),E(u,v,0,my-mw*.95f,mw*.6f,mw*.42f,.02f)*(len2(u/mw,(v-my)/(mw*1.05f))<.93f),.4f);
}
static V pose(V p) { return rx(p,.2f); }
static F D(V p) { return item(pose(p)).d; }
int main(int c, char**v) {
  it=v[1]; faces(); int N=atoi(v[2]), AA=3; vector<unsigned char> o(N*N*4); V L=norm({-.5f,.85f,.75f}), L2=norm({.8f,.1f,.5f});
  #pragma omp parallel for schedule(dynamic,4)
  for (int y=0;y<N;y++) for (int x=0;x<N;x++) { V sum={0,0,0}; F al=0;
    for (int s=0;s<AA*AA;s++) { F u=((x+(s%AA+.5f)/AA)/N*2-1)*1.06f, w=(1-(y+(s/AA+.5f)/AA)/N*2)*1.06f; V ro={u*.93f,w*.93f,4}, rd=norm(V{u*1.06f,w*1.06f,-1.5f}-V{u*.93f,w*.93f,4}); F t=2; bool hit=false;
      for (int i=0;i<190&&t<6.5f;i++) { F d=D(ro+rd*t); if (d<.0008f) { hit=true; break; } t+=min(d*.8f,.25f); } if (!hit) continue;
      V p=ro+rd*t; F e=.0015f; V n=norm({D(p+V{e,0,0})-D(p-V{e,0,0}),D(p+V{0,e,0})-D(p-V{0,e,0}),D(p+V{0,0,e})-D(p-V{0,0,e})}); R m=item(pose(p)); V col=m.c; F g=m.g, em=0; paint(pose(p),pose(n),col,g,em);
      F ao=0, k=1; for (int i=1;i<6;i++) { F h=.055f*i; ao+=(h-D(p+n*h))*k; k*=.72f; } ao=cl(1-1.5f*ao,.25f,1);
      F sh=1; for (F q=.05f;q<1.6f;) { F d=D(p+n*.01f+L*q); sh=min(sh,.5f+.5f*d*7/q); if (sh<0) break; q+=cl(d,.03f,.15f); } sh=ss(0,1,cl(sh));
      F nl=dot(n,L), df=cl(nl*.72f+.28f), fre=powf(1-cl(-dot(n,rd)),3); V hv=norm(L-rd), h2=norm(L2-rd);
      V sat=col*mix(V{.92f,.74f,.78f},V{1,1,1},df); // 暗面偏暖，看起來像軟糖
      V lit=sat*(df*(.35f+.65f*sh)*1.12f)*V{1.05f,1.f,.94f} + sat*(.40f*ao*(.6f+.4f*n.y)+.16f)*V{1,.97f,1.02f} + col*V{1.f,.82f,.65f}*(.13f*cl(-n.y)*ao);
      F nh=cl(dot(n,hv)); F sp=(powf(nh,22)*.16f+ss(.965f,.985f,nh)*.42f)*g*(.3f+.7f*sh); F s2=powf(cl(dot(n,h2)),30)*.12f*g;
      lit=lit+V{1,1,1}*(sp+s2)+mix(col,V{1,1,1},.55f)*(fre*.34f*ao); lit=mix(lit,V{1,1,1},em*.95f); sum=sum+lit; al+=1; }
    if (al>0) sum=sum*(1/al); auto T=[](F z){ z=z<0?0:z; z=z>.8f?.8f+.2f*(1-expf(-(z-.8f)/.2f)):z; return (unsigned char)(powf(cl(z),1/2.2f)*255+.5f); }; unsigned char*q=&o[(y*N+x)*4]; q[0]=T(sum.x);q[1]=T(sum.y);q[2]=T(sum.z);q[3]=(unsigned char)(al/(AA*AA)*255+.5f); }
  fwrite(o.data(),1,o.size(),stdout); }

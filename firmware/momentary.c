#include "momentary.h"
#include <math.h>
#include <string.h>
#define PI 3.14159265358979323846f
static float clamp(float x,float a,float b){return fminf(b,fmaxf(a,x));}
static float move(float x,float t,float d){return x<t?fminf(t,x+d):fmaxf(t,x-d);}
static float wrap(float x){return x-floorf(x);}
void cm_init(cm_engine *e,float fs){
 memset(e,0,sizeof(*e));e->fs=clamp(fs,8000,96000);
 e->semitones=12;e->trem_hz=7;e->depth=.85f;e->wah_hz=2;e->ratio=1;
 e->buttons[0]=(cm_binding){CM_PITCH,CM_HOLD};
 e->buttons[1]=(cm_binding){CM_TREMOLO,CM_HOLD};
 e->buttons[2]=(cm_binding){CM_WAH,CM_HOLD};
}
/* Call at 1 kHz, physical pressed bits A/B/C. Independent debounce. */
void cm_switches(cm_engine *e,unsigned mask){
 for(unsigned i=0;i<3;i++){
  unsigned bit=1u<<i;
  if((mask&bit)==(e->stable&bit)){e->debounce[i]=0;continue;}
  if(++e->debounce[i]>=4){
   e->debounce[i]=0;e->stable^=bit;
   if((e->stable&bit)&&e->buttons[i].mode==CM_TOGGLE)e->latched^=bit;
  }
 }
}
static int enabled(cm_engine *e,enum cm_effect fx){
 for(unsigned i=0;i<3;i++){
  cm_binding b=e->buttons[i];unsigned bit=1u<<i;
  if(b.effect==fx&&((b.mode==CM_HOLD&&(e->stable&bit))||(b.mode==CM_TOGGLE&&(e->latched&bit))))return 1;
 }return 0;
}
static float tap(cm_engine *e,float d){
 unsigned n=(unsigned)d;float f=d-n;
 unsigned a=(e->w-n)&(CM_RING-1),b=(a-1)&(CM_RING-1);
 return e->ring[a]*(1-f)+e->ring[b]*f;
}
/* Keep state warm and process every sample; no preset loads or allocation. */
float cm_sample(cm_engine *e,float x){
 if(!isfinite(x))x=0;
 x=clamp(x,-4,4);
 for(int i=0;i<3;i++)e->mix[i]=move(e->mix[i],enabled(e,(enum cm_effect)(i+1))?1:0,1/(.006f*e->fs));
 e->ring[e->w]=x;
 float target=powf(2,clamp(e->semitones,-12,12)/12);
 e->ratio=move(e->ratio,target,1/(.012f*e->fs));
 float span=fminf(e->fs*.025f,CM_RING-4);
 e->phase=wrap(e->phase+(1-e->ratio)/span);
 float p=e->phase,q=wrap(p+.5f);
 float w=.5f-.5f*cosf(2*PI*p);
 float shifted=w*tap(e,2+p*span)+(1-w)*tap(e,2+q*span);
 e->w=(e->w+1)&(CM_RING-1);
 float y=x+(shifted-x)*e->mix[0];
 e->trem_phase=wrap(e->trem_phase+clamp(e->trem_hz,.1f,20)/e->fs);
 float amp=1-clamp(e->depth,0,1)*(.5f-.5f*cosf(2*PI*e->trem_phase));
 y*=1+(amp-1)*e->mix[1];
 e->wah_phase=wrap(e->wah_phase+clamp(e->wah_hz,.1f,8)/e->fs);
 float fc=380+1820*(.5f-.5f*cosf(2*PI*e->wah_phase));
 float f=clamp(2*sinf(PI*fc/e->fs),.001f,.45f);
 e->low+=f*e->band;float high=y-e->low-.7f*e->band;e->band+=f*high;
 if(!isfinite(e->band)||!isfinite(e->low)){e->band=0;e->low=0;}
 y+=(e->band-y)*e->mix[2];return clamp(y,-4,4);
}

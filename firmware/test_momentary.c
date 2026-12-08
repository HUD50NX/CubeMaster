#include "momentary.h"
#include <assert.h>
#include <math.h>
#include <stdio.h>
static void hold(cm_engine *e,unsigned m){for(int i=0;i<4;i++)cm_switches(e,m);}
static void run(cm_engine *e,int n){for(int i=0;i<n;i++)assert(isfinite(cm_sample(e,.3f*sinf(i*.07f))));}
int main(void){
 cm_engine e;cm_init(&e,48000);run(&e,3000);
 assert(fabsf(cm_sample(&e,.3f)-.3f)<1e-6f);
 cm_switches(&e,1);cm_switches(&e,0);assert(e.stable==0);
 hold(&e,1);run(&e,500);assert(e.mix[0]==1&&e.mix[1]==0);
 hold(&e,3);run(&e,500);assert(e.mix[0]==1&&e.mix[1]==1);
 hold(&e,2);run(&e,500);assert(e.mix[0]==0&&e.mix[1]==1);
 hold(&e,0);run(&e,500);assert(e.mix[0]==0&&e.mix[1]==0);
 assert(fabsf(cm_sample(&e,.3f)-.3f)<1e-6f);
 e.buttons[2]=(cm_binding){CM_WAH,CM_TOGGLE};hold(&e,4);hold(&e,0);run(&e,500);assert(e.mix[2]==1);
 hold(&e,4);hold(&e,0);run(&e,500);assert(e.mix[2]==0);
 puts("momentary control / simultaneous / bypass / toggle: OK");
 return 0;
}

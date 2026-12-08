#ifndef CM_MOMENTARY_H
#define CM_MOMENTARY_H
#include <stdint.h>
enum cm_effect { CM_OFF, CM_PITCH, CM_TREMOLO, CM_WAH };
enum cm_mode { CM_DISABLED, CM_HOLD, CM_TOGGLE };
typedef struct { enum cm_effect effect; enum cm_mode mode; } cm_binding;
#define CM_RING 2048
typedef struct {
 float fs, semitones, trem_hz, depth, wah_hz;
 float phase,trem_phase,wah_phase,low,band,mix[3],ratio;
 float ring[CM_RING];
 unsigned w,debounce[3],stable,latched;
 cm_binding buttons[3];
} cm_engine;
void cm_init(cm_engine *e,float fs);
void cm_switches(cm_engine *e,unsigned pressed_mask);
float cm_sample(cm_engine *e,float x);
#endif
